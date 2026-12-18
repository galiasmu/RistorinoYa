package ar.edu.ubp.das.ristorino.model.ia;

import ar.edu.ubp.das.ristorino.beans.Barrio;
import ar.edu.ubp.das.ristorino.beans.ContenidoSinGenerar;
import ar.edu.ubp.das.ristorino.beans.FiltrosBusqueda;
import ar.edu.ubp.das.ristorino.beans.RecomendacionGenerada;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.ValorPreferencia;
import ar.edu.ubp.das.ristorino.beans.restaurante.RestauranteExterno;
import ar.edu.ubp.das.ristorino.components.RestClientFactory;
import ar.edu.ubp.das.ristorino.beans.ContenidoGenerado;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import jakarta.ws.rs.HttpMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Motor de IA con Ollama local, consumido como API REST con Httpful (URL y modelo en application.properties).
@Component
public class MotorIARestFacadeImpl implements MotorIAFacade {

    @Autowired
    private RestClientFactory restClientFactory;

    @Value("${ia.api.url:}")
    private String apiUrl;

    @Value("${ia.api.key:}")
    private String apiKey;

    @Value("${ia.api.modelo:}")
    private String modelo;

    @Override
    public FiltrosBusqueda interpretarBusqueda(String texto, List<ValorPreferencia> preferencias, List<Barrio> barrios) {
        String catalogo = preferencias.stream().map(p -> p.getCategoria() + ": " + p.getValorDominio() + " = {\"codCategoria\": " + p.getCodCategoria() + ", \"nroValorDominio\": " + p.getNroValorDominio() + "}").collect(Collectors.joining("\n"));
        String listaBarrios = barrios.stream().map(Barrio::getBarrio).collect(Collectors.joining("\n"));
        String prompt = """
        Eres un asistente de un portal de restaurantes de Córdoba. Convierte el pedido del usuario en filtros de búsqueda.
        1. Usa solo valores de este catálogo. Cada línea tiene lo que significa y el objeto a copiar en "valoresDominio":
        %s
        2. Agrega un valor solo si el usuario lo pide o sale directo de una comida (pizza o pastas = Italiana, sushi = Japonesa, hamburguesas = Americana). No inventes: si ningún valor corresponde, deja "valoresDominio" vacío.
        3. Si el usuario nombra un barrio de esta lista, copia en "barrio" el nombre tal cual está en la lista; si no, deja null:
        %s
        4. Si el pedido no es sobre comer (un saludo, una cuenta, otra pregunta) o son letras al azar, deja "valoresDominio" vacío y "barrio" en null.
        5. Devuelve exclusivamente este JSON, sin texto adicional:
        {"valoresDominio": [{"codCategoria": {número}, "nroValorDominio": {número}}], "barrio": {barrio o null}}
        Ejemplos:
        "pastas en General Paz" -> {"valoresDominio": [{"codCategoria": 1, "nroValorDominio": 1}], "barrio": "General Paz"}
        "algo rico en Güemes" -> {"valoresDominio": [], "barrio": "Güemes"}
        "cuánto es 2+2" -> {"valoresDominio": [], "barrio": null}
        "fdnfkasjdfaasjfa" -> {"valoresDominio": [], "barrio": null}
        """.formatted(catalogo, listaBarrios);

        Map<String, Object> pedido = Map.of(
                "model", modelo,
                "stream", false,
                "format", "json",
                "keep_alive", "30m",
                "options", Map.of("temperature", 0),
                "messages", List.of(
                        Map.of("role", "system", "content", prompt),
                        Map.of("role", "user", "content", texto)));

        JsonObject respuesta = restClientFactory.createRestClient(apiUrl)
                .path("/chat")
                .method(HttpMethod.POST)
                .post(pedido)
                .execute(JsonObject.class);

        String json = respuesta.getAsJsonObject("message").get("content").getAsString();
        return new Gson().fromJson(json, FiltrosBusqueda.class);
    }

    @Override
    public ContenidoGenerado generarContenidoPromocional(ContenidoSinGenerar contenido, RestauranteExterno identidad) {
        String prompt = """
        Eres el redactor de promociones de un portal de restaurantes de Córdoba. Reescribe la promoción que te pasa el restaurante para publicarla en el portal, en español y en inglés.
        Restaurante: %s
        Tono de comunicación: %s
        Platos emblemáticos: %s
        1. Mantén la oferta exactamente igual: si la promoción no dice un día, un horario, un precio o un producto, no lo agregues.
        2. Usa el tono de comunicación del restaurante, en una o dos oraciones cortas (máximo 200 caracteres) y sin hashtags.
        3. El texto en inglés es la traducción del texto en español.
        4. Devuelve exclusivamente este JSON, sin texto adicional:
        {"es": {la promoción en español}, "en": {la promoción en inglés}}
        Ejemplo para una parrilla de tono cercano:
        "20%% de descuento en vacío al mediodía" -> {"es": "¡Al mediodía el vacío viene con 20%% menos! Recién salido de la parrilla, como te gusta.", "en": "At lunchtime, vacío comes with 20%% off! Fresh off the grill, just the way you like it."}
        """.formatted(identidad.getRazonSocial(), identidad.getTonoComunicacion(), identidad.getPlatosEmblematicos());

        Map<String, Object> pedido = Map.of(
                "model", modelo,
                "stream", false,
                "format", "json",
                "keep_alive", "30m",
                "options", Map.of("temperature", 0),
                "messages", List.of(
                        Map.of("role", "system", "content", prompt),
                        Map.of("role", "user", "content", contenido.getContenidoAPublicar())));

        JsonObject respuesta = restClientFactory.createRestClient(apiUrl)
                .path("/chat")
                .method(HttpMethod.POST)
                .post(pedido)
                .execute(JsonObject.class);

        String json = respuesta.getAsJsonObject("message").get("content").getAsString();
        return new Gson().fromJson(json, ContenidoGenerado.class);
    }

    @Override
    public List<RecomendacionGenerada> generarRecomendaciones(List<ValorPreferencia> preferencias, List<Restaurante> restaurantes) {
        String gustos = preferencias.isEmpty()
                ? "No cargó preferencias: recomienda restaurantes variados."
                : preferencias.stream().map(p -> p.getCategoria() + ": " + p.getValorDominio()).collect(Collectors.joining("\n"));
        String lista = restaurantes.stream().map(r -> r.getNroRestaurante() + ": " + r.getRazonSocial() + " - " + r.getDescripcion()).collect(Collectors.joining("\n"));
        String prompt = """
        Eres un asistente de un portal de restaurantes de Córdoba. Recomienda restaurantes a un cliente según sus preferencias, en español y en inglés.
        Preferencias del cliente:
        %s
        Restaurantes (número: nombre - descripción):
        %s
        1. Elige solo los restaurantes de la lista que coinciden con alguna preferencia, hasta 3 y cada uno una sola vez, del que más coincide al que menos. Si ninguno coincide, elige uno solo: el más parecido. Usa solo números de esta lista.
        2. Para cada uno, explica en una oración corta (máximo 150 caracteres) por qué se lo recomiendas, nombrando la preferencia que coincide. No inventes platos ni promociones.
        3. El texto en inglés es la traducción del texto en español.
        4. Devuelve exclusivamente este JSON, sin texto adicional:
        {"recomendaciones": [{"nroRestaurante": {número}, "es": {motivo en español}, "en": {motivo en inglés}}]}
        Ejemplo para un cliente que prefiere carnes, con una parrilla número 9 en la lista:
        {"recomendaciones": [{"nroRestaurante": 9, "es": "Te gustan las carnes y acá el asado sale de la parrilla a leña.", "en": "You like meat, and here the asado comes off a wood-fired grill."}]}
        """.formatted(gustos, lista);

        Map<String, Object> pedido = Map.of(
                "model", modelo,
                "stream", false,
                "format", "json",
                "keep_alive", "30m",
                "options", Map.of("temperature", 0),
                "messages", List.of(
                        Map.of("role", "system", "content", prompt),
                        Map.of("role", "user", "content", "Recomiéndame restaurantes.")));

        JsonObject respuesta = restClientFactory.createRestClient(apiUrl)
                .path("/chat")
                .method(HttpMethod.POST)
                .post(pedido)
                .execute(JsonObject.class);

        String json = respuesta.getAsJsonObject("message").get("content").getAsString();
        JsonObject resultado = new Gson().fromJson(json, JsonObject.class);
        return new Gson().fromJson(resultado.get("recomendaciones"), new TypeToken<List<RecomendacionGenerada>>() {}.getType());
    }
}

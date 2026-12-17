package ar.edu.ubp.das.ristorino.batch;

import ar.edu.ubp.das.ristorino.RistorinoApplication;
import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.repositories.RestauranteRepository;
import ar.edu.ubp.das.ristorino.services.ResenaService;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ApplicationContext;

// Req 47: reenvía a cada restaurante las reseñas que no pudo informar en el momento (igual que NotificarClicksEjecutor).
public class NotificarResenasEjecutor {

    public static void main(String[] args) {
        ApplicationContext context = new SpringApplicationBuilder(RistorinoApplication.class)
                .web(WebApplicationType.NONE)
                .run(args);

        ResenaService resenaService = context.getBean(ResenaService.class);
        RestauranteRepository restauranteRepository = context.getBean(RestauranteRepository.class);

        for (Restaurante restaurante : restauranteRepository.getRestaurantes()) {
            try {
                resenaService.notificarResenas(restaurante.getNroRestaurante());
                System.out.println("OK: " + restaurante.getRazonSocial());
            } catch (Exception e) {
                // Si un restaurante no responde, se sigue con los demás
                System.err.println("Error con " + restaurante.getRazonSocial() + ": " + e.getMessage());
            }
        }
    }
}

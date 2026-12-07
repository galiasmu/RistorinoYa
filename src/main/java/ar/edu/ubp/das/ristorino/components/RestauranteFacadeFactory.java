package ar.edu.ubp.das.ristorino.components;

import ar.edu.ubp.das.ristorino.beans.Restaurante;
import ar.edu.ubp.das.ristorino.beans.RestauranteConfig;
import ar.edu.ubp.das.ristorino.model.RestauranteFacade;
import ar.edu.ubp.das.ristorino.model.rest.RestauranteRestFacadeImpl;
import ar.edu.ubp.das.ristorino.model.soap.RestauranteSoapFacadeImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static ar.edu.ubp.das.ristorino.utils.Constantes.MENSAJE_ERROR_CONFIGURACION_SERVICIO;
import static ar.edu.ubp.das.ristorino.utils.Constantes.REST;
import static ar.edu.ubp.das.ristorino.utils.Constantes.SOAP;

// Crea la facade de un restaurante según el tipo_servicio de configuracion_restaurantes
@Component
public class RestauranteFacadeFactory {

    @Autowired
    private RestClientFactory restClientFactory;

    @Autowired
    private SOAPClientFactory soapClientFactory;

    public RestauranteFacade createFacade(RestauranteConfig config, Restaurante restaurante) {
        if (REST.equalsIgnoreCase(config.getTipoServicio())) {
            return new RestauranteRestFacadeImpl(restClientFactory, config, restaurante);
        }
        if (SOAP.equalsIgnoreCase(config.getTipoServicio())) {
            return new RestauranteSoapFacadeImpl(soapClientFactory, config, restaurante);
        }
        throw new IllegalArgumentException(MENSAJE_ERROR_CONFIGURACION_SERVICIO + "el restaurante " + restaurante.getNroRestaurante());
    }
}

package ar.edu.ubp.das.ristorino.batch;

import ar.edu.ubp.das.ristorino.services.ContenidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// RNF: genera con IA el texto de las promos que todavía no lo tienen, mínimo una vez al día.
// Lo dispara Spring mientras el portal está levantado; el horario está en application.properties (ia.generacion.cron).
@Component
@ConditionalOnWebApplication
public class GenerarContenidosEjecutor {

    @Autowired
    private ContenidoService contenidoService;

    @Scheduled(cron = "${ia.generacion.cron}")
    public void generarContenidos() {
        int generados = contenidoService.generarContenidosPromocionales();
        System.out.println("Contenidos generados: " + generados);
    }
}
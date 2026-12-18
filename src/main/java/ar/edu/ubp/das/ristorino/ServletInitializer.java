package ar.edu.ubp.das.ristorino;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

// Arranque como war: permite desplegar el portal en un Tomcat externo
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(RistorinoApplication.class);
    }

}

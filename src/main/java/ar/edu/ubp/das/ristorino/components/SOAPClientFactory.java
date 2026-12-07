package ar.edu.ubp.das.ristorino.components;

import ar.edu.ubp.das.ristorino.beans.RestauranteConfig;
import ar.edu.ubp.das.ristorino.utils.SOAPClient;
import com.google.gson.Gson;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class SOAPClientFactory {

    public SOAPClient createSOAPClient(RestauranteConfig config, String operationName) {
        Map<String, String> soapConfig = new HashMap<>();
        soapConfig.put("wsdlUrl", config.getUrlServicio());
        soapConfig.put("namespace", config.getNamespace());
        soapConfig.put("serviceName", config.getServiceName());
        soapConfig.put("portName", config.getPortName());
        soapConfig.put("username", config.getUsername());
        soapConfig.put("password", config.getPassword());

        return SOAPClient.SOAPClientBuilder
                .fromConfig(new Gson().toJson(soapConfig))
                .operationName(operationName)
                .build();
    }
}

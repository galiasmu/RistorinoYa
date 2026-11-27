package ar.edu.ubp.das.ristorino.model.restauranteConfig;

import ar.edu.ubp.das.ristorino.model.RestauranteConfig;

public class SoapConfig extends RestauranteConfig {
    private String namespace;       // Namespace del servicio SOAP
    private String serviceName;     // Nombre del service en el WSDL
    private String portName;        // Nombre del port en el WSDL

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getPortName() {
        return portName;
    }

    public void setPortName(String portName) {
        this.portName = portName;
    }
}

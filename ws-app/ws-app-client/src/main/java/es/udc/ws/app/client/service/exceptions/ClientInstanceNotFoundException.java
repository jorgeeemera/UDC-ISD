package es.udc.ws.app.client.service.exceptions;

public class ClientInstanceNotFoundException extends Exception {

    private final String instanceId;
    private final String instanceType;

    public ClientInstanceNotFoundException(String instanceId, String instanceType) {
        super("Instance of type '" + instanceType + "' with ID '" + instanceId + "' not found");
        this.instanceId = instanceId;
        this.instanceType = instanceType;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public String getInstanceType() {
        return instanceType;
    }
}

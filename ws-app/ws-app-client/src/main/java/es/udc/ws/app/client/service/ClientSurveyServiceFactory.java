package es.udc.ws.app.client.service;

import es.udc.ws.util.configuration.ConfigurationParametersManager;

public class ClientSurveyServiceFactory {

    private final static String CLASS_NAME_PARAMETER =
            "ClientSurveyServiceFactory.className";

    private static Class<ClientSurveyService> serviceClass;

    @SuppressWarnings("unchecked")
    private static synchronized Class<ClientSurveyService> getServiceClass() {

        if (serviceClass == null) {
            try {
                String serviceClassName =
                        ConfigurationParametersManager.getParameter(CLASS_NAME_PARAMETER);
                serviceClass = (Class<ClientSurveyService>) Class.forName(serviceClassName);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return serviceClass;
    }

    public static ClientSurveyService getService() {
        try {
            return getServiceClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

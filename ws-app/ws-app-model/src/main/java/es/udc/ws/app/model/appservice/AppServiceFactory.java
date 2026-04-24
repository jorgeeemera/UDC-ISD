package es.udc.ws.app.model.appservice;

public final class AppServiceFactory {
    private static AppService instance;
    private AppServiceFactory() {}

    public static synchronized AppService getService() {
        if (instance == null) {
            instance = new AppServiceImpl();
        }
        return instance;
    }

    public static synchronized void setService(AppService service) {
        instance = service;
    }
}
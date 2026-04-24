package es.udc.ws.app.client.service.exceptions;

public class ClientSurveyCancelledException extends Exception {

    private final Long surveyId;

    public ClientSurveyCancelledException(Long surveyId) {
        super("Survey " + surveyId + " is already cancelled");
        this.surveyId = surveyId;
    }

    public Long getSurveyId() {
        return surveyId;
    }
}

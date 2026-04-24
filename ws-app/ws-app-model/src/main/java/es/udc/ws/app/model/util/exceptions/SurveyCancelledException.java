package es.udc.ws.app.model.util.exceptions;

public class SurveyCancelledException extends RuntimeException {

    private final Long surveyId;

    public SurveyCancelledException(Long surveyId) {
        super("Survey " + surveyId + " was cancelled");
        this.surveyId = surveyId;
    }

    public Long getSurveyId() {
        return surveyId;
    }
}

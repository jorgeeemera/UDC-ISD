package es.udc.ws.app.client.service.exceptions;

import java.time.LocalDateTime;

public class ClientSurveyFinishedException extends Exception {

    private final Long surveyId;
    private final LocalDateTime endDate;

    public ClientSurveyFinishedException(Long surveyId, LocalDateTime endDate) {
        super("Survey " + surveyId + " finished at " + endDate);
        this.surveyId = surveyId;
        this.endDate = endDate;
    }

    public Long getSurveyId() {
        return surveyId;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }
}

package es.udc.ws.app.model.util.exceptions;

import java.time.LocalDateTime;

public class SurveyFinishedException extends RuntimeException {

    private final Long surveyId;
    private final LocalDateTime endDate;

    public SurveyFinishedException(Long surveyId, LocalDateTime endDate) {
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

package es.udc.ws.app.restservice.dto;

public class RestAnswerDto {

    private Long answerId;
    private Long surveyId;
    private String employeeEmail;
    private boolean positive;

    public RestAnswerDto() {}

    public RestAnswerDto(Long answerId, Long surveyId, String employeeEmail, boolean positive) {
        this.answerId = answerId;
        this.surveyId = surveyId;
        this.employeeEmail = employeeEmail;
        this.positive = positive;
    }

    public RestAnswerDto(Long surveyId, String employeeEmail, boolean positive) {
        this(null, surveyId, employeeEmail, positive);
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public Long getSurveyId() {
        return surveyId;
    }

    public void setSurveyId(Long surveyId) {
        this.surveyId = surveyId;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public void setEmployeeEmail(String employeeEmail) {
        this.employeeEmail = employeeEmail;
    }

    public boolean isPositive() {
        return positive;
    }

    public void setPositive(boolean positive) {
        this.positive = positive;
    }
}
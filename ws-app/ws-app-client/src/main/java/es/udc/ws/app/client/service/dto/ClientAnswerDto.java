package es.udc.ws.app.client.service.dto;

public class ClientAnswerDto {

    private Long answerId;
    private Long surveyId;
    private String employeeEmail;
    private boolean positive;

    public ClientAnswerDto() {}

    public ClientAnswerDto(Long answerId, Long surveyId, String employeeEmail, boolean positive) {
        this.answerId = answerId;
        this.surveyId = surveyId;
        this.employeeEmail = employeeEmail;
        this.positive = positive;
    }

    public Long getAnswerId() { return answerId; }
    public Long getSurveyId() { return surveyId; }
    public String getEmployeeEmail() { return employeeEmail; }
    public boolean isPositive() { return positive; }

    @Override
    public String toString() {
        return "ClientAnswerDto{" +
                "answerId=" + answerId +
                ", surveyId=" + surveyId +
                ", email='" + employeeEmail + '\'' +
                ", positive=" + positive +
                '}';
    }
}
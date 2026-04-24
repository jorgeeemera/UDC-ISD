package es.udc.ws.app.model.answer;

import java.time.LocalDateTime;
import java.util.Objects;

public class Answer {
    private Long answerId;
    private Long surveyId;
    private String employeeEmail;
    private boolean positive;
    private LocalDateTime answerDate;

    public Answer(Long surveyId, String employeeEmail, boolean positive, LocalDateTime answerDate) {
        this.surveyId = surveyId;
        this.employeeEmail = employeeEmail;
        this.positive = positive;
        this.answerDate = answerDate;
    }

    public Answer(Long answerId, Long surveyId, String employeeEmail,
                  boolean positive, LocalDateTime answerDate) {
        this.answerId = answerId;
        this.surveyId = surveyId;
        this.employeeEmail = employeeEmail;
        this.positive = positive;
        this.answerDate = answerDate;
    }

    public Long getAnswerId() { return answerId; }
    public void setAnswerId(Long answerId) { this.answerId = answerId; }
    public Long getSurveyId() { return surveyId; }
    public void setSurveyId(Long surveyId) { this.surveyId = surveyId; }
    public String getEmployeeEmail() { return employeeEmail; }
    public void setEmployeeEmail(String employeeEmail) { this.employeeEmail = employeeEmail; }
    public boolean isPositive() { return positive; }
    public void setPositive(boolean positive) { this.positive = positive; }
    public LocalDateTime getAnswerDate() { return answerDate; }
    public void setAnswerDate(LocalDateTime answerDate) { this.answerDate = answerDate; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Answer)) return false;
        return Objects.equals(answerId, ((Answer) o).answerId);
    }
    @Override public int hashCode() { return Objects.hashCode(answerId); }
}


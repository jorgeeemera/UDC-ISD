package es.udc.ws.app.model.survey;

import java.time.LocalDateTime;
import java.util.Objects;

public class Survey {
    private Long surveyId;
    private String question;
    private LocalDateTime creationDate;
    private LocalDateTime endDate;
    private boolean cancelled;
    private int positiveCount;
    private int negativeCount;

    public Survey(String question, LocalDateTime endDate) {
        this.question = question;
        this.endDate = endDate;
        this.positiveCount = 0;
        this.negativeCount = 0;
    }

    public Survey(Long surveyId, String question, LocalDateTime creationDate,
                  LocalDateTime endDate, boolean cancelled) {
        this.surveyId = surveyId;
        this.question = question;
        this.creationDate = creationDate;
        this.endDate = endDate;
        this.cancelled = cancelled;
        this.positiveCount = 0;
        this.negativeCount = 0;
    }

    public Survey(Long surveyId, String question, LocalDateTime creationDate,
                  LocalDateTime endDate, boolean cancelled,
                  int positiveCount, int negativeCount) {
        this.surveyId = surveyId;
        this.question = question;
        this.creationDate = creationDate;
        this.endDate = endDate;
        this.cancelled = cancelled;
        this.positiveCount = positiveCount;
        this.negativeCount = negativeCount;
    }

    public Long getSurveyId() { return surveyId; }
    public void setSurveyId(Long surveyId) { this.surveyId = surveyId; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    public int getPositiveCount() { return positiveCount; }
    public void setPositiveCount(int positiveCount) { this.positiveCount = positiveCount; }
    public int getNegativeCount() { return negativeCount; }
    public void setNegativeCount(int negativeCount) { this.negativeCount = negativeCount; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Survey)) return false;
        return Objects.equals(surveyId, ((Survey) o).surveyId);
    }
    @Override public int hashCode() { return Objects.hashCode(surveyId); }
}


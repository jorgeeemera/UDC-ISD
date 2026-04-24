package es.udc.ws.app.restservice.dto;

public class RestSurveyDto {

    private Long surveyId;
    private String question;
    private String endDate;
    private long positiveCount;
    private long negativeCount;
    private boolean cancelled;

    public RestSurveyDto() {}

    public RestSurveyDto(String question, String endDate) {
        this(null, question, endDate, 0, 0, false);
    }

    public RestSurveyDto(Long surveyId, String question, String endDate,
                         long positiveCount, long negativeCount, boolean cancelled) {
        this.surveyId = surveyId;
        this.question = question;
        this.endDate = endDate;
        this.positiveCount = positiveCount;
        this.negativeCount = negativeCount;
        this.cancelled = cancelled;
    }

    public Long getSurveyId() { return surveyId; }
    public void setSurveyId(Long surveyId) { this.surveyId = surveyId; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public long getPositiveCount() { return positiveCount; }
    public void setPositiveCount(long positiveCount) { this.positiveCount = positiveCount; }

    public long getNegativeCount() { return negativeCount; }
    public void setNegativeCount(long negativeCount) { this.negativeCount = negativeCount; }

    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
}

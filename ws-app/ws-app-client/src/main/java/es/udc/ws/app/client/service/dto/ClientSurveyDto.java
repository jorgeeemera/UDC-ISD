package es.udc.ws.app.client.service.dto;

public class ClientSurveyDto {

    private Long surveyId;
    private String question;
    private String endDate;
    private long positiveCount;
    private long negativeCount;
    private boolean cancelled;

    public ClientSurveyDto() {}

    // Para enviar una nueva encuesta (crear)
    public ClientSurveyDto(String question, String endDate) {
        this.question = question;
        this.endDate = endDate;
    }

    // Para recibir encuestas desde el servidor
    public ClientSurveyDto(Long surveyId, String question, String endDate,
                           long positiveCount, long negativeCount, boolean cancelled) {
        this.surveyId = surveyId;
        this.question = question;
        this.endDate = endDate;
        this.positiveCount = positiveCount;
        this.negativeCount = negativeCount;
        this.cancelled = cancelled;
    }

    // Getters y setters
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

    @Override
    public String toString() {
        return "ClientSurveyDto{" +
                "surveyId=" + surveyId +
                ", question='" + question + '\'' +
                ", endDate='" + endDate + '\'' +
                ", positiveCount=" + positiveCount +
                ", negativeCount=" + negativeCount +
                ", cancelled=" + cancelled +
                '}';
    }
}

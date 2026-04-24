package es.udc.ws.app.restservice.dto;
import es.udc.ws.app.model.answer.Answer;

public class AnswerToRestAnswerDtoConversor {
    public static RestAnswerDto toRestAnswerDto(Answer answer) {
        return new RestAnswerDto(
                answer.getAnswerId(),
                answer.getSurveyId(),
                answer.getEmployeeEmail(),
                answer.isPositive()
        );
    }
}

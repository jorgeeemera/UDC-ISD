package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.answer.Answer;
import es.udc.ws.app.thrift.ThriftAnswerDto;

import java.util.List;
import java.util.stream.Collectors;

public class AnswerToThriftAnswerDtoConversor {

    public static ThriftAnswerDto toThriftAnswerDto(Answer answer) {
        return new ThriftAnswerDto(
                answer.getAnswerId(),
                answer.getSurveyId(),
                answer.getEmployeeEmail(),
                answer.isPositive()
        );
    }

    public static List<ThriftAnswerDto> toThriftAnswerDtos(List<Answer> answers) {
        return answers.stream()
                .map(AnswerToThriftAnswerDtoConversor::toThriftAnswerDto)
                .collect(Collectors.toList());
    }
}

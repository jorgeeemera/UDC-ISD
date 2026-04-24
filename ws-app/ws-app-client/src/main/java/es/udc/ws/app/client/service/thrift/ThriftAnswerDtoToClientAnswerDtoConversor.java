package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.dto.ClientAnswerDto;
import es.udc.ws.app.thrift.ThriftAnswerDto;

import java.util.List;
import java.util.stream.Collectors;

public class ThriftAnswerDtoToClientAnswerDtoConversor {

    public static ClientAnswerDto toClientAnswerDto(ThriftAnswerDto answer) {
        return new ClientAnswerDto(
                answer.getAnswerId(),
                answer.getSurveyId(),
                answer.getEmployeeEmail(),
                answer.isPositive()
        );
    }

    public static List<ClientAnswerDto> toClientAnswerDtos(List<ThriftAnswerDto> answers) {
        return answers.stream()
                .map(ThriftAnswerDtoToClientAnswerDtoConversor::toClientAnswerDto)
                .collect(Collectors.toList());
    }
}

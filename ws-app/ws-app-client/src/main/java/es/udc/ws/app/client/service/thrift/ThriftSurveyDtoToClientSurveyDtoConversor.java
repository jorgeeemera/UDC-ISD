package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.app.thrift.ThriftSurveyDto;

import java.util.List;
import java.util.stream.Collectors;

public class ThriftSurveyDtoToClientSurveyDtoConversor {

    public static ClientSurveyDto toClientSurveyDto(ThriftSurveyDto survey) {
        return new ClientSurveyDto(
                survey.getSurveyId(),
                survey.getQuestion(),
                survey.getEndDate(),
                survey.getPositiveCount(),
                survey.getNegativeCount(),
                survey.isCancelled()
        );
    }

    public static List<ClientSurveyDto> toClientSurveyDtos(List<ThriftSurveyDto> surveys) {
        return surveys.stream()
                .map(ThriftSurveyDtoToClientSurveyDtoConversor::toClientSurveyDto)
                .collect(Collectors.toList());
    }
}

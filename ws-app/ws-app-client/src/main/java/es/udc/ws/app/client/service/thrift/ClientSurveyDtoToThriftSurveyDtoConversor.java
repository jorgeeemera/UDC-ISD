package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.app.thrift.ThriftSurveyDto;

public class ClientSurveyDtoToThriftSurveyDtoConversor {

    public static ThriftSurveyDto toThriftSurveyDto(ClientSurveyDto survey) {
        return new ThriftSurveyDto(
                survey.getSurveyId(),
                survey.getQuestion(),
                survey.getEndDate(),
                survey.getPositiveCount(),
                survey.getNegativeCount(),
                survey.isCancelled()
        );
    }
}

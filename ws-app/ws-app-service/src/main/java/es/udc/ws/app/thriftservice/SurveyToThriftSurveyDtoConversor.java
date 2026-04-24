package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.thrift.ThriftSurveyDto;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class SurveyToThriftSurveyDtoConversor {

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static ThriftSurveyDto toThriftSurveyDto(Survey survey) {
        return new ThriftSurveyDto(
                survey.getSurveyId(),
                survey.getQuestion(),
                survey.getEndDate().format(formatter),
                survey.getPositiveCount(),
                survey.getNegativeCount(),
                survey.isCancelled()
        );
    }

    public static List<ThriftSurveyDto> toThriftSurveyDtos(List<Survey> surveys) {
        return surveys.stream()
                .map(SurveyToThriftSurveyDtoConversor::toThriftSurveyDto)
                .collect(Collectors.toList());
    }
}


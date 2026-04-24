package es.udc.ws.app.restservice.dto;

import es.udc.ws.app.model.survey.Survey;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class SurveyToRestSurveyDtoConversor {

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static RestSurveyDto toRestSurveyDto(Survey survey) {

        return new RestSurveyDto(
                survey.getSurveyId(),
                survey.getQuestion(),
                survey.getEndDate().format(formatter),
                survey.getPositiveCount(),
                survey.getNegativeCount(),
                survey.isCancelled()
        );
    }

    public static List<RestSurveyDto> toRestSurveyDtos(List<Survey> surveys) {
        return surveys.stream()
                .map(SurveyToRestSurveyDtoConversor::toRestSurveyDto)
                .collect(Collectors.toList());
    }
}

package es.udc.ws.app.thriftservice;

import es.udc.ws.app.model.answer.Answer;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.app.thrift.*;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.util.List;

public class ThriftAppServiceImpl implements ThriftAppService.Iface {

    @Override
    public ThriftSurveyDto createSurvey(ThriftSurveyDto surveyDto)
            throws ThriftInputValidationException {

        Survey survey = new Survey(
                surveyDto.getQuestion(),
                java.time.LocalDateTime.parse(surveyDto.getEndDate())
        );

        try {
            Survey created = AppServiceFactory.getService().createSurvey(survey);
            return SurveyToThriftSurveyDtoConversor.toThriftSurveyDto(created);
        } catch (InputValidationException e) {
            throw new ThriftInputValidationException(e.getMessage());
        }
    }

    @Override
    public List<ThriftSurveyDto> findSurveys(String keywords, boolean onlyActive) {
        List<Survey> surveys =
                AppServiceFactory.getService().findSurveys(keywords, onlyActive);

        return SurveyToThriftSurveyDtoConversor.toThriftSurveyDtos(surveys);
    }

    @Override
    public ThriftSurveyDto getInfoSurveys(long surveyId)
            throws ThriftInstanceNotFoundException {
        try {
            Survey survey =
                    AppServiceFactory.getService().getInfoSurveys(surveyId);
            return SurveyToThriftSurveyDtoConversor.toThriftSurveyDto(survey);
        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(
                    e.getInstanceId().toString(),
                    e.getInstanceType().substring(
                            e.getInstanceType().lastIndexOf('.') + 1)
            );
        }
    }

    @Override
    public ThriftAnswerDto answerSurvey(long surveyId, String employeeEmail, boolean positive)
            throws ThriftInputValidationException,
            ThriftInstanceNotFoundException,
            ThriftSurveyFinishedException,
            ThriftSurveyCancelledException {

        try {
            Answer answer = AppServiceFactory.getService()
                    .answerSurvey(surveyId, employeeEmail, positive);

            return AnswerToThriftAnswerDtoConversor.toThriftAnswerDto(answer);

        } catch (InputValidationException e) {
            throw new ThriftInputValidationException(e.getMessage());

        } catch (InstanceNotFoundException e) {
            throw new ThriftInstanceNotFoundException(
                    e.getInstanceId().toString(),
                    e.getInstanceType().substring(
                            e.getInstanceType().lastIndexOf('.') + 1)
            );

        } catch (SurveyFinishedException e) {
            throw new ThriftSurveyFinishedException(
                    e.getSurveyId(),
                    e.getEndDate().toString()
            );

        } catch (SurveyCancelledException e) {
            throw new ThriftSurveyCancelledException(e.getSurveyId());
        }
    }

    @Override
    public void cancelSurvey(long surveyId)
            throws ThriftInstanceNotFoundException,
            ThriftSurveyFinishedException,
            ThriftSurveyCancelledException {
        throw new UnsupportedOperationException("TT-3: Not implemented");
    }

    @Override
    public List<ThriftAnswerDto> getAnswersSurvey(long surveyId, boolean onlyPositive)
            throws ThriftInstanceNotFoundException {
        throw new UnsupportedOperationException("TT-3: Not implemented");
    }
}

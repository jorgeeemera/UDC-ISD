package es.udc.ws.app.client.service;

import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.app.client.service.dto.ClientAnswerDto;
import es.udc.ws.app.client.service.exceptions.*;

import java.util.List;

public interface ClientSurveyService {

    Long addSurvey(ClientSurveyDto survey)
            throws ClientInputValidationException;

    ClientSurveyDto findSurvey(Long surveyId)
            throws ClientInstanceNotFoundException;

    List<ClientSurveyDto> findSurveys(String keywords);

    Long answerSurvey(Long surveyId, String email, boolean positive)
            throws ClientInstanceNotFoundException,
            ClientInputValidationException,
            ClientSurveyFinishedException,
            ClientSurveyCancelledException;

    List<ClientAnswerDto> findAnswers(Long surveyId, boolean onlyPositive)
            throws ClientInstanceNotFoundException;

    void cancelSurvey(Long surveyId)
            throws ClientInstanceNotFoundException,
            ClientSurveyFinishedException,
            ClientSurveyCancelledException;
}
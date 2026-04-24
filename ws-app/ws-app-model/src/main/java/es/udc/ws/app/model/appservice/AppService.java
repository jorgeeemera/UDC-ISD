package es.udc.ws.app.model.appservice;

import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.model.answer.Answer;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.exceptions.InputValidationException;
import java.util.List;

public interface AppService {

    Survey createSurvey(Survey survey) throws InputValidationException;

    List<Survey> findSurveys(String keywords, boolean onlyActive);

    Survey getInfoSurveys(Long surveyId) throws InstanceNotFoundException;

    Answer answerSurvey(Long surveyId, String employeeEmail, boolean positive)
            throws InstanceNotFoundException, InputValidationException, SurveyFinishedException, SurveyCancelledException;

    void cancelSurvey(Long surveyId)
            throws InstanceNotFoundException, SurveyFinishedException, SurveyCancelledException;

    List<Answer> getAnswersSurvey(Long surveyId, boolean onlyPositive)
            throws InstanceNotFoundException;
}

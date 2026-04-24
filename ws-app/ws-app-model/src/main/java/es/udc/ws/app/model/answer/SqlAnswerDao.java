package es.udc.ws.app.model.answer;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.sql.Connection;
import java.util.List;

public interface SqlAnswerDao {
    Answer create(Connection c, Answer a);
    void update(Connection c, Answer a) throws InstanceNotFoundException;
    List<Answer> findBySurvey(Connection c, Long surveyId, Boolean onlyPositive);
    Answer find(Connection c, Long answerId) throws InstanceNotFoundException;
    Answer findBySurveyAndEmail(Connection c, Long surveyId, String employeeEmail) throws InstanceNotFoundException;
    void remove(Connection c, Long answerId) throws InstanceNotFoundException;
}


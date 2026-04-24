package es.udc.ws.app.model.survey;

import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.sql.Connection;
import java.util.List;

public interface SqlSurveyDao {
    Survey create(Connection c, Survey s);

    Survey find(Connection c, Long surveyId) throws InstanceNotFoundException;

    List<Survey> find(Connection c, String keywords, boolean onlyActive);

    void update(Connection c, Survey survey) throws InstanceNotFoundException;

    void remove(Connection c, Long surveyId) throws InstanceNotFoundException;
}


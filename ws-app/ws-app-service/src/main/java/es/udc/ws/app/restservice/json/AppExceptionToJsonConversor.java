package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.util.json.ObjectMapperFactory;

public class AppExceptionToJsonConversor {

    public static ObjectNode toObjectNode(Exception ex) {

        if (ex instanceof SurveyCancelledException) {
            return toSurveyCancelledException((SurveyCancelledException) ex);
        }

        if (ex instanceof SurveyFinishedException) {
            return toSurveyFinishedException((SurveyFinishedException) ex);
        }

        // Fallback defensivo (no debería pasar)
        ObjectNode node = ObjectMapperFactory.instance().createObjectNode();
        node.put("errorType", "InternalError");
        node.put("message", ex.getMessage());
        return node;
    }

    public static ObjectNode toSurveyCancelledException(
            SurveyCancelledException ex) {

        ObjectNode node = ObjectMapperFactory.instance().createObjectNode();
        node.put("errorType", "SurveyCancelled");
        node.put("surveyId", ex.getSurveyId());
        node.put("message", ex.getMessage());
        return node;
    }

    public static ObjectNode toSurveyFinishedException(
            SurveyFinishedException ex) {

        ObjectNode node = ObjectMapperFactory.instance().createObjectNode();
        node.put("errorType", "SurveyFinished");
        node.put("surveyId", ex.getSurveyId());
        node.put("endDate", ex.getEndDate().toString());
        node.put("message", ex.getMessage());
        return node;
    }
}

package es.udc.ws.app.client.service.rest.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.udc.ws.app.client.service.exceptions.ClientInputValidationException;
import es.udc.ws.app.client.service.exceptions.ClientInstanceNotFoundException;
import es.udc.ws.app.client.service.exceptions.ClientSurveyCancelledException;
import es.udc.ws.app.client.service.exceptions.ClientSurveyFinishedException;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

import java.io.InputStream;
import java.time.LocalDateTime;

public class JsonToClientExceptionConversor {

    public static Exception fromBadRequest(InputStream ex)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode rootNode = mapper.readTree(ex);

            String message = rootNode.get("message").textValue();
            return new ClientInputValidationException(message);

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static Exception fromNotFound(InputStream ex) throws ParsingException {
        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode rootNode = mapper.readTree(ex);

            String instanceId = rootNode.get("instanceId").asText();
            String instanceType = rootNode.get("instanceType").asText();

            return new ClientInstanceNotFoundException(instanceId, instanceType);

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static Exception fromForbidden(InputStream ex)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode node = mapper.readTree(ex);

            String errorType = node.get("errorType").asText();

            switch (errorType) {
                case "SurveyCancelled":
                    Long cancelledId = node.get("surveyId").asLong();
                    return new ClientSurveyCancelledException(cancelledId);

                case "SurveyFinished":
                    Long finishedId = node.get("surveyId").asLong();
                    String dateStr = node.get("endDate").asText();
                    LocalDateTime endDate = LocalDateTime.parse(dateStr);
                    return new ClientSurveyFinishedException(finishedId, endDate);

                default:
                    throw new ParsingException("Unknown 403 error: " + errorType);
            }

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

}

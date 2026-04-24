package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import es.udc.ws.app.restservice.dto.RestAnswerDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

import java.io.IOException;
import java.io.InputStream;

public class JsonToRestAnswerDtoConversor {
    public static RestAnswerDto toRestAnswerDto(InputStream jsonAnswer)
            throws ParsingException {
        try {
            JsonNode node = ObjectMapperFactory.instance().readTree(jsonAnswer);

            Long surveyId = node.get("surveyId").longValue();
            String email = node.get("employeeEmail").textValue();
            boolean positive = node.get("positive").booleanValue();

            return new RestAnswerDto(surveyId, email, positive);

        } catch (IOException e) {
            throw new ParsingException(e);
        }
    }

    public static ObjectNode toObjectNode(RestAnswerDto dto) {
        ObjectNode answer = ObjectMapperFactory.instance().createObjectNode();

        if (dto.getAnswerId() != null)
            answer.put("answerId", dto.getAnswerId());

        answer.put("surveyId", dto.getSurveyId());
        answer.put("employeeEmail", dto.getEmployeeEmail());
        answer.put("positive", dto.isPositive());

        return answer;
    }
}
package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import es.udc.ws.app.restservice.dto.RestSurveyDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class JsonToRestSurveyDtoConversor {

    public static RestSurveyDto toRestSurveyDto(InputStream jsonSurvey)
            throws ParsingException {

        try {
            JsonNode rootNode = ObjectMapperFactory.instance().readTree(jsonSurvey);

            String question = rootNode.get("question").textValue();
            String endDate = rootNode.get("endDate").textValue();

            return new RestSurveyDto(question, endDate);

        } catch (IOException e) {
            throw new ParsingException(e);
        }
    }

    public static ObjectNode toObjectNode(RestSurveyDto dto) {
        ObjectNode surveyObject = ObjectMapperFactory.instance().createObjectNode();

        if (dto.getSurveyId() != null)
            surveyObject.put("surveyId", dto.getSurveyId());

        surveyObject.put("question", dto.getQuestion());
        surveyObject.put("endDate", dto.getEndDate());
        surveyObject.put("positiveCount", dto.getPositiveCount());
        surveyObject.put("negativeCount", dto.getNegativeCount());
        surveyObject.put("cancelled", dto.isCancelled());

        return surveyObject;
    }

    public static ArrayNode toArrayNode(List<RestSurveyDto> surveys) {
        ArrayNode array = ObjectMapperFactory.instance().createArrayNode();
        for (RestSurveyDto dto : surveys)
            array.add(toObjectNode(dto));
        return array;
    }
}

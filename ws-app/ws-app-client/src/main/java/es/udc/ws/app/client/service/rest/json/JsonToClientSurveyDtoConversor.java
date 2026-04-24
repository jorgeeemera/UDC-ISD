package es.udc.ws.app.client.service.rest.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class JsonToClientSurveyDtoConversor {

    public static ObjectNode toObjectNode(ClientSurveyDto survey) throws IOException {

        ObjectNode surveyObject = ObjectMapperFactory.instance().createObjectNode();

        if (survey.getSurveyId() != null) {
            surveyObject.put("surveyId", survey.getSurveyId());
        }
        surveyObject.put("question", survey.getQuestion());
        surveyObject.put("endDate", survey.getEndDate());

        return surveyObject;
    }

    public static ClientSurveyDto toClientSurveyDto(InputStream jsonSurvey)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode rootNode = mapper.readTree(jsonSurvey);

            Long id = rootNode.has("surveyId") ? rootNode.get("surveyId").longValue() : null;

            return new ClientSurveyDto(
                    id,
                    rootNode.get("question").textValue(),
                    rootNode.get("endDate").textValue(),
                    rootNode.get("positiveCount").longValue(),
                    rootNode.get("negativeCount").longValue(),
                    rootNode.get("cancelled").booleanValue()
            );

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static List<ClientSurveyDto> toClientSurveyDtos(InputStream jsonSurveys)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode rootNode = mapper.readTree(jsonSurveys);

            if (!rootNode.isArray()) {
                throw new ParsingException("Expected JSON array");
            }

            List<ClientSurveyDto> surveys = new ArrayList<>();

            for (JsonNode node : rootNode) {
                Long id = node.has("surveyId") ? node.get("surveyId").longValue() : null;

                surveys.add(new ClientSurveyDto(
                        id,
                        node.get("question").textValue(),
                        node.get("endDate").textValue(),
                        node.get("positiveCount").longValue(),
                        node.get("negativeCount").longValue(),
                        node.get("cancelled").booleanValue()
                ));
            }

            return surveys;

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }
}

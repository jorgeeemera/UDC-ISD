package es.udc.ws.app.client.service.rest.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.udc.ws.app.client.service.dto.ClientAnswerDto;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.json.exceptions.ParsingException;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class JsonToClientAnswerDtoConversor {

    public static ClientAnswerDto toClientAnswerDto(InputStream json)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode node = mapper.readTree(json);

            Long answerId = node.has("answerId") ? node.get("answerId").asLong() : null;

            return new ClientAnswerDto(
                    answerId,
                    node.get("surveyId").asLong(),
                    node.get("employeeEmail").asText(),
                    node.get("positive").asBoolean()
            );

        } catch (Exception e) {
            throw new ParsingException(e);
        }
    }

    public static List<ClientAnswerDto> toClientAnswerDtos(InputStream json)
            throws ParsingException {

        try {
            ObjectMapper mapper = ObjectMapperFactory.instance();
            JsonNode root = mapper.readTree(json);

            if (!root.isArray()) {
                throw new ParsingException("Expected JSON array");
            }

            List<ClientAnswerDto> results = new ArrayList<>();

            for (JsonNode node : root) {
                Long answerId = node.has("answerId") ? node.get("answerId").asLong() : null;

                results.add(new ClientAnswerDto(
                        answerId,
                        node.get("surveyId").asLong(),
                        node.get("employeeEmail").asText(),
                        node.get("positive").asBoolean()
                ));
            }

            return results;

        } catch (Exception ex) {
            throw new ParsingException(ex);
        }
    }
}
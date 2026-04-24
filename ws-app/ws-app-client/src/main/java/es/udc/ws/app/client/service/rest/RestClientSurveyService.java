package es.udc.ws.app.client.service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.client.service.ClientSurveyService;
import es.udc.ws.app.client.service.dto.ClientAnswerDto;
import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.app.client.service.exceptions.ClientInputValidationException;
import es.udc.ws.app.client.service.exceptions.ClientInstanceNotFoundException;
import es.udc.ws.app.client.service.exceptions.ClientSurveyCancelledException;
import es.udc.ws.app.client.service.exceptions.ClientSurveyFinishedException;
import es.udc.ws.app.client.service.rest.json.JsonToClientAnswerDtoConversor;
import es.udc.ws.app.client.service.rest.json.JsonToClientExceptionConversor;
import es.udc.ws.app.client.service.rest.json.JsonToClientSurveyDtoConversor;
import es.udc.ws.util.configuration.ConfigurationParametersManager;
import es.udc.ws.util.json.ObjectMapperFactory;
import org.apache.hc.client5.http.fluent.Request;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpStatus;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

public class RestClientSurveyService implements ClientSurveyService {

    private final static String ENDPOINT_ADDRESS_PARAMETER =
            "RestClientSurveyService.endpointAddress";

    private String endpointAddress;

    private synchronized String getEndpointAddress() {
        if (endpointAddress == null) {
            endpointAddress = ConfigurationParametersManager.getParameter(
                    ENDPOINT_ADDRESS_PARAMETER);
        }
        return endpointAddress;
    }

    private void validateStatusCode(int successCode, ClassicHttpResponse response)
            throws Exception {

        try {

            int statusCode = response.getCode();

            /* Éxito */
            if (statusCode == successCode) {
                return;
            }

            /* Errores */
            switch (statusCode) {
                case HttpStatus.SC_NOT_FOUND ->
                        throw JsonToClientExceptionConversor
                                .fromNotFound(response.getEntity().getContent());

                case HttpStatus.SC_BAD_REQUEST ->
                        throw JsonToClientExceptionConversor
                                .fromBadRequest(response.getEntity().getContent());

                case HttpStatus.SC_FORBIDDEN ->
                        throw JsonToClientExceptionConversor
                                .fromForbidden(response.getEntity().getContent());

                default ->
                        throw new RuntimeException(
                                "HTTP error; status code = " + statusCode);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long addSurvey(ClientSurveyDto survey)
            throws ClientInputValidationException {

        try {
            // Convertimos DTO → JSON
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ObjectMapper mapper = ObjectMapperFactory.instance();
            mapper.writeValue(out, JsonToClientSurveyDtoConversor.toObjectNode(survey));

            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request.post(getEndpointAddress() + "surveys")
                            .bodyStream(new ByteArrayInputStream(out.toByteArray()),
                                    ContentType.APPLICATION_JSON)
                            .execute().returnResponse();

            int status = response.getCode();

            if (status == 201) {
                // created → devolver id
                return JsonToClientSurveyDtoConversor
                        .toClientSurveyDto(response.getEntity().getContent())
                        .getSurveyId();
            }

            if (status == 400) {
                throw JsonToClientExceptionConversor.fromBadRequest(
                        response.getEntity().getContent());
            }

            throw new RuntimeException("HTTP error: " + status);

        } catch (ClientInputValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ClientSurveyDto findSurvey(Long surveyId)
            throws ClientInstanceNotFoundException {

        try {

            String url = getEndpointAddress() + "surveys/" + surveyId;

            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request.get(url)
                            .execute().returnResponse();

            int status = response.getCode();

            if (status == 200) {
                return JsonToClientSurveyDtoConversor
                        .toClientSurveyDto(response.getEntity().getContent());
            }

            if (status == 404) {
                throw (ClientInstanceNotFoundException)
                        JsonToClientExceptionConversor.fromNotFound(
                                response.getEntity().getContent());
            }

            throw new RuntimeException("HTTP error " + status);

        } catch (ClientInstanceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClientSurveyDto> findSurveys(String keywords) {

        try {
            String url = getEndpointAddress() +
                    "surveys?keywords=" + URLEncoder.encode(keywords, "UTF-8");

            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request.get(url)
                            .execute().returnResponse();

            int status = response.getCode();

            if (status == 200) {
                return JsonToClientSurveyDtoConversor
                        .toClientSurveyDtos(response.getEntity().getContent());
            }

            throw new RuntimeException("HTTP error " + status);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long answerSurvey(Long surveyId, String email, boolean positive)
            throws ClientInstanceNotFoundException,
            ClientInputValidationException,
            ClientSurveyFinishedException,
            ClientSurveyCancelledException {

        try {

            // Construir JSON a enviar
            ObjectMapper mapper = ObjectMapperFactory.instance();
            ObjectNode root = mapper.createObjectNode();

            root.put("surveyId", surveyId);
            root.put("employeeEmail", email);
            root.put("positive", positive);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            mapper.writeValue(out, root);

            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request.post(getEndpointAddress() + "answers")
                            .bodyStream(new ByteArrayInputStream(out.toByteArray()),
                                    ContentType.APPLICATION_JSON)
                            .execute()
                            .returnResponse();

            int status = response.getCode();

            if (status == 201) {
                return JsonToClientAnswerDtoConversor
                        .toClientAnswerDto(response.getEntity().getContent())
                        .getAnswerId();
            }

            if (status == 400)
                throw (ClientInputValidationException)
                        JsonToClientExceptionConversor.fromBadRequest(
                                response.getEntity().getContent());

            if (status == 404)
                throw (ClientInstanceNotFoundException)
                        JsonToClientExceptionConversor.fromNotFound(
                                response.getEntity().getContent());

            if (status == 403) {
                throw JsonToClientExceptionConversor
                        .fromForbidden(response.getEntity().getContent());
            }

            throw new RuntimeException("HTTP error: " + status);

        } catch (ClientInstanceNotFoundException |
                 ClientInputValidationException |
                 ClientSurveyFinishedException |
                 ClientSurveyCancelledException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClientAnswerDto> findAnswers(Long surveyId, boolean onlyPositive)
            throws ClientInstanceNotFoundException {

        try {
            String url = getEndpointAddress() + "answers/" + surveyId +
                    "?onlyPositive=" + onlyPositive;

            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request.get(url).execute().returnResponse();

            int status = response.getCode();

            if (status == 200) {
                return JsonToClientAnswerDtoConversor
                        .toClientAnswerDtos(response.getEntity().getContent());
            }

            if (status == 404) {
                throw (ClientInstanceNotFoundException)
                        JsonToClientExceptionConversor.fromNotFound(
                                response.getEntity().getContent());
            }

            throw new RuntimeException("HTTP error " + status);

        } catch (ClientInstanceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void cancelSurvey(Long surveyId)
            throws ClientInstanceNotFoundException,
            ClientSurveyFinishedException,
            ClientSurveyCancelledException {

        try {
            ClassicHttpResponse response =
                    (ClassicHttpResponse) Request
                            .delete(getEndpointAddress() + "surveys/" + surveyId)
                            .execute()
                            .returnResponse();

            validateStatusCode(HttpStatus.SC_NO_CONTENT, response);

        } catch (ClientInstanceNotFoundException |
                 ClientSurveyFinishedException |
                 ClientSurveyCancelledException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

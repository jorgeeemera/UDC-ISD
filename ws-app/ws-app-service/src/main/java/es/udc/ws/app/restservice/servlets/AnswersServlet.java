package es.udc.ws.app.restservice.servlets;

import com.fasterxml.jackson.databind.node.ArrayNode;
import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.app.restservice.dto.AnswerToRestAnswerDtoConversor;
import es.udc.ws.app.restservice.dto.RestAnswerDto;
import es.udc.ws.app.restservice.json.AppExceptionToJsonConversor;
import es.udc.ws.app.restservice.json.JsonToRestAnswerDtoConversor;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.json.ObjectMapperFactory;
import es.udc.ws.util.servlet.RestHttpServletTemplate;
import es.udc.ws.util.servlet.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class AnswersServlet extends RestHttpServletTemplate {

    // =====================================================
    // POST /answers  → responder a encuesta
    // =====================================================
    @Override
    protected void processPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, InputValidationException, InstanceNotFoundException {

        ServletUtils.checkEmptyPath(req);

        RestAnswerDto restDto =
                JsonToRestAnswerDtoConversor.toRestAnswerDto(req.getInputStream());

        AppService service = AppServiceFactory.getService();

        try {
            var answer = service.answerSurvey(
                    restDto.getSurveyId(),
                    restDto.getEmployeeEmail(),
                    restDto.isPositive()
            );

            RestAnswerDto createdDto =
                    AnswerToRestAnswerDtoConversor.toRestAnswerDto(answer);

            String answerURL = ServletUtils.normalizePath(req.getRequestURL().toString())
                    + "/" + createdDto.getAnswerId();

            Map<String, String> headers = Map.of("Location", answerURL);

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_CREATED,
                    JsonToRestAnswerDtoConversor.toObjectNode(createdDto),
                    headers
            );

        } catch (SurveyCancelledException e) {

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_FORBIDDEN,
                    AppExceptionToJsonConversor.toSurveyCancelledException(e),
                    null
            );

        } catch (SurveyFinishedException e) {

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_FORBIDDEN,
                    AppExceptionToJsonConversor.toSurveyFinishedException(e),
                    null
            );
        }
    }

    // =====================================================
    // GET /answers/{surveyId}?onlyPositive=...
    // =====================================================
    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, InputValidationException, InstanceNotFoundException {

        Long surveyId = ServletUtils.getIdFromPath(req, "answer");

        boolean onlyPositive = false;
        String onlyPositiveParam = req.getParameter("onlyPositive");
        if (onlyPositiveParam != null) {
            onlyPositive = Boolean.parseBoolean(onlyPositiveParam);
        }

        AppService service = AppServiceFactory.getService();
        var answers = service.getAnswersSurvey(surveyId, onlyPositive);

        ArrayNode arrayNode = ObjectMapperFactory.instance().createArrayNode();
        for (var answer : answers) {
            arrayNode.add(
                    JsonToRestAnswerDtoConversor.toObjectNode(
                            AnswerToRestAnswerDtoConversor.toRestAnswerDto(answer)
                    )
            );
        }

        ServletUtils.writeServiceResponse(
                resp,
                HttpServletResponse.SC_OK,
                arrayNode,
                null
        );
    }
}

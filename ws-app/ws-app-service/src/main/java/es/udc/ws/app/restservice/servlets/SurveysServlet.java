package es.udc.ws.app.restservice.servlets;

import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.app.restservice.dto.RestSurveyDto;
import es.udc.ws.app.restservice.dto.SurveyToRestSurveyDtoConversor;
import es.udc.ws.app.restservice.json.AppExceptionToJsonConversor;
import es.udc.ws.app.restservice.json.JsonToRestSurveyDtoConversor;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.servlet.RestHttpServletTemplate;
import es.udc.ws.util.servlet.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

public class SurveysServlet extends RestHttpServletTemplate {

    // =====================================================
    // POST /surveys  → crear encuesta
    // =====================================================
    @Override
    protected void processPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, InputValidationException {

        String path = ServletUtils.normalizePath(req.getPathInfo());

        if (path == null || path.isEmpty()) {

            RestSurveyDto restSurvey =
                    JsonToRestSurveyDtoConversor.toRestSurveyDto(req.getInputStream());

            LocalDateTime endDate = LocalDateTime.parse(restSurvey.getEndDate());
            Survey survey = new Survey(restSurvey.getQuestion(), endDate);

            AppService service = AppServiceFactory.getService();
            Survey created = service.createSurvey(survey);

            RestSurveyDto createdDto =
                    SurveyToRestSurveyDtoConversor.toRestSurveyDto(created);

            String surveyUrl =
                    ServletUtils.normalizePath(req.getRequestURL().toString())
                            + "/" + created.getSurveyId();

            Map<String, String> headers = Map.of("Location", surveyUrl);

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_CREATED,
                    JsonToRestSurveyDtoConversor.toObjectNode(createdDto),
                    headers
            );
            return;
        }

        throw new InputValidationException("Invalid Request: invalid path " + path);
    }

    // =====================================================
    // GET /surveys  → buscar encuestas
    // GET /surveys/{id} → info encuesta
    // =====================================================
    @Override
    protected void processGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, InputValidationException, InstanceNotFoundException {

        String path = ServletUtils.normalizePath(req.getPathInfo());
        AppService service = AppServiceFactory.getService();

        if (path == null || path.isEmpty()) {

            String keywords = req.getParameter("keywords");
            if (keywords == null) keywords = "";

            var surveys = service.findSurveys(keywords, true);
            var dtos = SurveyToRestSurveyDtoConversor.toRestSurveyDtos(surveys);

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_OK,
                    JsonToRestSurveyDtoConversor.toArrayNode(dtos),
                    null
            );
            return;
        }

        Long surveyId = ServletUtils.getIdFromPath(req, "survey");
        Survey survey = service.getInfoSurveys(surveyId);

        RestSurveyDto dto = SurveyToRestSurveyDtoConversor.toRestSurveyDto(survey);

        ServletUtils.writeServiceResponse(
                resp,
                HttpServletResponse.SC_OK,
                JsonToRestSurveyDtoConversor.toObjectNode(dto),
                null
        );
    }

    // =====================================================
    // DELETE /surveys/{id} → cancelar encuesta
    // =====================================================
    @Override
    protected void processDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, InputValidationException, InstanceNotFoundException {

        Long surveyId = ServletUtils.getIdFromPath(req, "survey");
        AppService service = AppServiceFactory.getService();

        try {
            service.cancelSurvey(surveyId);

            ServletUtils.writeServiceResponse(
                    resp,
                    HttpServletResponse.SC_NO_CONTENT,
                    null,
                    null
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
}

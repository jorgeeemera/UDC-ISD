package es.udc.ws.app.client.service.thrift;

import es.udc.ws.app.client.service.ClientSurveyService;
import es.udc.ws.app.client.service.dto.ClientAnswerDto;
import es.udc.ws.app.client.service.dto.ClientSurveyDto;
import es.udc.ws.app.client.service.exceptions.*;
import es.udc.ws.app.thrift.*;
import es.udc.ws.util.configuration.ConfigurationParametersManager;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.THttpClient;
import org.apache.thrift.transport.TTransport;
import org.apache.thrift.transport.TTransportException;

import java.time.LocalDateTime;
import java.util.List;

public class ThriftClientSurveyService implements ClientSurveyService {

    private static final String ENDPOINT_ADDRESS_PARAMETER =
            "ThriftClientSurveyService.endpointAddress";

    private static final String endpointAddress =
            ConfigurationParametersManager.getParameter(ENDPOINT_ADDRESS_PARAMETER);

    @Override
    public Long addSurvey(ClientSurveyDto survey)
            throws ClientInputValidationException {

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();

            ThriftSurveyDto created =
                    client.createSurvey(
                            ClientSurveyDtoToThriftSurveyDtoConversor
                                    .toThriftSurveyDto(survey));

            return created.getSurveyId();

        } catch (ThriftInputValidationException e) {
            throw new ClientInputValidationException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public ClientSurveyDto findSurvey(Long surveyId)
            throws ClientInstanceNotFoundException {

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();

            return ThriftSurveyDtoToClientSurveyDtoConversor
                    .toClientSurveyDto(client.getInfoSurveys(surveyId));

        } catch (ThriftInstanceNotFoundException e) {
            throw new ClientInstanceNotFoundException(
                    e.getInstanceId(), e.getInstanceType());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public List<ClientSurveyDto> findSurveys(String keywords) {

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();

            return ThriftSurveyDtoToClientSurveyDtoConversor
                    .toClientSurveyDtos(client.findSurveys(keywords, false));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void cancelSurvey(Long surveyId)
            throws ClientInstanceNotFoundException,
            ClientSurveyFinishedException,
            ClientSurveyCancelledException {

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();
            client.cancelSurvey(surveyId);

        } catch (ThriftInstanceNotFoundException e) {
            throw new ClientInstanceNotFoundException(
                    e.getInstanceId(), e.getInstanceType());

        } catch (ThriftSurveyFinishedException e) {
            throw new ClientSurveyFinishedException(
                    e.getSurveyId(), LocalDateTime.parse(e.getEndDate()));

        } catch (ThriftSurveyCancelledException e) {
            throw new ClientSurveyCancelledException(e.getSurveyId());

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

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();

            ThriftAnswerDto answer =
                    client.answerSurvey(surveyId, email, positive);

            return answer.getAnswerId();

        } catch (ThriftInputValidationException e) {
            throw new ClientInputValidationException(e.getMessage());

        } catch (ThriftInstanceNotFoundException e) {
            throw new ClientInstanceNotFoundException(
                    e.getInstanceId(), e.getInstanceType());

        } catch (ThriftSurveyFinishedException e) {
            throw new ClientSurveyFinishedException(
                    e.getSurveyId(), LocalDateTime.parse(e.getEndDate()));

        } catch (ThriftSurveyCancelledException e) {
            throw new ClientSurveyCancelledException(e.getSurveyId());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public List<ClientAnswerDto> findAnswers(Long surveyId, boolean onlyPositive)
            throws ClientInstanceNotFoundException {

        ThriftAppService.Client client = getClient();

        try (TTransport transport = client.getInputProtocol().getTransport()) {

            transport.open();

            return ThriftAnswerDtoToClientAnswerDtoConversor
                    .toClientAnswerDtos(
                            client.getAnswersSurvey(surveyId, onlyPositive));

        } catch (ThriftInstanceNotFoundException e) {
            throw new ClientInstanceNotFoundException(
                    e.getInstanceId(), e.getInstanceType());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    /* =======================
       Client factory
       ======================= */

    private ThriftAppService.Client getClient() {

        try {
            TTransport transport = new THttpClient(endpointAddress);
            TProtocol protocol = new TBinaryProtocol(transport);
            return new ThriftAppService.Client(protocol);

        } catch (TTransportException e) {
            throw new RuntimeException(e);
        }
    }
}

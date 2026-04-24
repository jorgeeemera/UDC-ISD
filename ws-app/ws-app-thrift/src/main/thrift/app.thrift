namespace java es.udc.ws.app.thrift

/* =======================
   DTOs
   ======================= */

struct ThriftSurveyDto {
    1: i64 surveyId
    2: string question
    3: string endDate          // ISO-8601 (LocalDateTime.toString)
    4: i64 positiveCount
    5: i64 negativeCount
    6: bool cancelled
}

struct ThriftAnswerDto {
    1: i64 answerId
    2: i64 surveyId
    3: string employeeEmail
    4: bool positive
}

/* =======================
   Exceptions
   ======================= */

exception ThriftInputValidationException {
    1: string message
}

exception ThriftInstanceNotFoundException {
    1: string instanceId
    2: string instanceType
}

exception ThriftSurveyCancelledException {
    1: i64 surveyId
}

exception ThriftSurveyFinishedException {
    1: i64 surveyId
    2: string endDate          // ISO-8601
}

/* =======================
   Service
   ======================= */

service ThriftAppService {

    /* --------
       Grupo 1
       -------- */

    ThriftSurveyDto createSurvey(1: ThriftSurveyDto survey)
        throws (1: ThriftInputValidationException e)

    list<ThriftSurveyDto> findSurveys(
        1: string keywords,
        2: bool onlyActive
    )

    /* --------
       Grupo 2
       -------- */

    ThriftSurveyDto getInfoSurveys(1: i64 surveyId)
        throws (1: ThriftInstanceNotFoundException e)

    ThriftAnswerDto answerSurvey(
        1: i64 surveyId,
        2: string employeeEmail,
        3: bool positive
    ) throws (
        1: ThriftInputValidationException ive,
        2: ThriftInstanceNotFoundException infe,
        3: ThriftSurveyFinishedException sfe,
        4: ThriftSurveyCancelledException sce
    )

    /* --------
       Grupo 3
       -------- */

    void cancelSurvey(1: i64 surveyId)
        throws (
            1: ThriftInstanceNotFoundException infe,
            2: ThriftSurveyFinishedException sfe,
            3: ThriftSurveyCancelledException sce
        )

    list<ThriftAnswerDto> getAnswersSurvey(
        1: i64 surveyId,
        2: bool onlyPositive
    ) throws (1: ThriftInstanceNotFoundException e)
}

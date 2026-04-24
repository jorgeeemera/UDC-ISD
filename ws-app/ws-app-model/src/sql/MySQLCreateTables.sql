-- ----------------------------------------------------------------------------
-- Model
-------------------------------------------------------------------------------
DROP TABLE IF EXISTS Answer;
DROP TABLE IF EXISTS Survey;

CREATE TABLE Survey (
    surveyId       BIGINT NOT NULL AUTO_INCREMENT,
    question       VARCHAR(255) NOT NULL,
    creationDate   TIMESTAMP NOT NULL,
    endDate        TIMESTAMP NOT NULL,
    cancelled      BOOLEAN NOT NULL,
    positiveCount  INT NOT NULL DEFAULT 0,
    negativeCount  INT NOT NULL DEFAULT 0,
    CONSTRAINT SurveyPK PRIMARY KEY (surveyId)
);

CREATE TABLE Answer (
    answerId       BIGINT NOT NULL AUTO_INCREMENT,
    surveyId       BIGINT NOT NULL,
    employeeEmail  VARCHAR(255) NOT NULL,
    positive       BOOLEAN NOT NULL,
    answerDate     TIMESTAMP NOT NULL,
    CONSTRAINT AnswerPK PRIMARY KEY (answerId),
    CONSTRAINT AnswerSurveyFK FOREIGN KEY (surveyId) REFERENCES Survey(surveyId),
    CONSTRAINT UK_SurveyEmail UNIQUE (surveyId, employeeEmail)
);
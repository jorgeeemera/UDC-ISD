package es.udc.ws.app.model.appservice;

import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.model.answer.Answer;
import es.udc.ws.app.model.survey.SqlSurveyDao;
import es.udc.ws.app.model.survey.SqlSurveyDaoFactory;
import es.udc.ws.app.model.util.exceptions.SurveyCancelledException;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.sql.DataSourceLocator;
import es.udc.ws.app.model.util.ModelConstants;
import es.udc.ws.app.model.answer.SqlAnswerDao;
import es.udc.ws.app.model.answer.SqlAnswerDaoFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import javax.sql.DataSource;


public class AppServiceImpl implements AppService {

    private final DataSource ds = DataSourceLocator.getDataSource(ModelConstants.APP_DATA_SOURCE);
    private final SqlSurveyDao surveyDao = SqlSurveyDaoFactory.getDao();
    private final SqlAnswerDao answerDao = SqlAnswerDaoFactory.getDao();

    @Override
    public Survey createSurvey(Survey survey) throws InputValidationException {
        if (survey == null) throw new InputValidationException("survey is null");
        if (survey.getQuestion() == null || survey.getQuestion().trim().isEmpty()) {
            throw new InputValidationException("question must not be blank");
        }
        if (survey.getEndDate() == null) {
            throw new InputValidationException("endDate must not be null");
        }
        if (!survey.getEndDate().isAfter(LocalDateTime.now())) {
            throw new InputValidationException("endDate must be in the future");
        }

        survey.setCreationDate(LocalDateTime.now());
        survey.setCancelled(false);
        survey.setPositiveCount(0);
        survey.setNegativeCount(0);

        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);
                Survey created = surveyDao.create(c, survey);
                c.commit();
                return created;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw (e instanceof RuntimeException) ? (RuntimeException) e : new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Survey> findSurveys(String keywords, boolean onlyActive) {
        try (Connection c = ds.getConnection()) {
            return surveyDao.find(c, keywords, onlyActive);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Survey getInfoSurveys(Long surveyId) throws InstanceNotFoundException {
        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                c.setAutoCommit(false);

                Survey s = surveyDao.find(c, surveyId);

                List<Answer> allAnswers = answerDao.findBySurvey(c, surveyId, false);

                int positiveCount = 0;
                for (Answer a : allAnswers) {
                    if (a.isPositive()) {
                        positiveCount++;
                    }
                }

                s.setPositiveCount(positiveCount);
                s.setNegativeCount(allAnswers.size() - positiveCount);

                c.commit();
                return s;
            } catch (InstanceNotFoundException e) {
                c.commit();
                throw e;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw (e instanceof RuntimeException) ? (RuntimeException) e : new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



    @Override
    public Answer answerSurvey(Long surveyId, String employeeEmail, boolean positive)
            throws InstanceNotFoundException, InputValidationException,
            SurveyFinishedException, SurveyCancelledException {

        if (employeeEmail == null || employeeEmail.trim().isEmpty()) {
            throw new InputValidationException("employeeEmail must not be blank");
        }

        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);

                Survey survey = surveyDao.find(c, surveyId);

                if (survey.isCancelled()) {
                    throw new SurveyCancelledException(surveyId);
                }
                if (!survey.getEndDate().isAfter(LocalDateTime.now())) {
                    throw new SurveyFinishedException(surveyId, survey.getEndDate());
                }

                LocalDateTime now = LocalDateTime.now();

                Answer previousAnswer = null;
                try {
                    previousAnswer = answerDao.findBySurveyAndEmail(c, surveyId, employeeEmail);
                } catch (InstanceNotFoundException e) {
                }

                Answer result;

                if (previousAnswer == null) {
                    result = new Answer(surveyId, employeeEmail, positive, now);
                    answerDao.create(c, result);

                    if (positive) {
                        survey.setPositiveCount(survey.getPositiveCount() + 1);
                    } else {
                        survey.setNegativeCount(survey.getNegativeCount() + 1);
                    }

                } else {
                    boolean oldPositive = previousAnswer.isPositive();

                    previousAnswer.setPositive(positive);
                    previousAnswer.setAnswerDate(now);
                    answerDao.update(c, previousAnswer);

                    result = previousAnswer;

                    if (oldPositive != positive) {
                        if (positive) {
                            survey.setPositiveCount(survey.getPositiveCount() + 1);
                            survey.setNegativeCount(survey.getNegativeCount() - 1);
                        } else {
                            survey.setPositiveCount(survey.getPositiveCount() - 1);
                            survey.setNegativeCount(survey.getNegativeCount() + 1);
                        }
                    }
                }

                surveyDao.update(c, survey);

                c.commit();
                return result;

            } catch (InstanceNotFoundException | SurveyFinishedException | SurveyCancelledException ex) {
                c.commit();
                throw ex;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw (e instanceof RuntimeException) ? (RuntimeException) e : new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void cancelSurvey(Long surveyId)
            throws InstanceNotFoundException, SurveyFinishedException, SurveyCancelledException {

        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);

                Survey s = surveyDao.find(c, surveyId);

                if (s.isCancelled()) {
                    throw new SurveyCancelledException(surveyId);
                }
                if (!s.getEndDate().isAfter(LocalDateTime.now())) {
                    throw new SurveyFinishedException(surveyId, s.getEndDate());
                }

                s.setCancelled(true);
                surveyDao.update(c, s);

                c.commit();

            } catch (InstanceNotFoundException | SurveyFinishedException | SurveyCancelledException ex) {
                c.commit();
                throw ex;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw (ex instanceof RuntimeException) ? (RuntimeException) ex : new RuntimeException(ex);
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public List<Answer> getAnswersSurvey(Long surveyId, boolean onlyPositive)
            throws InstanceNotFoundException {
        try (Connection c = ds.getConnection()) {
            surveyDao.find(c, surveyId);
            return answerDao.findBySurvey(c, surveyId, onlyPositive);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

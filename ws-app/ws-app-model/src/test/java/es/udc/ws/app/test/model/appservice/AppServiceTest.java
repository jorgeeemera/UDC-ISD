package es.udc.ws.app.test.model.appservice;

import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.survey.Survey;
import es.udc.ws.app.model.survey.SqlSurveyDao;
import es.udc.ws.app.model.survey.SqlSurveyDaoFactory;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.sql.DataSourceLocator;
import es.udc.ws.util.sql.SimpleDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import es.udc.ws.app.model.answer.Answer;
import es.udc.ws.app.model.answer.SqlAnswerDao;
import es.udc.ws.app.model.answer.SqlAnswerDaoFactory;
import es.udc.ws.app.model.util.exceptions.SurveyFinishedException;

import static es.udc.ws.app.model.util.ModelConstants.APP_DATA_SOURCE;
import static org.junit.jupiter.api.Assertions.*;

public class AppServiceTest {

    private static AppService appService;
    private static SqlSurveyDao surveyDao;
    private static SqlAnswerDao answerDao;

    @BeforeAll
    public static void init() {
        DataSource ds = new SimpleDataSource();
        DataSourceLocator.addDataSource(APP_DATA_SOURCE, ds);
        appService = AppServiceFactory.getService();
        surveyDao = SqlSurveyDaoFactory.getDao();
        answerDao = SqlAnswerDaoFactory.getDao();
    }

    /* ======================= */
    /* Helpers de limpieza SQL */
    /* ======================= */

    private void hardDeleteAnswersBySurvey(Long surveyId) {
        DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        SqlAnswerDao answerDao = SqlAnswerDaoFactory.getDao();

        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);

                List<Answer> answers = new ArrayList<>();
                answers.addAll(answerDao.findBySurvey(c, surveyId, true));
                answers.addAll(answerDao.findBySurvey(c, surveyId, false));

                for (Answer a : answers) {
                    try {
                        answerDao.remove(c, a.getAnswerId());
                    } catch (InstanceNotFoundException e) {
                    }
                }

                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw (e instanceof RuntimeException)
                        ? (RuntimeException) e
                        : new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void hardDeleteSurvey(Long surveyId) {
        hardDeleteAnswersBySurvey(surveyId);

        DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        SqlSurveyDao surveyDao = SqlSurveyDaoFactory.getDao();

        try (Connection c = ds.getConnection()) {
            try {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);

                try {
                    surveyDao.remove(c, surveyId);
                } catch (InstanceNotFoundException e) {
                }

                c.commit();

            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw (ex instanceof RuntimeException) ? (RuntimeException) ex : new RuntimeException(ex);
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private boolean readCancelledFlag(Long surveyId) {
        DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT cancelled FROM Survey WHERE surveyId=?")) {
            ps.setLong(1, surveyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /* ================ */
    /* Tests de servicio*/
    /* ================ */

    @Test
    public void testCreateSurvey() throws Exception {
        Survey input = new Survey("¿Te gusta el teletrabajo?", LocalDateTime.now().plusDays(7).withNano(0));
        Survey created = null;
        try {
            created = appService.createSurvey(input);

            assertNotNull(created, "createSurvey debe devolver una encuesta");
            assertNotNull(created.getSurveyId(), "surveyId debe venir asignado");
            assertNotNull(created.getCreationDate(), "creationDate debe venir asignada");
            assertEquals(input.getQuestion(), created.getQuestion(), "La pregunta debe coincidir");
            assertEquals(input.getEndDate(), created.getEndDate(), "La fecha fin debe coincidir");
        } finally {
            if (created != null) {
                hardDeleteSurvey(created.getSurveyId());
            }
        }
    }

    /* ================================ */
    /* Tests específicos del DAO Survey */
    /* ================================ */

    @Test
    public void testFindByKeywords_onlyActive() throws Exception {
        // Preparamos datos: 3 encuestas, 2 con "cafe" en la pregunta
        Survey s1 = null, s2 = null, s3 = null;
        try {
            s1 = appService.createSurvey(new Survey("cafe solo",  LocalDateTime.now().plusDays(2).withNano(0)));
            // Esta caducará (endDate pasada) para probar onlyActive=true
            s2 = appService.createSurvey(new Survey("cafe con leche", LocalDateTime.now().plusHours(1).withNano(0)));
            s3 = appService.createSurvey(new Survey("te verde", LocalDateTime.now().plusDays(3).withNano(0)));

            // Forzamos que s2 haya terminado (endDate en pasado), para que no salga con onlyActive=true
            DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
            try (Connection c = ds.getConnection()) {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);
                try (PreparedStatement ps = c.prepareStatement("UPDATE Survey SET endDate=? WHERE surveyId=?")) {
                    ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now().minusHours(2)));
                    ps.setLong(2, s2.getSurveyId());
                    ps.executeUpdate();
                }
                c.commit();

                // 1) onlyActive=false: deben aparecer las dos con "cafe"
                List<Survey> all = surveyDao.find(c, "cafe", false);
                final Long id1 = s1.getSurveyId();
                final Long id2 = s2.getSurveyId();
                final Long id3 = s3.getSurveyId();

                assertTrue(all.stream().anyMatch(s -> s.getSurveyId().equals(id1)));
                assertTrue(all.stream().anyMatch(s -> s.getSurveyId().equals(id2)));
                assertFalse(all.stream().anyMatch(s -> s.getSurveyId().equals(id3)));

                // 2) onlyActive=true: solo las que NO han terminado (s1 sí, s2 no)
                List<Survey> onlyActive = surveyDao.find(c, "cafe", true);
                assertTrue(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id1)));
                assertFalse(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id2)));
                assertFalse(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id3)));
            }
        } finally {
            if (s3 != null) hardDeleteSurvey(s3.getSurveyId());
            if (s2 != null) hardDeleteSurvey(s2.getSurveyId());
            if (s1 != null) hardDeleteSurvey(s1.getSurveyId());
        }
    }

    @Test
    public void testCreateSurvey_invalid_blankQuestion() {
        assertThrows(InputValidationException.class, () ->
                appService.createSurvey(new Survey("   ", LocalDateTime.now().plusDays(1).withNano(0)))
        );
    }

    @Test
    public void testCreateSurvey_invalid_nullEndDate() {
        assertThrows(InputValidationException.class, () ->
                appService.createSurvey(new Survey("Pregunta válida", null))
        );
    }

    @Test
    public void testCreateSurvey_invalid_pastEndDate() {
        assertThrows(InputValidationException.class, () ->
                appService.createSurvey(new Survey("Pregunta válida", LocalDateTime.now().minusMinutes(1).withNano(0)))
        );
    }

    @Test
    public void testGetInfo_returnsCountsAndFlags() throws Exception {
        Survey s = null;
        try {
            s = appService.createSurvey(new Survey("¿Café o té?", LocalDateTime.now().plusDays(1).withNano(0)));
            Long id = s.getSurveyId();

            DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
            try (Connection c = ds.getConnection()) {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Answer(surveyId, employeeEmail, positive, answerDate) VALUES (?,?,?,?)")) {
                    ps.setLong(1, id);
                    ps.setString(2, "a@a.es"); ps.setBoolean(3, true);  ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now())); ps.addBatch();
                    ps.setLong(1, id);
                    ps.setString(2, "b@b.es"); ps.setBoolean(3, true);  ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now())); ps.addBatch();
                    ps.setLong(1, id);
                    ps.setString(2, "c@c.es"); ps.setBoolean(3, false); ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now())); ps.addBatch();
                    ps.executeBatch();
                }
                c.commit();
            }

            Survey info = appService.getInfoSurveys(id);
            assertEquals(2, info.getPositiveCount());
            assertEquals(1, info.getNegativeCount());
            assertFalse(info.isCancelled());
            assertNotNull(info.getCreationDate());
            assertNotNull(info.getEndDate());
            assertEquals("¿Café o té?", info.getQuestion());
        } finally {
            if (s != null) {
                hardDeleteSurvey(s.getSurveyId());
            }
        }
    }

    @Test
    public void testGetInfo_notFound() {
        assertThrows(InstanceNotFoundException.class, () -> appService.getInfoSurveys(-1L));
    }

    @Test
    public void testFindSurveys_counts_and_onlyActive_viaService() throws Exception {
        Survey s1 = null, s2 = null, s3 = null;
        try {
            LocalDateTime now = LocalDateTime.now().withNano(0);
            s1 = appService.createSurvey(new Survey("cafe solo", now.plusDays(2)));
            s2 = appService.createSurvey(new Survey("cafe con leche", now.plusDays(2)));
            s3 = appService.createSurvey(new Survey("te verde", now.plusDays(3)));

            appService.answerSurvey(s1.getSurveyId(), "a@a.es", true);
            appService.answerSurvey(s1.getSurveyId(), "b@b.es", true);
            appService.answerSurvey(s1.getSurveyId(), "c@c.es", false);
            appService.answerSurvey(s2.getSurveyId(), "d@d.es", false);

            DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
            try (Connection c = ds.getConnection()) {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);
                try (PreparedStatement ps = c.prepareStatement("UPDATE Survey SET endDate=? WHERE surveyId=?")) {
                    ps.setTimestamp(1, Timestamp.valueOf(now.minusHours(1)));
                    ps.setLong(2, s2.getSurveyId());
                    ps.executeUpdate();
                }
                c.commit();
            }

            final Long id1 = s1.getSurveyId();
            final Long id2 = s2.getSurveyId();
            final Long id3 = s3.getSurveyId();

            List<Survey> all = appService.findSurveys("cafe", false);
            Survey r1 = all.stream().filter(s -> s.getSurveyId().equals(id1)).findFirst().orElse(null);
            Survey r2 = all.stream().filter(s -> s.getSurveyId().equals(id2)).findFirst().orElse(null);
            assertNotNull(r1);
            assertNotNull(r2);
            assertEquals(2, r1.getPositiveCount());
            assertEquals(1, r1.getNegativeCount());
            assertEquals(0, r2.getPositiveCount());
            assertEquals(1, r2.getNegativeCount());

            List<Survey> onlyActive = appService.findSurveys("cafe", true);
            assertTrue(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id1)));
            assertFalse(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id2)));
            assertFalse(onlyActive.stream().anyMatch(s -> s.getSurveyId().equals(id3)));
        } finally {
            if (s3 != null) hardDeleteSurvey(s3.getSurveyId());
            if (s2 != null) hardDeleteSurvey(s2.getSurveyId());
            if (s1 != null) hardDeleteSurvey(s1.getSurveyId());
        }
    }

    @Test
    public void testAnswerSurvey_create_then_update_countsReflectLatest() throws Exception {
        Survey s = null;
        try {
            LocalDateTime now = LocalDateTime.now().withNano(0);
            s = appService.createSurvey(new Survey("¿Te gusta el café?", now.plusDays(1)));
            Long id = s.getSurveyId();

            Answer a1 = appService.answerSurvey(id, "x@x.es", true);
            appService.answerSurvey(id, "y@y.es", false);

            assertNotNull(a1.getAnswerId());
            assertEquals(id, a1.getSurveyId());
            assertEquals("x@x.es", a1.getEmployeeEmail());
            assertTrue(a1.isPositive());
            assertNotNull(a1.getAnswerDate());

            Survey info1 = appService.getInfoSurveys(id);
            assertEquals(1, info1.getPositiveCount());
            assertEquals(1, info1.getNegativeCount());

            appService.answerSurvey(id, "x@x.es", false);

            Survey info2 = appService.getInfoSurveys(id);
            assertEquals(0, info2.getPositiveCount());
            assertEquals(2, info2.getNegativeCount());
        } finally {
            if (s != null) hardDeleteSurvey(s.getSurveyId());
        }
    }

    @Test
    public void testAnswerSurvey_invalidEmail_throws() throws Exception {
        Survey s = null;
        try {
            s = appService.createSurvey(new Survey("¿Pruebas email?", LocalDateTime.now().plusDays(1).withNano(0)));
            Long id = s.getSurveyId();
            assertThrows(InputValidationException.class,
                    () -> appService.answerSurvey(id, "   ", true));
        } finally {
            if (s != null) hardDeleteSurvey(s.getSurveyId());
        }
    }

    @Test
    public void testAnswerSurvey_finishedSurvey_throws() throws Exception {
        Survey s = null;
        try {
            LocalDateTime now = LocalDateTime.now().withNano(0);
            s = appService.createSurvey(new Survey("¿Finalizada?", now.plusHours(2)));
            Long id = s.getSurveyId();

            DataSource ds = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
            try (Connection c = ds.getConnection()) {
                c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                c.setAutoCommit(false);
                try (PreparedStatement ps = c.prepareStatement("UPDATE Survey SET endDate=? WHERE surveyId=?")) {
                    ps.setTimestamp(1, Timestamp.valueOf(now.minusHours(1)));
                    ps.setLong(2, id);
                    ps.executeUpdate();
                }
                c.commit();
            }

            assertThrows(SurveyFinishedException.class,
                    () -> appService.answerSurvey(id, "u@u.es", true));
        } finally {
            if (s != null) hardDeleteSurvey(s.getSurveyId());
        }
    }

}

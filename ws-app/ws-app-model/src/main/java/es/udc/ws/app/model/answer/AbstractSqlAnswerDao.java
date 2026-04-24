package es.udc.ws.app.model.answer;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

public abstract class AbstractSqlAnswerDao implements SqlAnswerDao {
    protected AbstractSqlAnswerDao() {
    }

    @Override
    public Answer find(Connection c, Long answerId) throws InstanceNotFoundException {
        final String q = "SELECT answerId, surveyId, employeeEmail, positive, answerDate FROM Answer WHERE answerId=?";
        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, answerId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new InstanceNotFoundException(answerId, Answer.class.getName());
            }

            Long surveyId = rs.getLong(2);
            String employeeEmail = rs.getString(3);
            boolean positive = rs.getBoolean(4);
            LocalDateTime answerDate = rs.getTimestamp(5).toLocalDateTime();

            return new Answer(answerId, surveyId, employeeEmail, positive, answerDate);
        }
        catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection c, Answer a) throws InstanceNotFoundException {
        final String q = "UPDATE Answer " +
                "SET surveyId = ?, employeeEmail = ?, positive = ?, answerDate = ? " +
                "WHERE answerId = ?";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, a.getSurveyId());
            ps.setString(2, a.getEmployeeEmail());
            ps.setBoolean(3, a.isPositive());
            ps.setTimestamp(4, Timestamp.valueOf(a.getAnswerDate()));
            ps.setLong(5, a.getAnswerId());

            int updatedRows = ps.executeUpdate();
            if (updatedRows == 0) {
                throw new InstanceNotFoundException(a.getAnswerId(), Answer.class.getName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Answer> findBySurvey(Connection c, Long surveyId, Boolean onlyPositive) {
        String q = "SELECT answerId, surveyId, employeeEmail, positive, answerDate FROM Answer WHERE surveyId = ?";
        if (Boolean.TRUE.equals(onlyPositive)) {
            q += " AND positive = TRUE";
        }
        q += " ORDER BY answerDate DESC";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, surveyId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Answer> answers = new ArrayList<>();
                while (rs.next()) {
                    answers.add(new Answer(
                            rs.getLong("answerId"),
                            rs.getLong("surveyId"),
                            rs.getString("employeeEmail"),
                            rs.getBoolean("positive"),
                            rs.getTimestamp("answerDate").toLocalDateTime()
                    ));
                }
                return answers;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Answer findBySurveyAndEmail(Connection c, Long surveyId, String employeeEmail)
            throws InstanceNotFoundException {

        final String q = "SELECT answerId, surveyId, employeeEmail, positive, answerDate " +
                "FROM Answer WHERE surveyId = ? AND employeeEmail = ?";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, surveyId);
            ps.setString(2, employeeEmail);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InstanceNotFoundException(
                            "surveyId=" + surveyId + ", employeeEmail=" + employeeEmail,
                            Answer.class.getName()
                    );
                }

                return new Answer(
                        rs.getLong("answerId"),
                        rs.getLong("surveyId"),
                        rs.getString("employeeEmail"),
                        rs.getBoolean("positive"),
                        rs.getTimestamp("answerDate").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void remove(Connection c, Long answerId) throws InstanceNotFoundException {
        final String q = "DELETE FROM Answer WHERE answerId = ?";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, answerId);

            int removedRows = ps.executeUpdate();
            if (removedRows == 0) {
                throw new InstanceNotFoundException(answerId, Answer.class.getName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
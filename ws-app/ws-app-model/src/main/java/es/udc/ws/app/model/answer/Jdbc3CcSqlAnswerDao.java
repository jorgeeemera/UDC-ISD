package es.udc.ws.app.model.answer;

import java.sql.*;

public class Jdbc3CcSqlAnswerDao extends AbstractSqlAnswerDao{
    @Override
    public Answer create(Connection c, Answer a) {
        final String q = "INSERT INTO Answer (surveyId, employeeEmail, positive, answerDate) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getSurveyId());
            ps.setString(2, a.getEmployeeEmail());
            ps.setBoolean(3, a.isPositive());
            ps.setTimestamp(4, Timestamp.valueOf(a.getAnswerDate()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("No se devolvió clave generada");
                a.setAnswerId(rs.getLong(1));
            }
            return a;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
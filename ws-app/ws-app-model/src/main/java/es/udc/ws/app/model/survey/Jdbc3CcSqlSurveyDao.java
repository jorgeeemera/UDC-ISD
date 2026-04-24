package es.udc.ws.app.model.survey;

import java.sql.*;

public class Jdbc3CcSqlSurveyDao extends AbstractSqlSurveyDao {

    @Override
    public Survey create(Connection c, Survey s) {
        final String q = "INSERT INTO Survey " +
                "(question, creationDate, endDate, cancelled, positiveCount, negativeCount) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = c.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getQuestion());
            ps.setTimestamp(2, Timestamp.valueOf(s.getCreationDate()));
            ps.setTimestamp(3, Timestamp.valueOf(s.getEndDate()));
            ps.setBoolean(4, s.isCancelled());
            ps.setInt(5, s.getPositiveCount());
            ps.setInt(6, s.getNegativeCount());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (!rs.next()) throw new SQLException("JDBC driver did not return generated key");
            Long surveyId = rs.getLong(1);

            return new Survey(
                    surveyId,
                    s.getQuestion(),
                    s.getCreationDate(),
                    s.getEndDate(),
                    s.isCancelled(),
                    s.getPositiveCount(),
                    s.getNegativeCount()
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
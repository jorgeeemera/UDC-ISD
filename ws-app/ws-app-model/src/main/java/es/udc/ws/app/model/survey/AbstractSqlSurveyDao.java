package es.udc.ws.app.model.survey;

import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.sql.*;
import java.util.List;

public abstract class AbstractSqlSurveyDao implements SqlSurveyDao {
    protected AbstractSqlSurveyDao() {
    }
    @Override
    public Survey find(Connection c, Long surveyId) throws InstanceNotFoundException {
        final String q =
                "SELECT surveyId, question, creationDate, endDate, cancelled, " +
                        "       positiveCount, negativeCount " +
                        "FROM Survey WHERE surveyId = ?";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, surveyId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InstanceNotFoundException(surveyId, Survey.class.getName());
                }

                return new Survey(
                        rs.getLong("surveyId"),
                        rs.getString("question"),
                        rs.getTimestamp("creationDate").toLocalDateTime(),
                        rs.getTimestamp("endDate").toLocalDateTime(),
                        rs.getBoolean("cancelled"),
                        rs.getInt("positiveCount"),
                        rs.getInt("negativeCount")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Survey> find(Connection c, String keywords, boolean onlyActive) {
        final StringBuilder q = new StringBuilder(
                "SELECT surveyId, question, creationDate, endDate, cancelled, " +
                        "       positiveCount, negativeCount " +
                        "FROM Survey " +
                        "WHERE LOWER(question) LIKE ?"
        );
        if (onlyActive) {
            q.append(" AND endDate > ?");
        }
        q.append(" ORDER BY creationDate DESC");

        try (PreparedStatement ps = c.prepareStatement(q.toString())) {
            String pattern = (keywords == null || keywords.isBlank())
                    ? "%"
                    : "%" + keywords.toLowerCase() + "%";
            ps.setString(1, pattern);

            int idx = 2;
            if (onlyActive) {
                ps.setTimestamp(idx++, Timestamp.valueOf(java.time.LocalDateTime.now()));
            }

            List<Survey> surveys = new java.util.ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    surveys.add(new Survey(
                            rs.getLong("surveyId"),
                            rs.getString("question"),
                            rs.getTimestamp("creationDate").toLocalDateTime(),
                            rs.getTimestamp("endDate").toLocalDateTime(),
                            rs.getBoolean("cancelled"),
                            rs.getInt("positiveCount"),
                            rs.getInt("negativeCount")
                    ));
                }
            }
            return surveys;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection c, Survey s) throws InstanceNotFoundException {
        final String q = "UPDATE Survey " +
                "SET question = ?, creationDate = ?, endDate = ?, cancelled = ?, " +
                "    positiveCount = ?, negativeCount = ? " +
                "WHERE surveyId = ?";

        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, s.getQuestion());
            ps.setTimestamp(2, Timestamp.valueOf(s.getCreationDate()));
            ps.setTimestamp(3, Timestamp.valueOf(s.getEndDate()));
            ps.setBoolean(4, s.isCancelled());
            ps.setInt(5, s.getPositiveCount());
            ps.setInt(6, s.getNegativeCount());
            ps.setLong(7, s.getSurveyId());

            int updatedRows = ps.executeUpdate();
            if (updatedRows == 0) {
                throw new InstanceNotFoundException(s.getSurveyId(), Survey.class.getName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void remove(Connection c, Long surveyId) throws InstanceNotFoundException {
        final String q = "DELETE FROM Survey WHERE surveyId = ?";
        try (PreparedStatement ps = c.prepareStatement(q)) {
            ps.setLong(1, surveyId);

            int removed = ps.executeUpdate();
            if (removed == 0) {
                throw new InstanceNotFoundException(surveyId, Survey.class.getName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
package es.udc.ws.app.model.survey;

public final class SqlSurveyDaoFactory {

    private static SqlSurveyDaoFactory instance = null;

    private static final SqlSurveyDao dao = new Jdbc3CcSqlSurveyDao();

    private SqlSurveyDaoFactory() {}

    public static synchronized SqlSurveyDaoFactory getInstance() {
        if (instance == null) {
            instance = new SqlSurveyDaoFactory();
        }
        return instance;
    }

    public static SqlSurveyDao getDao() {
        return dao;
    }
}

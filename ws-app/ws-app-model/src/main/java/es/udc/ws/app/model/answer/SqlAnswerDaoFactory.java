package es.udc.ws.app.model.answer;

public final class SqlAnswerDaoFactory {
    private static SqlAnswerDao instance;
    private SqlAnswerDaoFactory() {}

    public static synchronized SqlAnswerDao getDao() {
        if (instance == null) {
            instance = new Jdbc3CcSqlAnswerDao();
        }
        return instance;
    }

    public static synchronized void setDao(SqlAnswerDao dao) {
        instance = dao;
    }
}


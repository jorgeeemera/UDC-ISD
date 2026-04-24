package es.udc.ws.app.model.util.sql;

import javax.sql.DataSource;

public final class DataSourceLocator {

    private static DataSource ds;

    private DataSourceLocator() {}

    public static void setDataSource(DataSource dataSource) {
        ds = dataSource;
    }

    public static DataSource getDataSource(String name) {
        if (ds == null) {
            throw new RuntimeException("DataSource not configured");
        }
        return ds;
    }
}

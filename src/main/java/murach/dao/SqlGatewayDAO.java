package murach.dao;

import java.sql.*;
import murach.util.SQLUtil;

public class SqlGatewayDAO {

    public static String executeSql(String sqlStatement) {
        String sqlResult = "";

        // Mượn connection từ ConnectionPool
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        Statement statement = null;

        if (connection == null) {
            return "<p>Error: Unable to get a database connection from the pool.</p>";
        }

        try {
            statement = connection.createStatement();

            if (sqlStatement != null) {
                sqlStatement = sqlStatement.trim();
                if (sqlStatement.length() >= 6) {
                    String sqlType = sqlStatement.substring(0, 6);
                    if (sqlType.equalsIgnoreCase("select")) {
                        ResultSet resultSet = statement.executeQuery(sqlStatement);
                        sqlResult = SQLUtil.getHtmlTable(resultSet);
                        resultSet.close();
                    } else {
                        int i = statement.executeUpdate(sqlStatement);
                        if (i == 0) {
                            sqlResult = "<p>The statement executed successfully.</p>";
                        } else {
                            sqlResult = "<p>The statement executed successfully.<br>"
                                    + i + " row(s) affected.</p>";
                        }
                    }
                }
            }
        } catch (SQLException e) {
            sqlResult = "<p>Error executing the SQL statement: <br>"
                    + e.getMessage() + "</p>";
        } finally {
            DBUtil.closeStatement(statement);
            // Trả connection về lại Pool
            pool.freeConnection(connection);
        }

        return sqlResult;
    }
}
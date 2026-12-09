package murach.sql;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/sqlGateway")
public class SqlGatewayServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String sqlStatement = request.getParameter("sqlStatement");
        String sqlResult = "";

        try {
            // 1. Nạp driver PostgreSQL
            Class.forName("org.postgresql.Driver");

            // 2. Lấy thông tin kết nối từ biến môi trường Render (hoặc dùng mặc định ở máy cá nhân)
            String dbURL = System.getenv("DB_URL");
            String username = System.getenv("DB_USER");
            String password = System.getenv("DB_PASSWORD");

            if (dbURL == null || dbURL.isEmpty()) {
                dbURL = "jdbc:postgresql://localhost:5432/murach";
                username = "postgres";
                password = "omgclqjztr";
            }

            Connection connection = DriverManager.getConnection(dbURL, username, password);

            // 3. Tạo đối tượng Statement
            Statement statement = connection.createStatement();

            // 4. Phân tích và thực thi câu lệnh SQL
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

            // 5. Đóng kết nối
            statement.close();
            connection.close();

        } catch (ClassNotFoundException e) {
            sqlResult = "<p>Error loading the database driver: <br>"
                    + e.getMessage() + "</p>";
        } catch (SQLException e) {
            sqlResult = "<p>Error executing the SQL statement: <br>"
                    + e.getMessage() + "</p>";
        }

        HttpSession session = request.getSession();
        session.setAttribute("sqlResult", sqlResult);
        session.setAttribute("sqlStatement", sqlStatement);

        String url = "/index.jsp";
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
import java.io.*;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class TestCookieVuln extends HttpServlet {

    // ❌ Hardcoded credentials (Sensitive data exposure)
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "Admin@123";

    // ❌ Hardcoded secret key
    private static final String SECRET_KEY = "my-secret-key-123";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        /* =============================
           ❌ Insecure Cookie Handling
           ============================= */
        Cookie sessionCookie = new Cookie("SESSIONID", "ABC123XYZ");
        sessionCookie.setHttpOnly(false); // ❌ HttpOnly disabled
        sessionCookie.setSecure(false);   // ❌ Secure flag disabled
        response.addCookie(sessionCookie);

        /* =============================
           ❌ Reflected XSS
           ============================= */
        String username = request.getParameter("username");
        out.println("<h2>Welcome " + username + "</h2>");

        /* =============================
           ❌ SQL Injection
           ============================= */
        String userId = request.getParameter("id");
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/appdb", DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM users WHERE id = " + userId;
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                out.println("User: " + rs.getString("username"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        /* =============================
           ❌ Command Injection
           ============================= */
        String cmd = request.getParameter("cmd");
        Runtime.getRuntime().exec(cmd);

        /* =============================
           ❌ Path Traversal
           ============================= */
        String fileName = request.getParameter("file");
        File file = new File("/var/data/" + fileName);
        BufferedReader br = new BufferedReader(new FileReader(file));
        out.println(br.readLine());

        /* =============================
           ❌ Weak Cryptography
           ============================= */
        try {
            String data = "SensitiveData";
            String encrypted = Base64.getEncoder().encodeToString(data.getBytes());
            out.println("Encrypted Data: " + encrypted);
        } catch (Exception e) {
            e.printStackTrace();
        }

        /* =============================
           ❌ Open Redirect
           ============================= */
        String redirectUrl = request.getParameter("redirect");
        response.sendRedirect(redirectUrl);

        /* =============================
           ❌ Insecure Logging
           ============================= */
        System.out.println("User logged in with password: " + DB_PASSWORD);

        /* =============================
           ❌ Missing Authentication Check
           ============================= */
        out.println("Admin Panel Accessed Without Authentication!");

        out.close();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        /* =============================
           ❌ CSRF Vulnerability
           ============================= */
        String email = request.getParameter("email");
        System.out.println("Email updated to: " + email);

        /* =============================
           ❌ Deserialization Vulnerability
           ============================= */
        try {
            ObjectInputStream ois = new ObjectInputStream(request.getInputStream());
            Object obj = ois.readObject(); // ❌ Unsafe deserialization
            ois.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
#test

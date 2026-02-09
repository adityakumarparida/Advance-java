import java.sql.*;
import java.util.Scanner;

public class quiz {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int score = 0;

        String url = "jdbc:mysql://127.0.0.1:3306/quiz";
        String user = "root";
        String pass = "1234"; // change this

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            // ---------- STUDENT LOGIN ----------
            System.out.print("Enter Roll Number: ");
            int roll = sc.nextInt();
            System.out.print("Enter Password: ");
            String password = sc.next();

            PreparedStatement psLogin =
                    con.prepareStatement("SELECT * FROM student WHERE roll=? AND password=?");
            psLogin.setInt(1, roll);
            psLogin.setString(2, password);

            ResultSet rsLogin = psLogin.executeQuery();

            if (!rsLogin.next()) {
                System.out.println("❌ Invalid Login");
                return;
            }

            System.out.println("✅ Login Successful!");

            // ---------- QUIZ ----------
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM question");

            while (rs.next()) {
                System.out.println("\n" + rs.getString("question"));
                System.out.println("1. " + rs.getString("option1"));
                System.out.println("2. " + rs.getString("option2"));
                System.out.println("3. " + rs.getString("option3"));
                System.out.println("4. " + rs.getString("option4"));

                System.out.print("Answer (1-4): ");
                int ans = sc.nextInt();

                if (ans == rs.getInt("correct_option")) {
                    score++;
                }
            }

            // ---------- RESULT ----------
            String finalResult = (score >= 1) ? "PASS" : "FAIL";

            PreparedStatement psResult =
                    con.prepareStatement("INSERT INTO result VALUES (?, ?, ?)");
            psResult.setInt(1, roll);
            psResult.setInt(2, score);
            psResult.setString(3, finalResult);
            psResult.executeUpdate();

            System.out.println("\n===== RESULT =====");
            System.out.println("Marks: " + score);
            System.out.println("Status: " + finalResult);

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        sc.close();
    }
}
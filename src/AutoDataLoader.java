import java.io.*;
import java.sql.*;

public class AutoDataLoader {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/Auto";
        String user = "root";
        String password = "password";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            File file = new File("auto-mpg.data");
            BufferedReader br = new BufferedReader(new FileReader(file));

            String line;

            String sql = "INSERT INTO auto_mpg VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            while ((line = br.readLine()) != null) {

                line = line.replaceAll("\\?", "NULL");

                String[] data = line.trim().split("\\s+");

                if (data.length < 9) continue;

                ps.setDouble(1, Double.parseDouble(data[0]));   // mpg
                ps.setInt(2, Integer.parseInt(data[1]));         // cylinders
                ps.setDouble(3, Double.parseDouble(data[2]));    // displacement
                ps.setDouble(4, Double.parseDouble(data[3]));    // horsepower
                ps.setDouble(5, Double.parseDouble(data[4]));    // weight
                ps.setDouble(6, Double.parseDouble(data[5]));    // acceleration
                ps.setInt(7, Integer.parseInt(data[6]));         // model year
                ps.setInt(8, Integer.parseInt(data[7]));         // origin

                // car name is everything after index 8
                String carName = "";
                for (int i = 8; i < data.length; i++) {
                    carName += data[i] + " ";
                }

                ps.setString(9, carName.trim());

                ps.executeUpdate();
            }

            System.out.println("Data inserted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
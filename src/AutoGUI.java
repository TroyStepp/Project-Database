import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AutoGUI extends JFrame {

    private JTextField inputField;
    private JTable table;
    private Connection conn;

    public AutoGUI() {

        setTitle("Auto MPG Database");
        setSize(800, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        inputField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Enter command (ALL or MPG value): "));
        topPanel.add(inputField);
        topPanel.add(searchButton);

        table = new JTable();

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        connectDB();

        searchButton.addActionListener(e -> runQuery());

        setVisible(true);
    }

    private void connectDB() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/Auto", "root", "password"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void runQuery() {

        String input = inputField.getText().trim();

        try {
            String query;

            if (input.equalsIgnoreCase("ALL")) {
                query = "SELECT * FROM auto_mpg";
            } else {
                query = "SELECT * FROM auto_mpg WHERE mpg = " + input;
            }

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            table.setModel(buildTableModel(rs));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static javax.swing.table.TableModel buildTableModel(ResultSet rs)
            throws SQLException {

        java.sql.ResultSetMetaData metaData = rs.getMetaData();

        int columnCount = metaData.getColumnCount();
        java.util.Vector<String> columnNames = new java.util.Vector<>();
        java.util.Vector<java.util.Vector<Object>> data = new java.util.Vector<>();

        for (int column = 1; column <= columnCount; column++) {
            columnNames.add(metaData.getColumnName(column));
        }

        while (rs.next()) {
            java.util.Vector<Object> row = new java.util.Vector<>();

            for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                row.add(rs.getObject(columnIndex));
            }

            data.add(row);
        }

        return new javax.swing.table.DefaultTableModel(data, columnNames);
    }

    public static void main(String[] args) {
        new AutoGUI();
    }
}
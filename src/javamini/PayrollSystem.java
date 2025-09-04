package javamini;

import java.awt.GridLayout;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class PayrollSystem {
    private JFrame frame;
    private JTextField nameField, designationField, salaryField, taxField;
    private JButton addButton, updateButton, deleteButton, viewButton;
    private java.sql.Connection con;

    public PayrollSystem() {
        frame = new JFrame("Employee Payroll System");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 2));

        frame.add(new JLabel("Name:"));
        nameField = new JTextField();
        frame.add(nameField);

        frame.add(new JLabel("Designation:"));
        designationField = new JTextField();
        frame.add(designationField);

        frame.add(new JLabel("Salary:"));
        salaryField = new JTextField();
        frame.add(salaryField);

        frame.add(new JLabel("Tax (%):"));
        taxField = new JTextField();
        frame.add(taxField);

        addButton = new JButton("Add Employee");
        frame.add(addButton);
        
        updateButton = new JButton("Update Employee");
        frame.add(updateButton);

        deleteButton = new JButton("Delete Employee");
        frame.add(deleteButton);

        viewButton = new JButton("View All Employees");
        frame.add(viewButton);

        connectDatabase();

        addButton.addActionListener(e -> addEmployee());
        updateButton.addActionListener(e -> updateEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        viewButton.addActionListener(e -> viewEmployees());

        frame.setVisible(true);
    }

    private void connectDatabase() {
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/payroll_db", "root", "Bmw@5678");
            JOptionPane.showMessageDialog(frame, "Connected to Database!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Database Connection Failed!");
            ex.printStackTrace();
        }
    }

    private void addEmployee() {
        try {
            String sql = "INSERT INTO employees (name, designation, salary, tax) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, designationField.getText());
            pst.setDouble(3, Double.parseDouble(salaryField.getText()));
            pst.setDouble(4, Double.parseDouble(taxField.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Employee Added!");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateEmployee() {
        try {
            String empId = JOptionPane.showInputDialog("Enter Employee ID to Update:");
            String sql = "UPDATE employees SET name=?, designation=?, salary=?, tax=? WHERE emp_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, nameField.getText());
            pst.setString(2, designationField.getText());
            pst.setDouble(3, Double.parseDouble(salaryField.getText()));
            pst.setDouble(4, Double.parseDouble(taxField.getText()));
            pst.setInt(5, Integer.parseInt(empId));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Employee Updated!");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteEmployee() {
        try {
            String empId = JOptionPane.showInputDialog("Enter Employee ID to Delete:");
            String sql = "DELETE FROM employees WHERE emp_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, Integer.parseInt(empId));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Employee Deleted!");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void viewEmployees() {
        try {
            String sql = "SELECT * FROM employees";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append("ID: ").append(rs.getInt("emp_id"))
                  .append(", Name: ").append(rs.getString("name"))
                  .append(", Designation: ").append(rs.getString("designation"))
                  .append(", Salary: ₹").append(rs.getDouble("salary"))
                  .append(", Tax: ").append(rs.getDouble("tax")).append("%\n");
            }
            JOptionPane.showMessageDialog(frame, sb.toString());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new PayrollSystem();
    }
}
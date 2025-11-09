import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class TodoAppAWT extends Frame implements ActionListener {
    private CardLayout cardLayout;
    private Panel cardPanel;
   
    static final String JDBC_URL = "jdbc:mysql://localhost:3306/todo_app"; 
    static final String USER = "root"; 
    static final String PASSWORD = "Mysql@123rushi";
    private Connection connection;

    private TextField registerUsernameField, registerPasswordField, registerConfirmPasswordField, registerDobField;
    private Button registerButton;

    private TextField loginUsernameField, loginPasswordField;
    private Button loginButton;
  
    private TextField taskField, updateTaskField;
    private TextArea taskListArea;
    private Button addTaskButton, deleteTaskButton, updateTaskButton, logoutButton, exitButton;
    private Choice priorityChoice;
    private String loggedInUser = "";
 
    public TodoAppAWT() {
       
        setTitle("To-Do List Application");
        setSize(500, 400);
        setLayout(new BorderLayout());
        setVisible(true);
        
        cardLayout = new CardLayout();
        cardPanel = new Panel(cardLayout);
        add(cardPanel, BorderLayout.CENTER);
      
        try {
            connection = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
            System.out.println("Database connection established.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!");
        }
        addRegistrationPanel();
        addLoginPanel();
        addTodoPanel();
        cardLayout.show(cardPanel, "Register");
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });
    }
    private void addRegistrationPanel() {
        Panel registerPanel = new Panel(new GridLayout(6, 2, 10, 10));
        registerPanel.setBackground(Color.LIGHT_GRAY);
    
       
        Font font = new Font("Arial", Font.PLAIN, 14);
    
        registerPanel.add(new Label("Username:"));
        registerUsernameField = new TextField();
        registerUsernameField.setFont(font);
        registerPanel.add(registerUsernameField);
    
        registerPanel.add(new Label("Password:"));
        registerPasswordField = new TextField();
        registerPasswordField.setEchoChar('*');
        registerPasswordField.setFont(font);
        registerPanel.add(registerPasswordField);
    
        registerPanel.add(new Label("Confirm Password:"));
        registerConfirmPasswordField = new TextField();
        registerConfirmPasswordField.setEchoChar('*');
        registerConfirmPasswordField.setFont(font);
        registerPanel.add(registerConfirmPasswordField);
    
        registerPanel.add(new Label("Date of Birth (YYYY-MM-DD):"));
        registerDobField = new TextField();
        registerDobField.setFont(font);
        registerPanel.add(registerDobField);
        
        registerButton = new Button("Register");
        registerButton.setFont(font);
        registerButton.addActionListener(this);
        registerPanel.add(registerButton);
    
        
        Button loginButton = new Button("Already have an account? Login here.");
        loginButton.setFont(new Font("Arial", Font.PLAIN, 14));
        loginButton.setBackground(Color.WHITE);
        loginButton.setForeground(Color.BLUE);
        loginButton.setActionCommand("GoToLogin");  
        loginButton.addActionListener(this);
        registerPanel.add(loginButton);
    
        cardPanel.add(registerPanel, "Register");
    }    
    private void addLoginPanel() {
        Panel loginPanel = new Panel(new GridLayout(3, 2, 10, 10));
        loginPanel.setBackground(Color.LIGHT_GRAY);

        loginPanel.add(new Label("Username:"));
        loginUsernameField = new TextField();
        loginPanel.add(loginUsernameField);

        loginPanel.add(new Label("Password:"));
        loginPasswordField = new TextField();
        loginPasswordField.setEchoChar('*');
        loginPanel.add(loginPasswordField);

        loginButton = new Button("Login");
        loginButton.addActionListener(this);
        loginPanel.add(loginButton);

        cardPanel.add(loginPanel, "Login");
    }

   
    private void addTodoPanel() {
        Panel todoPanel = new Panel(new BorderLayout());
        todoPanel.setBackground(Color.LIGHT_GRAY);

       
        taskListArea = new TextArea();
        taskListArea.setEditable(false);
        todoPanel.add(taskListArea, BorderLayout.CENTER);

       
        Panel inputPanel = new Panel(new FlowLayout());
        inputPanel.setBackground(Color.YELLOW);

        taskField = new TextField(20);
        inputPanel.add(taskField);

        addTaskButton = new Button("Add Task");
        addTaskButton.addActionListener(this);
        inputPanel.add(addTaskButton);

        deleteTaskButton = new Button("Delete Task");
        deleteTaskButton.addActionListener(this);
        inputPanel.add(deleteTaskButton);

        updateTaskButton = new Button("Update Task");
        updateTaskButton.addActionListener(this);
        inputPanel.add(updateTaskButton);

        priorityChoice = new Choice();
        priorityChoice.add("Low");
        priorityChoice.add("Medium");
        priorityChoice.add("High");
        inputPanel.add(priorityChoice);

       
        updateTaskField = new TextField(20);
        inputPanel.add(updateTaskField);

        logoutButton = new Button("Logout");
        logoutButton.addActionListener(this);
        inputPanel.add(logoutButton);

        exitButton = new Button("Exit");
        exitButton.addActionListener(this);
        inputPanel.add(exitButton);

        todoPanel.add(inputPanel, BorderLayout.SOUTH);

        cardPanel.add(todoPanel, "ToDo");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == registerButton) {
                handleRegistration();
            } else if (e.getSource() == loginButton) {
                handleLogin();
            } else if (e.getActionCommand().equals("GoToLogin")) {
                cardLayout.show(cardPanel, "Login"); 
            } else if (e.getSource() == addTaskButton) {
                addTask();
            } else if (e.getSource() == deleteTaskButton) {
                deleteTask();
            } else if (e.getSource() == updateTaskButton) {
                updateTask();
            } else if (e.getSource() == logoutButton) {
                loggedInUser = "";
                cardLayout.show(cardPanel, "Login");
            } else if (e.getSource() == exitButton) {
                System.exit(0); 
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
    
    
    private void handleRegistration() throws SQLException {
        String username = registerUsernameField.getText().trim();
        String password = registerPasswordField.getText().trim();
        String confirmPassword = registerConfirmPasswordField.getText().trim();
        String dob = registerDobField.getText().trim();

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        String sql = "INSERT INTO users (name, password, dob) VALUES (?, ?, ?)";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);
        ps.setString(3, dob);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Registration successful!");
        cardLayout.show(cardPanel, "Login");
    }

    
    private void handleLogin() throws SQLException {
        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText().trim();

        String sql = "SELECT * FROM users WHERE name = ? AND password = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            loggedInUser = username;
            JOptionPane.showMessageDialog(this, "Login successful!");
            cardLayout.show(cardPanel, "ToDo");
            refreshTaskList();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }
    }

    
    private void addTask() throws SQLException {
        String task = taskField.getText().trim();
        String priority = priorityChoice.getSelectedItem();
        if (task.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task cannot be empty!");
            return;
        }

        String sql = "INSERT INTO todo (user_id, task, priority, deleted_task, updated_task, recent_task) "
                + "SELECT id, ?, ?, FALSE, FALSE, TRUE FROM users WHERE name = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, task);
        ps.setString(2, priority);
        ps.setString(3, loggedInUser);
        ps.executeUpdate();

        taskField.setText("");
        refreshTaskList(); 
    }

    
    private void deleteTask() throws SQLException {
        String task = taskField.getText().trim();
        if (task.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the task to delete!");
            return;
        }

        String sql = "UPDATE todo SET deleted_task = TRUE WHERE user_id = (SELECT id FROM users WHERE name = ?) AND task = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, loggedInUser);
        ps.setString(2, task);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Task deleted successfully!");
        refreshTaskList(); 
    }

   
    private void updateTask() throws SQLException {
        String oldTask = taskField.getText().trim();
        String newTask = updateTaskField.getText().trim();
        String newPriority = priorityChoice.getSelectedItem();

        if (oldTask.isEmpty() || newTask.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both old task and new task must be provided!");
            return;
        }

        String sql = "UPDATE todo SET task = ?, priority = ?, updated_task = TRUE WHERE user_id = (SELECT id FROM users WHERE name = ?) AND task = ?";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, newTask);
        ps.setString(2, newPriority);
        ps.setString(3, loggedInUser);
        ps.setString(4, oldTask);
        ps.executeUpdate();

        updateTaskField.setText(""); 
        refreshTaskList(); 
    }

   
    private void refreshTaskList() throws SQLException {
        taskListArea.setText(""); 
        String sql = "SELECT task, priority FROM todo WHERE user_id = (SELECT id FROM users WHERE name = ?) AND deleted_task = FALSE";
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, loggedInUser);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            String task = rs.getString("task");
            String priority = rs.getString("priority");
            taskListArea.append("Task: " + task + " | Priority: " + priority + "\n");
        }
    }

    public static void main(String[] args) {
        new TodoAppAWT();
    }
}

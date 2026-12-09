import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class mainFrame extends JFrame {

    private ManualPriorityQueue priorityQueue;
    private Incident[] allIncidents;
    private int incidentCount = 0;

    private JTextField tfID;
    private JTextField tfReporter;
    private JTextField tfLocation;
    private JComboBox<String> cmbPriority;

    private JTextField tfIncidentID;
    private JComboBox<String> cmbSortBy;

    private JTable incidentTable;
    private DefaultTableModel tableModel;

    private JLabel lblStatus;

    private JButton btnRegister;
    private JButton btnSearch;
    private JButton btnSort;
    private JButton btnDispatch;
    private JButton btnLogout;

    public mainFrame() {
        priorityQueue = new ManualPriorityQueue(1000);
        allIncidents = new Incident[1000];

        setTitle("Emergency Service Dispatch System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        createInterface();
    }

    private void createInterface() {
        JLabel title = new JLabel(
                "EMERGENCY SERVICE DISPATCH",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setBackground(new Color(190, 25, 35));
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(100, 70));
        add(title, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setPreferredSize(new Dimension(300, 400));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JPanel registerPanel = new JPanel(new GridLayout(9, 1, 5, 5));
        registerPanel.setBorder(BorderFactory.createTitledBorder("Register New Incident"));

        tfID = new JTextField();
        tfReporter = new JTextField();
        tfLocation = new JTextField();
        cmbPriority = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        btnRegister = new JButton("Register Incident");

        registerPanel.add(new JLabel("Incident ID:"));
        registerPanel.add(tfID);
        registerPanel.add(new JLabel("Reporter:"));
        registerPanel.add(tfReporter);
        registerPanel.add(new JLabel("Location:"));
        registerPanel.add(tfLocation);
        registerPanel.add(new JLabel("Priority:"));
        registerPanel.add(cmbPriority);
        registerPanel.add(btnRegister);

        leftPanel.add(registerPanel, BorderLayout.NORTH);

        JPanel toolsContainer = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Incident by ID"));

        tfIncidentID = new JTextField();
        btnSearch = new JButton("Search");

        searchPanel.add(new JLabel("Enter Incident ID:"));
        searchPanel.add(tfIncidentID);
        searchPanel.add(btnSearch);

        JPanel sortPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        sortPanel.setBorder(BorderFactory.createTitledBorder("Sort Incidents (Insertion Sort)"));

        cmbSortBy = new JComboBox<>(new String[]{"Priority (High to Low)", "Incident ID (A-Z)"});
        btnSort = new JButton("Sort Table");

        sortPanel.add(new JLabel("Sort Criteria:"));
        sortPanel.add(cmbSortBy);
        sortPanel.add(btnSort);

        toolsContainer.add(searchPanel, BorderLayout.NORTH);
        toolsContainer.add(sortPanel, BorderLayout.CENTER);

        leftPanel.add(toolsContainer, BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Registered Emergency Incidents"));

        String[] columns = {"Incident ID", "Location", "Priority", "Reporter", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        incidentTable = new JTable(tableModel);
        incidentTable.setRowHeight(28);
        incidentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(incidentTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));

        btnDispatch = new JButton("Dispatch Next Emergency");
        btnLogout = new JButton("Log Out");
        lblStatus = new JLabel("System Ready");

        btnDispatch.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogout.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogout.setBackground(new Color(190, 25, 35));
        btnLogout.setForeground(Color.WHITE);

        bottomPanel.add(btnDispatch);
        bottomPanel.add(lblStatus);
        bottomPanel.add(btnLogout);

        add(bottomPanel, BorderLayout.SOUTH);

        btnRegister.addActionListener(e -> registerIncident());
        btnSearch.addActionListener(e -> searchIncident());
        btnSort.addActionListener(e -> sortAndRefreshTable());
        btnDispatch.addActionListener(e -> dispatchIncident());
        btnLogout.addActionListener(e -> logout());
    }

    private void insertionSortByPriority() {
        for (int i = 1; i < incidentCount; i++) {
            Incident key = allIncidents[i];
            int j = i - 1;
            while (j >= 0 && allIncidents[j].getPriority() > key.getPriority()) {
                allIncidents[j + 1] = allIncidents[j];
                j--;
            }
            allIncidents[j + 1] = key;
        }
    }

    private void insertionSortByID() {
        for (int i = 1; i < incidentCount; i++) {
            Incident key = allIncidents[i];
            int j = i - 1;
            while (j >= 0 && allIncidents[j].getIncidentID().compareToIgnoreCase(key.getIncidentID()) > 0) {
                allIncidents[j + 1] = allIncidents[j];
                j--;
            }
            allIncidents[j + 1] = key;
        }
    }

    private void sortAndRefreshTable() {
        if (cmbSortBy.getSelectedIndex() == 0) {
            insertionSortByPriority();
            lblStatus.setText("Sorted by Priority (Insertion Sort)");
        } else {
            insertionSortByID();
            lblStatus.setText("Sorted by Incident ID (Insertion Sort)");
        }
        updateTable();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginLogout().setVisible(true);
            this.dispose();
        }
    }

    private void registerIncident() {
        String id = tfID.getText().trim();
        String reporter = tfReporter.getText().trim();
        String location = tfLocation.getText().trim();

        if (id.isEmpty() || reporter.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (findIncident(id) != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Incident ID already exists.",
                    "Duplicate ID",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (incidentCount >= allIncidents.length) {
            JOptionPane.showMessageDialog(this, "Incident storage is full.");
            return;
        }

        int priority = cmbPriority.getSelectedIndex() + 1;
        Incident incident = new Incident(id, reporter, location, priority);

        if (!priorityQueue.enqueue(incident)) {
            JOptionPane.showMessageDialog(this, "Priority queue is full.");
            return;
        }

        allIncidents[incidentCount] = incident;
        incidentCount++;

        sortAndRefreshTable();

        JOptionPane.showMessageDialog(this, "Incident successfully registered!");

        tfID.setText("");
        tfReporter.setText("");
        tfLocation.setText("");
        cmbPriority.setSelectedIndex(0);
        lblStatus.setText("Incident Registered");
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < incidentCount; i++) {
            Incident incident = allIncidents[i];
            tableModel.addRow(new Object[]{
                incident.getIncidentID(),
                incident.getLocation(),
                incident.getPriorityName(),
                incident.getReporter(),
                incident.getStatus()
            });
        }
    }

    private Incident findIncident(String id) {
        for (int i = 0; i < incidentCount; i++) {
            if (allIncidents[i].getIncidentID().equalsIgnoreCase(id)) {
                return allIncidents[i];
            }
        }
        return null;
    }

    private void searchIncident() {
        String id = tfIncidentID.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Incident ID.");
            return;
        }

        Incident incident = findIncident(id);
        if (incident != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "INCIDENT FOUND!\n\n"
                    + "Incident ID: " + incident.getIncidentID()
                    + "\nReporter: " + incident.getReporter()
                    + "\nLocation: " + incident.getLocation()
                    + "\nPriority: " + incident.getPriorityName()
                    + "\nStatus: " + incident.getStatus(),
                    "Search Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
            lblStatus.setText("Incident Found");
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Incident ID not found.",
                    "Search Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
            lblStatus.setText("Incident Not Found");
        }
    }

    private void dispatchIncident() {
        if (priorityQueue.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No pending emergencies to dispatch.",
                    "Dispatch",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Incident incident = priorityQueue.dequeue();
        incident.setStatus("Dispatched");
        updateTable();

        JOptionPane.showMessageDialog(
                this,
                "EMERGENCY SUCCESSFULLY DISPATCHED!\n\n"
                + "Incident ID: " + incident.getIncidentID()
                + "\nLocation: " + incident.getLocation()
                + "\nPriority: " + incident.getPriorityName()
                + "\nReporter: " + incident.getReporter(),
                "Dispatch Successful",
                JOptionPane.INFORMATION_MESSAGE
        );
        lblStatus.setText("Dispatched: " + incident.getIncidentID());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginLogout().setVisible(true);
        });
    }
}


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class mainFrame extends JFrame {

    // DATA STRUCTURES
    private ManualPriorityQueue priorityQueue;
    private Incident[] allIncidents;
    private int incidentCount = 0;

    // REGISTRATION COMPONENTS
    private JTextField tfID;
    private JTextField tfReporter;
    private JTextField tfLocation;
    private JComboBox<String> cmbPriority;

    // SEARCH COMPONENTS
    private JTextField tfIncidentID;

    // TABLE COMPONENTS
    private JTable incidentTable;
    private DefaultTableModel tableModel;

    // STATUS
    private JLabel lblStatus;

    // BUTTONS
    private JButton btnRegister;
    private JButton btnSearch;
    private JButton btnDispatch;

    // CONSTRUCTOR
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

    // CREATE MAIN INTERFACE
    private void createInterface() {

        // HEADER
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

        // LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new GridLayout(2, 1, 10, 10));
        leftPanel.setPreferredSize(new Dimension(300, 400));

        // REGISTRATION PANEL
        JPanel registerPanel = new JPanel();
        registerPanel.setLayout(new GridLayout(9, 1, 5, 5));
        registerPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Register New Incident"
                )
        );

        tfID = new JTextField();
        tfReporter = new JTextField();
        tfLocation = new JTextField();

        cmbPriority = new JComboBox<>(
                new String[]{"High", "Medium", "Low"}
        );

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

        leftPanel.add(registerPanel);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new GridLayout(3, 1, 5, 5));

        searchPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Search Incident by ID"
                )
        );

        tfIncidentID = new JTextField();
        btnSearch = new JButton("Search");

        searchPanel.add(new JLabel("Enter Incident ID:"));
        searchPanel.add(tfIncidentID);
        searchPanel.add(btnSearch);

        leftPanel.add(searchPanel);

        add(leftPanel, BorderLayout.WEST);

        // CENTER PANEL
        JPanel centerPanel = new JPanel(new BorderLayout());

        centerPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Registered Emergency Incidents"
                )
        );

        String[] columns = {
            "Incident ID",
            "Location",
            "Priority",
            "Reporter",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        incidentTable = new JTable(tableModel);
        incidentTable.setRowHeight(28);
        incidentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(incidentTable);

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // BOTTOM PANEL
        JPanel bottomPanel = new JPanel(new FlowLayout());

        btnDispatch = new JButton("Dispatch Next Emergency");

        lblStatus = new JLabel("System Ready");

        btnDispatch.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        bottomPanel.add(btnDispatch);
        bottomPanel.add(lblStatus);

        add(bottomPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        btnRegister.addActionListener(e -> registerIncident());

        btnSearch.addActionListener(e -> searchIncident());

        btnDispatch.addActionListener(e -> dispatchIncident());
    }

    // REGISTER INCIDENT
    private void registerIncident() {

        String id = tfID.getText().trim();
        String reporter = tfReporter.getText().trim();
        String location = tfLocation.getText().trim();

        // CHECK EMPTY FIELDS
        if (id.isEmpty() || reporter.isEmpty()
                || location.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // CHECK DUPLICATE ID
        if (findIncident(id) != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Incident ID already exists.",
                    "Duplicate ID",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // CHECK STORAGE CAPACITY
        if (incidentCount >= allIncidents.length) {

            JOptionPane.showMessageDialog(
                    this,
                    "Incident storage is full."
            );

            return;
        }

        // GET PRIORITY
        int priority = cmbPriority.getSelectedIndex() + 1;

        // CREATE INCIDENT OBJECT
        Incident incident = new Incident(
                id,
                reporter,
                location,
                priority
        );

        // ADD TO PRIORITY QUEUE
        if (!priorityQueue.enqueue(incident)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Priority queue is full."
            );

            return;
        }

        // STORE INCIDENT
        allIncidents[incidentCount] = incident;
        incidentCount++;

        // UPDATE TABLE
        updateTable();

        // SUCCESS MESSAGE
        JOptionPane.showMessageDialog(
                this,
                "Incident successfully registered!"
        );

        // CLEAR INPUT FIELDS
        tfID.setText("");
        tfReporter.setText("");
        tfLocation.setText("");
        cmbPriority.setSelectedIndex(0);

        lblStatus.setText("Incident Registered");
    }

    // UPDATE INCIDENT TABLE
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

    // LINEAR SEARCH
    private Incident findIncident(String id) {

        for (int i = 0; i < incidentCount; i++) {

            if (allIncidents[i].getIncidentID()
                    .equalsIgnoreCase(id)) {

                return allIncidents[i];
            }
        }

        return null;
    }

    // SEARCH INCIDENT
    private void searchIncident() {

        String id = tfIncidentID.getText().trim();

        if (id.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter an Incident ID."
            );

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

    // DISPATCH INCIDENT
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

        // REMOVE HIGHEST-PRIORITY INCIDENT
        Incident incident = priorityQueue.dequeue();

        // CHANGE STATUS
        incident.setStatus("Dispatched");

        // REFRESH TABLE
        updateTable();

        // DISPLAY DISPATCH DETAILS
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

        lblStatus.setText(
                "Dispatched: " + incident.getIncidentID()
        );
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new mainFrame().setVisible(true);

        });
    }
}


/*public class mainFrame extends javax.swing.JFrame {
    
      
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuBar2 = new javax.swing.JMenuBar();
        jMenu3 = new javax.swing.JMenu();
        jMenu4 = new javax.swing.JMenu();
        jMenuBar3 = new javax.swing.JMenuBar();
        jMenu5 = new javax.swing.JMenu();
        jMenu6 = new javax.swing.JMenu();
        jMenuBar4 = new javax.swing.JMenuBar();
        jMenu7 = new javax.swing.JMenu();
        jMenu8 = new javax.swing.JMenu();
        jMenuBar5 = new javax.swing.JMenuBar();
        jMenu9 = new javax.swing.JMenu();
        jMenu10 = new javax.swing.JMenu();
        javax.swing.JPanel jPanel1 = new javax.swing.JPanel();
        javax.swing.JLabel jLabel1 = new javax.swing.JLabel();
        javax.swing.JPanel jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        javax.swing.JTextField tfID = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        javax.swing.JTextField tfReporter = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        javax.swing.JTextField tfLocation = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        javax.swing.JButton btnRegister = new javax.swing.JButton();
        javax.swing.JComboBox<String> jComboBox1 = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        javax.swing.JTable pjTable = new javax.swing.JTable();
        javax.swing.JPanel jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        javax.swing.JTextField tfIncidentID = new javax.swing.JTextField();
        javax.swing.JButton btnSearch = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();

        jMenu3.setText("File");
        jMenuBar2.add(jMenu3);

        jMenu4.setText("Edit");
        jMenuBar2.add(jMenu4);

        jMenu5.setText("File");
        jMenuBar3.add(jMenu5);

        jMenu6.setText("Edit");
        jMenuBar3.add(jMenu6);

        jMenu7.setText("File");
        jMenuBar4.add(jMenu7);

        jMenu8.setText("Edit");
        jMenuBar4.add(jMenu8);

        jMenu9.setText("File");
        jMenuBar5.add(jMenu9);

        jMenu10.setText("Edit");
        jMenuBar5.add(jMenu10);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 0, 51));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Emergency Service Dispatch");

        jPanel2.setBackground(new java.awt.Color(0, 204, 204));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Register New Incident", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Black", 1, 12))); // NOI18N
        jPanel2.setOpaque(false);

        jLabel2.setText("Incident ID:");

        jLabel3.setText("Reporter:");

        jLabel4.setText("Location:");

        jLabel5.setText("priority:");

        btnRegister.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnRegister.setText("Register Incident");
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        jComboBox1.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1hight", "2Medium", "Low3" }));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tfID)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tfReporter)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tfLocation)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnRegister, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(57, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfReporter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfLocation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRegister)
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(0, 204, 204));
        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Registered Emergency Incident", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Black", 1, 12))); // NOI18N
        jPanel4.setOpaque(false);

        pjTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Incident ID", "Location", "Priority", "Reporter"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Float.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(pjTable);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 659, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 401, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Search Incident by ID:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Black", 1, 12))); // NOI18N
        jPanel6.setOpaque(false);

        jLabel6.setText("Enter Incident ID:");

        btnSearch.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        btnSearch.setText("Search");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tfIncidentID))
                .addContainerGap())
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(58, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfIncidentID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 81, Short.MAX_VALUE)
                .addComponent(btnSearch))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(70, 70, 70))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(8, 8, 8)
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(35, 35, 35)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(89, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40))))
        );

        jMenu1.setText("File");
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Edit");
        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRegisterActionPerformed

    
/*
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu10;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenu jMenu8;
    private javax.swing.JMenu jMenu9;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenuBar jMenuBar3;
    private javax.swing.JMenuBar jMenuBar4;
    private javax.swing.JMenuBar jMenuBar5;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables

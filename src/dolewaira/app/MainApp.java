package dolewaira.app;

import dolewaira.db.DatabaseConnection;
import dolewaira.model.Accident;
import dolewaira.model.Employee;
import dolewaira.model.Establishment;
import dolewaira.model.Injury;
import dolewaira.service.AccidentService;
import dolewaira.service.EmployeeService;
import dolewaira.service.EstablishmentService;
import dolewaira.service.InjuryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainApp extends JFrame {
    private final EstablishmentService establishmentService = new EstablishmentService();
    private final EmployeeService employeeService = new EmployeeService();
    private final AccidentService accidentService = new AccidentService();
    private final InjuryService injuryService = new InjuryService();

    private final DefaultTableModel establishmentTable = new DefaultTableModel(new Object[]{"ID", "Employer", "Address", "Male", "Female", "Total"}, 0);
    private final DefaultTableModel employeeTable = new DefaultTableModel(new Object[]{"ID", "Name", "Establishment", "Age", "Sex", "Status"}, 0);
    private final DefaultTableModel accidentTable = new DefaultTableModel(new Object[]{"ID", "Employee", "Date", "Time", "Involved"}, 0);
    private final DefaultTableModel injuryTable = new DefaultTableModel(new Object[]{"ID", "Employee", "Accident", "Extent", "Bodypart"}, 0);

    public MainApp() {
        setTitle("DOLE WAIR-A Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Establishments", createEstablishmentPanel());
        tabs.addTab("Employees", createEmployeePanel());
        tabs.addTab("Accidents", createAccidentPanel());
        tabs.addTab("Injuries", createInjuryPanel());

        add(tabs, BorderLayout.CENTER);
        refreshAllTables();
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem loginItem = new JMenuItem("Login");
        loginItem.addActionListener(e -> showLoginDialog());

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Logged out successfully.", "Logout", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            main(null);
        });

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(loginItem);
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    private void showLoginDialog() {
        LoginDialog loginDialog = new LoginDialog(this);
        loginDialog.setVisible(true);
        if (!loginDialog.isSucceeded()) {
            JOptionPane.showMessageDialog(this, "You must log in to use the application.", "Authentication Required", JOptionPane.WARNING_MESSAGE);
            dispose();
            System.exit(0);
        }
    }

    private JPanel createEstablishmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable(establishmentTable);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        JTextField idField = new JTextField();
        JTextField employerField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField maleField = new JTextField();
        JTextField femaleField = new JTextField();

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idField.setText((String) establishmentTable.getValueAt(row, 0));
                employerField.setText((String) establishmentTable.getValueAt(row, 1));
                addressField.setText((String) establishmentTable.getValueAt(row, 2));
                maleField.setText(String.valueOf(establishmentTable.getValueAt(row, 3)));
                femaleField.setText(String.valueOf(establishmentTable.getValueAt(row, 4)));
                idField.setEditable(false);
            }
        });

        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Employer:"));
        form.add(employerField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Male Employees:"));
        form.add(maleField);
        form.add(new JLabel("Female Employees:"));
        form.add(femaleField);

        JButton createButton = new JButton("Create");
        createButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String employer = employerField.getText().trim();
            String address = addressField.getText().trim();
            int male = parseInt(maleField.getText().trim(), 0);
            int female = parseInt(femaleField.getText().trim(), 0);
            if (id.isEmpty()) {
                showWarning("Establishment ID is required.", "Validation Error");
                return;
            }
            if (employer.isEmpty()) {
                showWarning("Employer name is required.", "Validation Error");
                return;
            }
            try {
                establishmentService.create(id, address, employer, male, female);
                showInfo("Establishment created successfully.", "Success");
                refreshEstablishmentTable();
            } catch (RuntimeException ex) {
                showError("Could not create establishment: " + ex.getMessage(), "Database Error");
            }
        });

        JButton updateButton = new JButton("Update Selected");
        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showWarning("Select an establishment row first to update.", "No Selection");
                return;
            }
            String id = (String) establishmentTable.getValueAt(row, 0);
            String employer = employerField.getText().trim();
            String address = addressField.getText().trim();
            int male = parseInt(maleField.getText().trim(), 0);
            int female = parseInt(femaleField.getText().trim(), 0);
            if (employer.isEmpty()) {
                showWarning("Employer name is required.", "Validation Error");
                return;
            }
            try {
                if (establishmentService.update(id, address, employer, male, female)) {
                    showInfo("Establishment updated successfully.", "Success");
                    refreshEstablishmentTable();
                } else {
                    showWarning("Update failed. Please confirm the selected record still exists.", "Update Error");
                }
            } catch (RuntimeException ex) {
                showError("Could not update establishment: " + ex.getMessage(), "Database Error");
            }
        });

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) establishmentTable.getValueAt(row, 0);
                try {
                    if (establishmentService.deleteById(id)) {
                        showInfo("Establishment deleted.", "Success");
                    } else {
                        showWarning("Could not delete the selected establishment.", "Delete Error");
                    }
                    refreshEstablishmentTable();
                } catch (RuntimeException ex) {
                    showError("Could not delete establishment: " + ex.getMessage(), "Database Error");
                }
            } else {
                showWarning("Select a row first to delete.", "No Selection");
            }
        });

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            idField.setText("");
            employerField.setText("");
            addressField.setText("");
            maleField.setText("");
            femaleField.setText("");
            idField.setEditable(true);
            table.clearSelection();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        // search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> searchEstablishments(searchField.getText().trim()));
        clearSearchButton.addActionListener(e -> { searchField.setText(""); refreshEstablishmentTable(); });
        return panel;
    }

    private JPanel createEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable(employeeTable);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(7, 2, 6, 6));
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField establishmentField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField sexField = new JTextField();
        JTextField statusField = new JTextField();

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idField.setText((String) employeeTable.getValueAt(row, 0));
                nameField.setText((String) employeeTable.getValueAt(row, 1));
                establishmentField.setText((String) employeeTable.getValueAt(row, 2));
                ageField.setText(String.valueOf(employeeTable.getValueAt(row, 3)));
                sexField.setText((String) employeeTable.getValueAt(row, 4));
                statusField.setText((String) employeeTable.getValueAt(row, 5));
                idField.setEditable(false);
            }
        });

        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Establishment:"));
        form.add(establishmentField);
        form.add(new JLabel("Age:"));
        form.add(ageField);
        form.add(new JLabel("Sex:"));
        form.add(sexField);
        form.add(new JLabel("Status:"));
        form.add(statusField);

        JButton createButton = new JButton("Create");
        createButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String establishment = establishmentField.getText().trim();
            int age = parseInt(ageField.getText().trim(), 0);
            String sex = sexField.getText().trim();
            String status = statusField.getText().trim();
            if (id.isEmpty()) {
                showWarning("Employee ID is required.", "Validation Error");
                return;
            }
            if (name.isEmpty()) {
                showWarning("Employee name is required.", "Validation Error");
                return;
            }
            try {
                employeeService.create(id, name, "", establishment, age, sex, "", 0.0, 0, "", status, "", 0);
                showInfo("Employee created successfully.", "Success");
                refreshEmployeeTable();
            } catch (RuntimeException ex) {
                showError("Could not create employee: " + ex.getMessage(), "Database Error");
            }
        });

        JButton updateButton = new JButton("Update Selected");
        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showWarning("Select an employee row first to update.", "No Selection");
                return;
            }
            String id = (String) employeeTable.getValueAt(row, 0);
            String name = nameField.getText().trim();
            String establishment = establishmentField.getText().trim();
            int age = parseInt(ageField.getText().trim(), 0);
            String sex = sexField.getText().trim();
            String status = statusField.getText().trim();
            if (name.isEmpty()) {
                showWarning("Employee name is required.", "Validation Error");
                return;
            }
            try {
                if (employeeService.update(id, name, establishment, age, sex, status)) {
                    showInfo("Employee updated successfully.", "Success");
                    refreshEmployeeTable();
                } else {
                    showWarning("Update failed. Please confirm the selected record still exists.", "Update Error");
                }
            } catch (RuntimeException ex) {
                showError("Could not update employee: " + ex.getMessage(), "Database Error");
            }
        });

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) employeeTable.getValueAt(row, 0);
                try {
                    if (employeeService.deleteById(id)) {
                        showInfo("Employee deleted.", "Success");
                    } else {
                        showWarning("Could not delete the selected employee.", "Delete Error");
                    }
                    refreshEmployeeTable();
                } catch (RuntimeException ex) {
                    showError("Could not delete employee: " + ex.getMessage(), "Database Error");
                }
            } else {
                showWarning("Select a row first to delete.", "No Selection");
            }
        });

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            idField.setText("");
            nameField.setText("");
            establishmentField.setText("");
            ageField.setText("");
            sexField.setText("");
            statusField.setText("");
            idField.setEditable(true);
            table.clearSelection();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        // search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.SOUTH);

        searchButton.addActionListener(ev -> searchEmployees(searchField.getText().trim()));
        clearSearchButton.addActionListener(ev -> { searchField.setText(""); refreshEmployeeTable(); });
        return panel;
    }

    private JPanel createAccidentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable(accidentTable);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(7, 2, 6, 6));
        JTextField idField = new JTextField();
        JTextField employeeField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField timeField = new JTextField();
        JTextField involvedField = new JTextField();
        JTextField descriptionField = new JTextField();

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                String accidentId = (String) accidentTable.getValueAt(row, 0);
                idField.setText(accidentId);
                employeeField.setText((String) accidentTable.getValueAt(row, 1));
                dateField.setText((String) accidentTable.getValueAt(row, 2));
                timeField.setText((String) accidentTable.getValueAt(row, 3));
                involvedField.setText((String) accidentTable.getValueAt(row, 4));
                Accident accident = accidentService.findById(accidentId);
                if (accident != null) {
                    descriptionField.setText(accident.getDescription() == null ? "" : accident.getDescription());
                }
                idField.setEditable(false);
            }
        });

        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Employee ID:"));
        form.add(employeeField);
        form.add(new JLabel("Date:"));
        form.add(dateField);
        form.add(new JLabel("Time:"));
        form.add(timeField);
        form.add(new JLabel("Involved:"));
        form.add(involvedField);
        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        JButton createButton = new JButton("Create");
        createButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String employeeId = employeeField.getText().trim();
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            String involved = involvedField.getText().trim();
            String description = descriptionField.getText().trim();
            if (id.isEmpty()) {
                showWarning("Accident ID is required.", "Validation Error");
                return;
            }
            if (employeeId.isEmpty()) {
                showWarning("Employee ID is required.", "Validation Error");
                return;
            }
            try {
                accidentService.create(id, employeeId, date, time, involved, description);
                showInfo("Accident record created successfully.", "Success");
                refreshAccidentTable();
            } catch (RuntimeException ex) {
                showError("Could not create accident: " + ex.getMessage(), "Database Error");
            }
        });

        JButton updateButton = new JButton("Update Selected");
        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showWarning("Select an accident row first to update.", "No Selection");
                return;
            }
            String id = (String) accidentTable.getValueAt(row, 0);
            String date = dateField.getText().trim();
            String time = timeField.getText().trim();
            String involved = involvedField.getText().trim();
            String description = descriptionField.getText().trim();
            try {
                if (accidentService.update(id, date, time, involved, description)) {
                    showInfo("Accident record updated successfully.", "Success");
                    refreshAccidentTable();
                } else {
                    showWarning("Update failed. Please confirm the selected record still exists.", "Update Error");
                }
            } catch (RuntimeException ex) {
                showError("Could not update accident: " + ex.getMessage(), "Database Error");
            }
        });

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) accidentTable.getValueAt(row, 0);
                try {
                    if (accidentService.deleteById(id)) {
                        showInfo("Accident record deleted.", "Success");
                    } else {
                        showWarning("Could not delete the selected accident.", "Delete Error");
                    }
                    refreshAccidentTable();
                } catch (RuntimeException ex) {
                    showError("Could not delete accident: " + ex.getMessage(), "Database Error");
                }
            } else {
                showWarning("Select a row first to delete.", "No Selection");
            }
        });

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            idField.setText("");
            employeeField.setText("");
            dateField.setText("");
            timeField.setText("");
            involvedField.setText("");
            descriptionField.setText("");
            idField.setEditable(true);
            table.clearSelection();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.SOUTH);

        searchButton.addActionListener(ev -> searchAccidents(searchField.getText().trim()));
        clearSearchButton.addActionListener(ev -> { searchField.setText(""); refreshAccidentTable(); });
        return panel;
    }

    private JPanel createInjuryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable(injuryTable);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(7, 2, 6, 6));
        JTextField idField = new JTextField();
        JTextField employeeField = new JTextField();
        JTextField accidentField = new JTextField();
        JTextField extentField = new JTextField();
        JTextField bodypartsField = new JTextField();

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                String injuryId = (String) injuryTable.getValueAt(row, 0);
                idField.setText(injuryId);
                employeeField.setText((String) injuryTable.getValueAt(row, 1));
                accidentField.setText((String) injuryTable.getValueAt(row, 2));
                extentField.setText((String) injuryTable.getValueAt(row, 3));
                bodypartsField.setText((String) injuryTable.getValueAt(row, 4));
                Injury injury = injuryService.findById(injuryId);
                if (injury != null) {
                    extentField.setText(injury.getDisabilityExtent() == null ? "" : injury.getDisabilityExtent());
                    bodypartsField.setText(injury.getBodypartsAffected() == null ? "" : injury.getBodypartsAffected());
                }
                idField.setEditable(false);
            }
        });

        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Employee ID:"));
        form.add(employeeField);
        form.add(new JLabel("Accident ID:"));
        form.add(accidentField);
        form.add(new JLabel("Disability Extent:"));
        form.add(extentField);
        form.add(new JLabel("Bodyparts Affected:"));
        form.add(bodypartsField);

        JButton createButton = new JButton("Create");
        createButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String employeeId = employeeField.getText().trim();
            String accidentId = accidentField.getText().trim();
            String extent = extentField.getText().trim();
            String bodyparts = bodypartsField.getText().trim();
            if (id.isEmpty()) {
                showWarning("Injury ID is required.", "Validation Error");
                return;
            }
            if (employeeId.isEmpty()) {
                showWarning("Employee ID is required.", "Validation Error");
                return;
            }
            if (accidentId.isEmpty()) {
                showWarning("Accident ID is required.", "Validation Error");
                return;
            }
            try {
                injuryService.create(id, employeeId, accidentId, extent, bodyparts, null, null, null, null, null, null, null);
                showInfo("Injury record created successfully.", "Success");
                refreshInjuryTable();
            } catch (RuntimeException ex) {
                showError("Could not create injury record: " + ex.getMessage(), "Database Error");
            }
        });

        JButton updateButton = new JButton("Update Selected");
        updateButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showWarning("Select an injury row first to update.", "No Selection");
                return;
            }
            String id = (String) injuryTable.getValueAt(row, 0);
            String extent = extentField.getText().trim();
            String bodyparts = bodypartsField.getText().trim();
            try {
                if (injuryService.update(id, extent, bodyparts)) {
                    showInfo("Injury record updated successfully.", "Success");
                    refreshInjuryTable();
                } else {
                    showWarning("Update failed. Please confirm the selected record still exists.", "Update Error");
                }
            } catch (RuntimeException ex) {
                showError("Could not update injury record: " + ex.getMessage(), "Database Error");
            }
        });

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) injuryTable.getValueAt(row, 0);
                try {
                    if (injuryService.deleteById(id)) {
                        showInfo("Injury record deleted.", "Success");
                    } else {
                        showWarning("Could not delete the selected injury record.", "Delete Error");
                    }
                    refreshInjuryTable();
                } catch (RuntimeException ex) {
                    showError("Could not delete injury record: " + ex.getMessage(), "Database Error");
                }
            } else {
                showWarning("Select a row first to delete.", "No Selection");
            }
        });

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            idField.setText("");
            employeeField.setText("");
            accidentField.setText("");
            extentField.setText("");
            bodypartsField.setText("");
            idField.setEditable(true);
            table.clearSelection();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Clear Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.SOUTH);

        searchButton.addActionListener(ev -> searchInjuries(searchField.getText().trim()));
        clearSearchButton.addActionListener(ev -> { searchField.setText(""); refreshInjuryTable(); });
        return panel;
    }

    private void refreshAllTables() {
        refreshEstablishmentTable();
        refreshEmployeeTable();
        refreshAccidentTable();
        refreshInjuryTable();
    }

    private void refreshEstablishmentTable() {
        clearTable(establishmentTable);
        for (Establishment establishment : establishmentService.getAll()) {
            establishmentTable.addRow(new Object[]{
                    establishment.getId(),
                    establishment.getEmployerName(),
                    establishment.getEstablishmentAddress(),
                    establishment.getMaleEmployees(),
                    establishment.getFemaleEmployees(),
                    establishment.getTotalEmployees()
            });
        }
    }

    private void searchEstablishments(String q) {
        clearTable(establishmentTable);
        if (q == null || q.isBlank()) {
            refreshEstablishmentTable();
            return;
        }
        String term = q.toLowerCase();
        for (Establishment e : establishmentService.getAll()) {
            if (e.getId().toLowerCase().contains(term) || e.getEmployerName().toLowerCase().contains(term) || e.getEstablishmentAddress().toLowerCase().contains(term)) {
                establishmentTable.addRow(new Object[]{
                        e.getId(), e.getEmployerName(), e.getEstablishmentAddress(), e.getMaleEmployees(), e.getFemaleEmployees(), e.getTotalEmployees()
                });
            }
        }
    }

    private void refreshEmployeeTable() {
        clearTable(employeeTable);
        for (Employee employee : employeeService.getAll()) {
            employeeTable.addRow(new Object[]{
                    employee.getId(),
                    employee.getName(),
                    employee.getEstablishment(),
                    employee.getAge(),
                    employee.getSex(),
                    employee.getEmployeeStatus()
            });
        }
    }

    private void searchEmployees(String q) {
        clearTable(employeeTable);
        if (q == null || q.isBlank()) {
            refreshEmployeeTable();
            return;
        }
        String term = q.toLowerCase();
        for (Employee e : employeeService.getAll()) {
            if (e.getId().toLowerCase().contains(term) || e.getName().toLowerCase().contains(term) || e.getEstablishment().toLowerCase().contains(term)) {
                employeeTable.addRow(new Object[]{e.getId(), e.getName(), e.getEstablishment(), e.getAge(), e.getSex(), e.getEmployeeStatus()});
            }
        }
    }

    private void refreshAccidentTable() {
        clearTable(accidentTable);
        for (Accident accident : accidentService.getAll()) {
            accidentTable.addRow(new Object[]{
                    accident.getId(),
                    accident.getEmployeeId(),
                    accident.getDate(),
                    accident.getTime(),
                    accident.getInvolved()
            });
        }
    }

    private void searchAccidents(String q) {
        clearTable(accidentTable);
        if (q == null || q.isBlank()) {
            refreshAccidentTable();
            return;
        }
        String term = q.toLowerCase();
        for (Accident a : accidentService.getAll()) {
            if (a.getId().toLowerCase().contains(term) || a.getEmployeeId().toLowerCase().contains(term) || (a.getDescription() != null && a.getDescription().toLowerCase().contains(term))) {
                accidentTable.addRow(new Object[]{a.getId(), a.getEmployeeId(), a.getDate(), a.getTime(), a.getInvolved()});
            }
        }
    }

    private void refreshInjuryTable() {
        clearTable(injuryTable);
        for (Injury injury : injuryService.getAll()) {
            injuryTable.addRow(new Object[]{
                    injury.getId(),
                    injury.getEmployeeId(),
                    injury.getAccidentId(),
                    injury.getDisabilityExtent(),
                    injury.getBodypartsAffected()
            });
        }
    }

    private void searchInjuries(String q) {
        clearTable(injuryTable);
        if (q == null || q.isBlank()) {
            refreshInjuryTable();
            return;
        }
        String term = q.toLowerCase();
        for (Injury i : injuryService.getAll()) {
            if (i.getId().toLowerCase().contains(term) || i.getEmployeeId().toLowerCase().contains(term) || (i.getDisabilityExtent() != null && i.getDisabilityExtent().toLowerCase().contains(term))) {
                injuryTable.addRow(new Object[]{i.getId(), i.getEmployeeId(), i.getAccidentId(), i.getDisabilityExtent(), i.getBodypartsAffected()});
            }
        }
    }

    private void clearTable(DefaultTableModel model) {
        while (model.getRowCount() > 0) {
            model.removeRow(0);
        }
    }

    private int parseInt(String text, int defaultValue) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            DatabaseConnection.initializeSchema();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database initialization failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            MainApp window = new MainApp();
            window.showLoginDialog();
            window.setVisible(true);
        });
    }
}

package ui;

import model.Donor;
import service.BloodLinkService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Donor Profile Management panel supporting Create, View, Update, and Delete.
 */
public class DonorPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> bloodGroupBox;
    private JTextField homeAddressField;
    private JTextField currentLocationField;
    private JTextField totalDonationsField;
    private JComboBox<String> availabilityBox;

    private DefaultTableModel tableModel;
    private JTable table;
    private Donor selectedDonorForEdit = null;

    public DonorPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, "Donor Profile Management");

        JPanel formCard = MainFrame.createWhiteCard();
        JPanel fieldsGrid = new JPanel(new GridLayout(4, 4, 10, 8));
        fieldsGrid.setOpaque(false);

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        bloodGroupBox = new JComboBox<>(BloodLinkService.BLOOD_GROUPS);
        homeAddressField = new JTextField();
        currentLocationField = new JTextField();
        totalDonationsField = new JTextField("0");
        availabilityBox = new JComboBox<>(new String[]{"Available", "Unavailable"});

        fieldsGrid.add(new JLabel("Full Name *:"));
        fieldsGrid.add(nameField);
        fieldsGrid.add(new JLabel("Email *:"));
        fieldsGrid.add(emailField);
        fieldsGrid.add(new JLabel("Phone Number *:"));
        fieldsGrid.add(phoneField);
        fieldsGrid.add(new JLabel("Blood Group *:"));
        fieldsGrid.add(bloodGroupBox);
        fieldsGrid.add(new JLabel("Home Address *:"));
        fieldsGrid.add(homeAddressField);
        fieldsGrid.add(new JLabel("Current Location *:"));
        fieldsGrid.add(currentLocationField);
        fieldsGrid.add(new JLabel("Total Donations *:"));
        fieldsGrid.add(totalDonationsField);
        fieldsGrid.add(new JLabel("Availability *:"));
        fieldsGrid.add(availabilityBox);
        formCard.add(fieldsGrid, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);

        JButton clearBtn = MainFrame.createSecondaryButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());
        JButton viewBtn = MainFrame.createSecondaryButton("View Selected");
        viewBtn.addActionListener(e -> onViewSelected());
        JButton editBtn = MainFrame.createSecondaryButton("Edit Selected");
        editBtn.addActionListener(e -> onLoadSelectedForEdit());
        JButton deleteBtn = MainFrame.createSecondaryButton("Delete Selected");
        deleteBtn.setForeground(MainFrame.RED_PRIMARY);
        deleteBtn.addActionListener(e -> onDeleteSelected());
        JButton saveBtn = MainFrame.createPrimaryButton("Save / Add Donor");
        saveBtn.addActionListener(e -> onSaveOrUpdate());

        btnBar.add(clearBtn);
        btnBar.add(viewBtn);
        btnBar.add(editBtn);
        btnBar.add(deleteBtn);
        btnBar.add(saveBtn);
        formCard.add(btnBar, BorderLayout.SOUTH);

        tableModel = MainFrame.createReadOnlyTableModel(
                "Donor ID", "Name", "Blood Group", "Phone", "Email",
                "Home Address", "Current Location", "Total Donations", "Availability");
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        MainFrame.styleTable(table);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(formCard, BorderLayout.NORTH);
        content.add(MainFrame.createTitledCard("Registered Donors (ArrayList)", new JScrollPane(table)), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private void onSaveOrUpdate() {
        try {
            int donations = service.parseIntAtLeast(totalDonationsField.getText(), 0,
                    "Total donations must be 0 or a positive number.");

            if (selectedDonorForEdit == null) {
                Donor created = service.addDonor(
                        nameField.getText(), emailField.getText(), phoneField.getText(),
                        (String) bloodGroupBox.getSelectedItem(), homeAddressField.getText(),
                        currentLocationField.getText(), donations,
                        (String) availabilityBox.getSelectedItem(), false);
                JOptionPane.showMessageDialog(this,
                        "Donor added successfully!\nDonor ID: " + created.getDonorId(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                service.updateDonor(
                        selectedDonorForEdit, nameField.getText(), emailField.getText(),
                        phoneField.getText(), (String) bloodGroupBox.getSelectedItem(),
                        homeAddressField.getText(), currentLocationField.getText(),
                        donations, (String) availabilityBox.getSelectedItem());
                JOptionPane.showMessageDialog(this,
                        "Donor " + selectedDonorForEdit.getDonorId() + " updated!",
                        "Updated", JOptionPane.INFORMATION_MESSAGE);
            }
            clearForm();
            mainFrame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Donor getSelectedRowDonor() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a donor from the table first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return service.getDonors().get(row);
    }

    private void onViewSelected() {
        Donor d = getSelectedRowDonor();
        if (d == null) {
            return;
        }
        JOptionPane.showMessageDialog(this,
                d.displayInfo() + "\nEmail: " + d.getEmail()
                        + "\nHome Address: " + d.getHomeAddress()
                        + "\nTotal Donations: " + d.getTotalDonations()
                        + "\nBadge: " + d.getAwardBadge()
                        + "\nOrigin: " + (d.isSampleData() ? "Sample Data" : "User Created"),
                "Donor Profile Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onLoadSelectedForEdit() {
        Donor d = getSelectedRowDonor();
        if (d == null) {
            return;
        }
        selectedDonorForEdit = d;
        nameField.setText(d.getName());
        emailField.setText(d.getEmail());
        phoneField.setText(d.getPhoneNumber());
        bloodGroupBox.setSelectedItem(d.getBloodGroup());
        homeAddressField.setText(d.getHomeAddress());
        currentLocationField.setText(d.getCurrentLocation());
        totalDonationsField.setText(String.valueOf(d.getTotalDonations()));
        availabilityBox.setSelectedItem(d.getAvailability());
    }

    private void onDeleteSelected() {
        Donor d = getSelectedRowDonor();
        if (d == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete donor " + d.getName() + " (" + d.getDonorId() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deleteDonor(d);
            if (selectedDonorForEdit == d) {
                clearForm();
            }
            mainFrame.refreshAll();
        }
    }

    private void clearForm() {
        selectedDonorForEdit = null;
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        bloodGroupBox.setSelectedIndex(0);
        homeAddressField.setText("");
        currentLocationField.setText("");
        totalDonationsField.setText("0");
        availabilityBox.setSelectedIndex(0);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        for (Donor d : service.getDonors()) {
            tableModel.addRow(new Object[]{
                    d.getDonorId() + (d.isSampleData() ? " [Sample]" : ""),
                    d.getName(), d.getBloodGroup(), d.getPhoneNumber(), d.getEmail(),
                    d.getHomeAddress(), d.getCurrentLocation(), d.getTotalDonations(), d.getAvailability()
            });
        }
    }
}

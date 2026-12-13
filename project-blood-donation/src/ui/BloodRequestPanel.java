package ui;

import model.BloodRequest;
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
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Create & Manage Blood Requests panel with an Emergency Blood Request button
 * and priority-sorted request table.
 */
public class BloodRequestPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private JTextField patientNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> bloodGroupBox;
    private JTextField unitsField;
    private JTextField hospitalField;
    private JTextField locationField;
    private JTextField dateField;
    private JComboBox<String> requestTypeBox;

    private DefaultTableModel tableModel;
    private JTable table;
    private ArrayList<BloodRequest> displayedRequests = new ArrayList<>();

    public BloodRequestPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, "Create & Manage Blood Requests");

        JPanel formCard = MainFrame.createWhiteCard();
        JPanel grid = new JPanel(new GridLayout(5, 4, 10, 8));
        grid.setOpaque(false);

        patientNameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        bloodGroupBox = new JComboBox<>(BloodLinkService.BLOOD_GROUPS);
        unitsField = new JTextField("1");
        hospitalField = new JTextField();
        locationField = new JTextField();
        dateField = new JTextField(LocalDate.now().format(BloodLinkService.DATE_FMT));
        requestTypeBox = new JComboBox<>(new String[]{"Normal", "Emergency"});

        grid.add(new JLabel("Patient / Requester Name *:"));
        grid.add(patientNameField);
        grid.add(new JLabel("Email *:"));
        grid.add(emailField);
        grid.add(new JLabel("Phone Number *:"));
        grid.add(phoneField);
        grid.add(new JLabel("Required Blood Group *:"));
        grid.add(bloodGroupBox);
        grid.add(new JLabel("Required Units *:"));
        grid.add(unitsField);
        grid.add(new JLabel("Hospital Name *:"));
        grid.add(hospitalField);
        grid.add(new JLabel("Donation Area / Location *:"));
        grid.add(locationField);
        grid.add(new JLabel("Required Date (yyyy-MM-dd) *:"));
        grid.add(dateField);
        grid.add(new JLabel("Request Type *:"));
        grid.add(requestTypeBox);
        grid.add(new JLabel(""));
        grid.add(new JLabel(""));
        formCard.add(grid, BorderLayout.CENTER);

        JPanel formBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        formBtns.setOpaque(false);

        JButton clearBtn = MainFrame.createSecondaryButton("Clear");
        clearBtn.addActionListener(e -> clearForm());
        JButton submitBtn = MainFrame.createPrimaryButton("Submit Blood Request");
        submitBtn.addActionListener(e -> submitRequest((String) requestTypeBox.getSelectedItem()));
        JButton emergencyBtn = MainFrame.createEmergencyButton("EMERGENCY BLOOD REQUEST");
        emergencyBtn.addActionListener(e -> {
            requestTypeBox.setSelectedItem("Emergency");
            submitRequest("Emergency");
        });

        formBtns.add(clearBtn);
        formBtns.add(submitBtn);
        formBtns.add(emergencyBtn);
        formCard.add(formBtns, BorderLayout.SOUTH);

        JPanel tableCard = MainFrame.createWhiteCard();
        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        JLabel tableTitle = new JLabel("All Blood Requests (Emergency Priority 1 above Normal Priority 2)");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        tableTop.add(tableTitle, BorderLayout.WEST);

        JPanel statusBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        statusBtns.setOpaque(false);
        JButton detailsBtn = MainFrame.createSecondaryButton("View Accepted Donors");
        detailsBtn.addActionListener(e -> showAcceptedDonors());
        JButton completeBtn = MainFrame.createSecondaryButton("Mark Completed");
        completeBtn.addActionListener(e -> mainFrame.changeRequestStatus(this, getSelectedRequest(), "Completed"));
        JButton cancelBtn = MainFrame.createSecondaryButton("Cancel Request");
        cancelBtn.addActionListener(e -> mainFrame.changeRequestStatus(this, getSelectedRequest(), "Cancelled"));
        statusBtns.add(detailsBtn);
        statusBtns.add(completeBtn);
        statusBtns.add(cancelBtn);
        tableTop.add(statusBtns, BorderLayout.EAST);
        tableCard.add(tableTop, BorderLayout.NORTH);

        tableModel = MainFrame.createReadOnlyTableModel(
                "Priority", "Request ID", "Patient / Requester", "Blood Group",
                "Units", "Hospital", "Location", "Required Date", "Status", "Accepted");
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        MainFrame.styleTable(table);
        MainFrame.applyPriorityRenderer(table);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void setPresetRequestType(String requestType) {
        requestTypeBox.setSelectedItem(requestType);
    }

    private void submitRequest(String type) {
        try {
            int units = service.parseIntAtLeast(unitsField.getText(), 1,
                    "Required blood units must be a positive integer.");
            LocalDate date = service.parseDate(dateField.getText());
            BloodRequest created = service.createBloodRequest(
                    patientNameField.getText(), emailField.getText(), phoneField.getText(),
                    (String) bloodGroupBox.getSelectedItem(), units,
                    hospitalField.getText(), locationField.getText(),
                    date, type, false, false);

            clearForm();
            mainFrame.refreshAll();

            String msg = "Blood request " + created.getRequestId() + " submitted (" + created.getPriorityLabel() + ").";
            if (created.isEmergency()) {
                msg += "\nNotified " + created.getMatchedDonors().size() + " compatible available donor(s).";
            }
            JOptionPane.showMessageDialog(this, msg, "Request Created", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private BloodRequest getSelectedRequest() {
        int row = table.getSelectedRow();
        return (row >= 0 && row < displayedRequests.size()) ? displayedRequests.get(row) : null;
    }

    private void showAcceptedDonors() {
        BloodRequest r = getSelectedRequest();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Please select a blood request first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(r.getRequester().displayInfo()).append("\n");
        sb.append("Status: ").append(r.getStatus()).append("\n\nApproved Donors:\n");
        if (r.getAcceptedDonors().isEmpty()) {
            sb.append("None yet.");
        } else {
            for (Donor d : r.getAcceptedDonors()) {
                sb.append("- ").append(d.displayInfo()).append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "Request Details - " + r.getRequestId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        patientNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        bloodGroupBox.setSelectedIndex(0);
        unitsField.setText("1");
        hospitalField.setText("");
        locationField.setText("");
        dateField.setText(LocalDate.now().format(BloodLinkService.DATE_FMT));
        requestTypeBox.setSelectedIndex(0);
    }

    public void refreshData() {
        displayedRequests = service.getSortedRequests();
        tableModel.setRowCount(0);
        for (BloodRequest r : displayedRequests) {
            tableModel.addRow(new Object[]{
                    r.getPriorityLabel(),
                    r.getRequestId() + (r.isSampleData() ? " [Sample]" : ""),
                    r.getRequester().getName(),
                    r.getRequiredBloodGroup(),
                    r.getRequiredUnits(),
                    r.getHospitalName(),
                    r.getDonationLocation(),
                    r.getRequiredDate().format(BloodLinkService.DATE_FMT),
                    r.getStatus(),
                    r.getAcceptedDonors().size()
            });
        }
    }
}

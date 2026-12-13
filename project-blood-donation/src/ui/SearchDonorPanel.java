package ui;

import model.Donor;
import service.BloodLinkService;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;

/**
 * Smart Blood Donor Search panel filtering by blood group, compatibility, location, and availability.
 */
public class SearchDonorPanel extends JPanel {
    private final BloodLinkService service;

    private JComboBox<String> bloodGroupBox;
    private JTextField locationField;
    private JCheckBox availableOnlyCheck;
    private JCheckBox includeCompatibleCheck;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;

    public SearchDonorPanel(BloodLinkService service) {
        this.service = service;
        initUI();
        runSearch();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, "Search Blood Donors");

        JPanel card = MainFrame.createWhiteCard();

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filters.setOpaque(false);

        bloodGroupBox = new JComboBox<>();
        bloodGroupBox.addItem("All");
        for (String bg : BloodLinkService.BLOOD_GROUPS) {
            bloodGroupBox.addItem(bg);
        }
        bloodGroupBox.addActionListener(e -> runSearch());

        locationField = new JTextField(15);
        locationField.addActionListener(e -> runSearch());

        availableOnlyCheck = new JCheckBox("Available Only", true);
        availableOnlyCheck.setOpaque(false);
        availableOnlyCheck.addActionListener(e -> runSearch());

        includeCompatibleCheck = new JCheckBox("Include Compatible Groups", true);
        includeCompatibleCheck.setOpaque(false);
        includeCompatibleCheck.addActionListener(e -> runSearch());

        JButton searchBtn = MainFrame.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> runSearch());

        JButton clearBtn = MainFrame.createSecondaryButton("Clear");
        clearBtn.addActionListener(e -> {
            bloodGroupBox.setSelectedIndex(0);
            locationField.setText("");
            availableOnlyCheck.setSelected(true);
            includeCompatibleCheck.setSelected(true);
            runSearch();
        });

        filters.add(new JLabel("Blood Group:"));
        filters.add(bloodGroupBox);
        filters.add(new JLabel("Location:"));
        filters.add(locationField);
        filters.add(availableOnlyCheck);
        filters.add(includeCompatibleCheck);
        filters.add(searchBtn);
        filters.add(clearBtn);
        card.add(filters, BorderLayout.NORTH);

        tableModel = MainFrame.createReadOnlyTableModel(
                "Donor Name", "Blood Group", "Phone Number", "Current Location", "Availability", "Donations");
        JTable table = new JTable(tableModel);
        MainFrame.styleTable(table);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(statusLabel, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void runSearch() {
        String bg = (String) bloodGroupBox.getSelectedItem();
        ArrayList<Donor> results = service.searchDonors(
                bg, locationField.getText(), availableOnlyCheck.isSelected(), includeCompatibleCheck.isSelected());

        tableModel.setRowCount(0);
        for (Donor d : results) {
            tableModel.addRow(new Object[]{
                    d.getName() + (d.isSampleData() ? " [Sample]" : ""),
                    d.getBloodGroup(), d.getPhoneNumber(), d.getCurrentLocation(),
                    d.getAvailability(), d.getTotalDonations()
            });
        }

        if (results.isEmpty()) {
            statusLabel.setForeground(MainFrame.RED_PRIMARY);
            statusLabel.setText("No matching donors found for the selected criteria.");
        } else {
            statusLabel.setForeground(new Color(46, 125, 50));
            statusLabel.setText("Found " + results.size() + " matching donor(s).");
        }
    }
}

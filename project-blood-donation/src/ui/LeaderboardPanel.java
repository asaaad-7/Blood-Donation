package ui;

import model.Donation;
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
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Leaderboard & Awards panel ranking donors strictly by completed donations.
 */
public class LeaderboardPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private JComboBox<Donor> donorBox;
    private JTextField unitsField;
    private JTextField hospitalField;
    private JTextField dateField;
    private DefaultTableModel leaderboardModel;
    private DefaultTableModel historyModel;

    public LeaderboardPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, "Leaderboard & Donor Awards");

        JPanel recordCard = MainFrame.createWhiteCard();
        JLabel recTitle = new JLabel("Record Completed Donation (Authorized Action — Approvals Alone Do Not Count)");
        recTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        recTitle.setForeground(MainFrame.RED_PRIMARY);
        recordCard.add(recTitle, BorderLayout.NORTH);

        JPanel formBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        formBar.setOpaque(false);

        donorBox = new JComboBox<>();
        unitsField = new JTextField("1", 4);
        hospitalField = new JTextField("City Blood Bank", 14);
        dateField = new JTextField(LocalDate.now().format(BloodLinkService.DATE_FMT), 10);

        JButton recordBtn = MainFrame.createPrimaryButton("Record Completed Donation");
        recordBtn.addActionListener(e -> onRecordDonation());

        formBar.add(new JLabel("Donor:"));
        formBar.add(donorBox);
        formBar.add(new JLabel("Units:"));
        formBar.add(unitsField);
        formBar.add(new JLabel("Hospital:"));
        formBar.add(hospitalField);
        formBar.add(new JLabel("Date:"));
        formBar.add(dateField);
        formBar.add(recordBtn);
        recordCard.add(formBar, BorderLayout.CENTER);

        JLabel awardsLegend = new JLabel("Awards: First Donation (1+)  |  Life Saver (5+)  |  Hero Donor (10+)  |  Champion Donor (20+)");
        awardsLegend.setFont(new Font("SansSerif", Font.BOLD, 12));
        awardsLegend.setForeground(Color.GRAY);
        recordCard.add(awardsLegend, BorderLayout.SOUTH);

        leaderboardModel = MainFrame.createReadOnlyTableModel(
                "Rank", "Donor Name", "Blood Group", "Completed Donations", "Award Badge");
        JTable lbTable = new JTable(leaderboardModel);
        MainFrame.styleTable(lbTable);

        historyModel = MainFrame.createReadOnlyTableModel(
                "Donation ID", "Donor Name", "Blood Group", "Units", "Hospital", "Date");
        JTable histTable = new JTable(historyModel);
        MainFrame.styleTable(histTable);

        JPanel tablesPanel = new JPanel(new BorderLayout(0, 12));
        tablesPanel.setOpaque(false);
        tablesPanel.add(MainFrame.createTitledCard("Donor Ranking", new JScrollPane(lbTable)), BorderLayout.CENTER);
        tablesPanel.add(MainFrame.createTitledCard("Completed Donation History", new JScrollPane(histTable)), BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(recordCard, BorderLayout.NORTH);
        content.add(tablesPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private void onRecordDonation() {
        try {
            Donor donor = (Donor) donorBox.getSelectedItem();
            int units = service.parseIntAtLeast(unitsField.getText(), 1, "Units must be a positive number.");
            LocalDate date = service.parseDate(dateField.getText());
            Donation rec = service.recordCompletedDonation(donor, units, hospitalField.getText(), date, false);
            mainFrame.refreshAll();
            JOptionPane.showMessageDialog(this,
                    "Completed donation recorded (" + rec.getDonationId() + ")!\n"
                            + donor.getName() + " now has " + donor.getTotalDonations()
                            + " donation(s) — Badge: " + donor.getAwardBadge(),
                    "Donation Recorded", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refreshData() {
        Donor prev = (Donor) donorBox.getSelectedItem();
        donorBox.removeAllItems();
        for (Donor d : service.getDonors()) {
            donorBox.addItem(d);
        }
        if (prev != null) {
            donorBox.setSelectedItem(prev);
        }

        leaderboardModel.setRowCount(0);
        ArrayList<Donor> ranked = service.getLeaderboardDonors();
        for (int i = 0; i < ranked.size(); i++) {
            Donor d = ranked.get(i);
            leaderboardModel.addRow(new Object[]{
                    "#" + (i + 1),
                    d.getName() + (d.isSampleData() ? " [Sample]" : ""),
                    d.getBloodGroup(),
                    d.getTotalDonations(),
                    d.getAwardBadge()
            });
        }

        historyModel.setRowCount(0);
        ArrayList<Donation> logs = service.getDonations();
        for (int i = logs.size() - 1; i >= 0; i--) {
            Donation rec = logs.get(i);
            historyModel.addRow(new Object[]{
                    rec.getDonationId() + (rec.isSampleData() ? " [Sample]" : ""),
                    rec.getDonor().getName(),
                    rec.getBloodGroup(),
                    rec.getUnits(),
                    rec.getHospitalName(),
                    rec.getDonationDate().format(BloodLinkService.DATE_FMT)
            });
        }
    }
}

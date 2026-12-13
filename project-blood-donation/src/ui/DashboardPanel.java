package ui;

import model.BloodRequest;
import model.Donor;
import service.BloodLinkService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

/**
 * Home Dashboard displaying live summary cards, quick-action buttons,
 * prioritized blood requests, and top donors.
 */
public class DashboardPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private JLabel totalDonorsLbl;
    private JLabel availableDonorsLbl;
    private JLabel totalRequestsLbl;
    private JLabel emergencyRequestsLbl;
    private JLabel normalRequestsLbl;
    private JLabel completedRequestsLbl;
    private JLabel totalDonationsLbl;
    private JLabel unreadNotifLbl;

    private DefaultTableModel topDonorsModel;
    private DefaultTableModel recentRequestsModel;

    public DashboardPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, null);

        JPanel topBar = new JPanel(new BorderLayout(10, 8));
        topBar.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(MainFrame.TEXT_DARK);
        JLabel note = new JLabel("In-memory runtime database (ArrayList only) • Data resets when application closes");
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        note.setForeground(Color.GRAY);
        titlePanel.add(title);
        titlePanel.add(note);
        topBar.add(titlePanel, BorderLayout.WEST);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickBtns.setOpaque(false);

        JButton addDonorBtn = MainFrame.createSecondaryButton("Add Donor");
        addDonorBtn.addActionListener(e -> mainFrame.showPage(MainFrame.PAGE_DONORS));

        JButton searchDonorBtn = MainFrame.createSecondaryButton("Search Donor");
        searchDonorBtn.addActionListener(e -> mainFrame.showPage(MainFrame.PAGE_SEARCH));

        JButton normalReqBtn = MainFrame.createPrimaryButton("Normal Blood Request");
        normalReqBtn.addActionListener(e -> mainFrame.openCreateRequest("Normal"));

        JButton emergencyReqBtn = MainFrame.createEmergencyButton("Emergency Blood Request");
        emergencyReqBtn.addActionListener(e -> mainFrame.openCreateRequest("Emergency"));

        quickBtns.add(addDonorBtn);
        quickBtns.add(searchDonorBtn);
        quickBtns.add(normalReqBtn);
        quickBtns.add(emergencyReqBtn);
        topBar.add(quickBtns, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel cardsGrid = new JPanel(new GridLayout(2, 4, 12, 12));
        cardsGrid.setOpaque(false);

        totalDonorsLbl = new JLabel("0");
        availableDonorsLbl = new JLabel("0");
        totalRequestsLbl = new JLabel("0");
        emergencyRequestsLbl = new JLabel("0");
        normalRequestsLbl = new JLabel("0");
        completedRequestsLbl = new JLabel("0");
        totalDonationsLbl = new JLabel("0");
        unreadNotifLbl = new JLabel("0");

        cardsGrid.add(createCard("Total Donors", totalDonorsLbl, MainFrame.TEXT_DARK, Color.WHITE));
        cardsGrid.add(createCard("Available Donors", availableDonorsLbl, new Color(46, 125, 50), Color.WHITE));
        cardsGrid.add(createCard("Total Blood Requests", totalRequestsLbl, MainFrame.TEXT_DARK, Color.WHITE));
        cardsGrid.add(createCard("Emergency Requests", emergencyRequestsLbl, MainFrame.RED_PRIMARY, MainFrame.RED_SOFT));
        cardsGrid.add(createCard("Normal Requests", normalRequestsLbl, new Color(21, 101, 192), Color.WHITE));
        cardsGrid.add(createCard("Completed Requests", completedRequestsLbl, new Color(46, 125, 50), Color.WHITE));
        cardsGrid.add(createCard("Total Donations", totalDonationsLbl, MainFrame.RED_PRIMARY, Color.WHITE));
        cardsGrid.add(createCard("Unread Notifications", unreadNotifLbl, new Color(230, 81, 0), Color.WHITE));
        center.add(cardsGrid, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesPanel.setOpaque(false);

        recentRequestsModel = MainFrame.createReadOnlyTableModel(
                "Priority", "ID", "Blood", "Hospital", "Required Date", "Status");
        JTable reqTable = new JTable(recentRequestsModel);
        MainFrame.styleTable(reqTable);
        MainFrame.applyPriorityRenderer(reqTable);

        topDonorsModel = MainFrame.createReadOnlyTableModel(
                "Rank", "Donor Name", "Blood Group", "Donations", "Award");
        JTable topTable = new JTable(topDonorsModel);
        MainFrame.styleTable(topTable);

        tablesPanel.add(MainFrame.createTitledCard("Prioritized Blood Requests (Emergency First)", new JScrollPane(reqTable)));
        tablesPanel.add(MainFrame.createTitledCard("Top Donors (Completed Donations)", new JScrollPane(topTable)));
        center.add(tablesPanel, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private JPanel createCard(String label, JLabel valueLabel, Color fg, Color bg) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        JLabel title = new JLabel(label);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(Color.GRAY);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(fg);
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        totalDonorsLbl.setText(String.valueOf(service.getTotalDonors()));
        availableDonorsLbl.setText(String.valueOf(service.getAvailableDonors()));
        totalRequestsLbl.setText(String.valueOf(service.getTotalRequests()));
        emergencyRequestsLbl.setText(String.valueOf(service.getEmergencyRequestCount()));
        normalRequestsLbl.setText(String.valueOf(service.getNormalRequestCount()));
        completedRequestsLbl.setText(String.valueOf(service.getCompletedRequestCount()));
        totalDonationsLbl.setText(String.valueOf(service.getTotalDonationsCount()));
        unreadNotifLbl.setText(String.valueOf(service.getUnreadNotificationCount()));

        recentRequestsModel.setRowCount(0);
        for (BloodRequest r : service.getSortedRequests()) {
            recentRequestsModel.addRow(new Object[]{
                    r.getPriorityLabel(),
                    r.getRequestId() + (r.isSampleData() ? " [Sample]" : ""),
                    r.getRequiredBloodGroup(),
                    r.getHospitalName(),
                    r.getRequiredDate().format(BloodLinkService.DATE_FMT),
                    r.getStatus()
            });
        }

        topDonorsModel.setRowCount(0);
        ArrayList<Donor> ranked = service.getLeaderboardDonors();
        int limit = Math.min(5, ranked.size());
        for (int i = 0; i < limit; i++) {
            Donor d = ranked.get(i);
            topDonorsModel.addRow(new Object[]{
                    "#" + (i + 1),
                    d.getName() + (d.isSampleData() ? " [Sample]" : ""),
                    d.getBloodGroup(),
                    d.getTotalDonations(),
                    d.getAwardBadge()
            });
        }
    }
}

package ui;

import model.BloodRequest;
import model.Donor;
import service.BloodLinkService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

/**
 * Focused Emergency Requests panel displaying Priority 1 requests sorted by earliest date
 * and creation time, along with matched compatible donors.
 */
public class EmergencyPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private DefaultTableModel emergencyModel;
    private JTable emergencyTable;
    private DefaultTableModel matchedDonorsModel;
    private ArrayList<BloodRequest> emergencyList = new ArrayList<>();

    public EmergencyPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, null);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel header = new JLabel("Emergency Blood Requests (Priority 1)");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setForeground(MainFrame.RED_PRIMARY);
        top.add(header, BorderLayout.WEST);

        JButton newEmergencyBtn = MainFrame.createEmergencyButton("+ New Emergency Blood Request");
        newEmergencyBtn.addActionListener(e -> mainFrame.openCreateRequest("Emergency"));
        top.add(newEmergencyBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 1, 0, 12));
        grid.setOpaque(false);

        JPanel reqCard = MainFrame.createWhiteCard();
        JPanel reqTop = new JPanel(new BorderLayout());
        reqTop.setOpaque(false);
        JLabel reqTitle = new JLabel("Active & Past Emergency Requests (Earliest Date First)");
        reqTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        reqTop.add(reqTitle, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton completeBtn = MainFrame.createSecondaryButton("Mark Completed");
        completeBtn.addActionListener(e -> mainFrame.changeRequestStatus(this, getSelectedEmergency(), "Completed"));
        JButton cancelBtn = MainFrame.createSecondaryButton("Cancel Request");
        cancelBtn.addActionListener(e -> mainFrame.changeRequestStatus(this, getSelectedEmergency(), "Cancelled"));
        actions.add(completeBtn);
        actions.add(cancelBtn);
        reqTop.add(actions, BorderLayout.EAST);
        reqCard.add(reqTop, BorderLayout.NORTH);

        emergencyModel = MainFrame.createReadOnlyTableModel(
                "Request ID", "Patient / Requester", "Phone", "Blood Group",
                "Units", "Hospital", "Location", "Required Date", "Status");
        emergencyTable = new JTable(emergencyModel);
        emergencyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        MainFrame.styleTable(emergencyTable);
        emergencyTable.setForeground(MainFrame.RED_PRIMARY);
        emergencyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshMatchedDonors();
            }
        });
        reqCard.add(new JScrollPane(emergencyTable), BorderLayout.CENTER);

        matchedDonorsModel = MainFrame.createReadOnlyTableModel(
                "Donor ID", "Donor Name", "Blood Group", "Phone Number", "Current Location", "Accepted?");
        JTable donorTable = new JTable(matchedDonorsModel);
        MainFrame.styleTable(donorTable);

        grid.add(reqCard);
        grid.add(MainFrame.createTitledCard("Matched Compatible Available Donors for Selected Request",
                new JScrollPane(donorTable)));
        add(grid, BorderLayout.CENTER);
    }

    private BloodRequest getSelectedEmergency() {
        int row = emergencyTable.getSelectedRow();
        return (row >= 0 && row < emergencyList.size()) ? emergencyList.get(row) : null;
    }

    private void refreshMatchedDonors() {
        matchedDonorsModel.setRowCount(0);
        BloodRequest req = getSelectedEmergency();
        if (req == null) {
            return;
        }
        for (Donor d : req.getMatchedDonors()) {
            boolean accepted = req.getAcceptedDonors().contains(d);
            matchedDonorsModel.addRow(new Object[]{
                    d.getDonorId(), d.getName(), d.getBloodGroup(), d.getPhoneNumber(), d.getCurrentLocation(),
                    accepted ? "Approved" : (req.hasDonorResponded(d.getDonorId()) ? "Rejected" : "Pending")
            });
        }
    }

    public void refreshData() {
        emergencyList = service.getEmergencyRequestsSorted();
        emergencyModel.setRowCount(0);
        for (BloodRequest r : emergencyList) {
            emergencyModel.addRow(new Object[]{
                    r.getRequestId() + (r.isSampleData() ? " [Sample]" : ""),
                    r.getRequester().getName(), r.getRequester().getPhoneNumber(),
                    r.getRequiredBloodGroup(), r.getRequiredUnits(), r.getHospitalName(),
                    r.getDonationLocation(), r.getRequiredDate().format(BloodLinkService.DATE_FMT), r.getStatus()
            });
        }
        if (!emergencyList.isEmpty() && emergencyTable.getSelectedRow() < 0) {
            emergencyTable.setRowSelectionInterval(0, 0);
        }
        refreshMatchedDonors();
    }
}

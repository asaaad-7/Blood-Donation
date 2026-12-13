package ui;

import model.BloodRequest;
import model.Donor;
import model.Notification;
import service.BloodLinkService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;

/**
 * Notification Management & Donor Approval panel.
 */
public class NotificationPanel extends JPanel {
    private final BloodLinkService service;
    private final MainFrame mainFrame;

    private JComboBox<Object> viewAsBox;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextArea messageArea;

    private JButton approveBtn;
    private JButton rejectBtn;
    private JButton markReadBtn;
    private JButton markUnreadBtn;

    private final ArrayList<Notification> displayedNotifications = new ArrayList<>();
    private boolean updatingCombo = false;

    public NotificationPanel(BloodLinkService service, MainFrame mainFrame) {
        this.service = service;
        this.mainFrame = mainFrame;
        initUI();
        refreshData();
    }

    private void initUI() {
        MainFrame.initPagePanel(this, null);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel header = new JLabel("Notifications & Donor Approval");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setForeground(MainFrame.TEXT_DARK);
        top.add(header, BorderLayout.WEST);

        JButton markAllReadBtn = MainFrame.createSecondaryButton("Mark All as Read");
        markAllReadBtn.addActionListener(e -> {
            for (Notification n : service.getNotificationsNewestFirst()) {
                n.setRead(true);
            }
            mainFrame.refreshAll();
        });
        top.add(markAllReadBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel mainCard = MainFrame.createWhiteCard();

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setOpaque(false);
        viewAsBox = new JComboBox<>();
        viewAsBox.addActionListener(e -> {
            if (!updatingCombo) {
                filterTable();
            }
        });
        filterBar.add(new JLabel("View Notifications For:"));
        filterBar.add(viewAsBox);
        mainCard.add(filterBar, BorderLayout.NORTH);

        tableModel = MainFrame.createReadOnlyTableModel(
                "Status", "Type", "Recipient", "Request ID", "Date & Time", "Message");
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        MainFrame.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected && row < displayedNotifications.size()) {
                    Notification n = displayedNotifications.get(row);
                    c.setBackground(n.isRead() ? Color.WHITE : MainFrame.RED_SOFT);
                    c.setFont(new Font("SansSerif", n.isRead() ? Font.PLAIN : Font.BOLD, 13));
                }
                return c;
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDetails();
            }
        });
        mainCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);

        messageArea = new JTextArea(4, 40);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        messageArea.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_GRAY));
        bottomPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setOpaque(false);

        markReadBtn = MainFrame.createSecondaryButton("Mark Read");
        markReadBtn.addActionListener(e -> setSelectedReadState(true));
        markUnreadBtn = MainFrame.createSecondaryButton("Mark Unread");
        markUnreadBtn.addActionListener(e -> setSelectedReadState(false));
        rejectBtn = MainFrame.createSecondaryButton("Reject Request");
        rejectBtn.setForeground(MainFrame.RED_PRIMARY);
        rejectBtn.addActionListener(e -> respondToSelected(false));
        approveBtn = MainFrame.createPrimaryButton("Approve Request");
        approveBtn.addActionListener(e -> respondToSelected(true));

        actionBar.add(markReadBtn);
        actionBar.add(markUnreadBtn);
        actionBar.add(rejectBtn);
        actionBar.add(approveBtn);
        bottomPanel.add(actionBar, BorderLayout.SOUTH);

        mainCard.add(bottomPanel, BorderLayout.SOUTH);
        add(mainCard, BorderLayout.CENTER);
    }

    private Notification getSelectedNotification() {
        int row = table.getSelectedRow();
        return (row >= 0 && row < displayedNotifications.size()) ? displayedNotifications.get(row) : null;
    }

    private void setSelectedReadState(boolean read) {
        Notification n = getSelectedNotification();
        if (n != null) {
            n.setRead(read);
            mainFrame.refreshAll();
        }
    }

    private void respondToSelected(boolean approved) {
        Notification n = getSelectedNotification();
        if (n == null || !"Emergency Donor Match".equals(n.getType())) {
            JOptionPane.showMessageDialog(this,
                    "Please select an 'Emergency Donor Match' notification to approve or reject.",
                    "Invalid Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        BloodRequest req = service.findRequestById(n.getRelatedRequestId());
        Donor donor = service.findDonorById(n.getRecipientId());
        if (req == null || donor == null) {
            JOptionPane.showMessageDialog(this, "Related request or donor was not found.",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            service.respondToRequest(req, donor, approved);
            n.setRead(true);
            mainFrame.refreshAll();
            String msg = approved
                    ? "Approved! Notification sent to requester " + req.getRequester().getName() + " with donor details."
                    : "Request " + req.getRequestId() + " rejected by " + donor.getName() + ".";
            JOptionPane.showMessageDialog(this, msg, "Response Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void populateCombo() {
        Object prev = viewAsBox.getSelectedItem();
        String prevId = prev instanceof Donor d ? d.getDonorId() : String.valueOf(prev);

        updatingCombo = true;
        viewAsBox.removeAllItems();
        viewAsBox.addItem("All Notifications");
        viewAsBox.addItem("Requester Approval Notifications");
        viewAsBox.addItem("Emergency System Alerts");
        for (Donor d : service.getDonors()) {
            viewAsBox.addItem(d);
        }
        for (int i = 0; i < viewAsBox.getItemCount(); i++) {
            Object item = viewAsBox.getItemAt(i);
            String id = item instanceof Donor d ? d.getDonorId() : String.valueOf(item);
            if (id.equals(prevId)) {
                viewAsBox.setSelectedIndex(i);
                break;
            }
        }
        updatingCombo = false;
    }

    private void filterTable() {
        Object selected = viewAsBox.getSelectedItem();
        displayedNotifications.clear();

        for (Notification n : service.getNotificationsNewestFirst()) {
            if (selected instanceof Donor donor) {
                if (!n.getRecipientId().equals(donor.getDonorId())) {
                    continue;
                }
            } else if ("Requester Approval Notifications".equals(selected)) {
                if (!"Requester Approval".equals(n.getType()) && !"Donor Declined".equals(n.getType())) {
                    continue;
                }
            } else if ("Emergency System Alerts".equals(selected)) {
                if (!"Emergency Alert".equals(n.getType())) {
                    continue;
                }
            }
            displayedNotifications.add(n);
        }

        tableModel.setRowCount(0);
        for (Notification n : displayedNotifications) {
            tableModel.addRow(new Object[]{
                    n.isRead() ? "Read" : "Unread",
                    n.getType(), n.getRecipientName(), n.getRelatedRequestId(),
                    n.getDateTime().format(BloodLinkService.DATE_TIME_FMT), n.getMessage()
            });
        }

        if (!displayedNotifications.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
        showSelectedDetails();
    }

    private void showSelectedDetails() {
        Notification n = getSelectedNotification();
        if (n == null) {
            messageArea.setText("Select a notification to read full details.");
            markReadBtn.setEnabled(false);
            markUnreadBtn.setEnabled(false);
            approveBtn.setEnabled(false);
            rejectBtn.setEnabled(false);
            return;
        }
        markReadBtn.setEnabled(!n.isRead());
        markUnreadBtn.setEnabled(n.isRead());

        boolean isDonorMatch = "Emergency Donor Match".equals(n.getType());
        approveBtn.setEnabled(isDonorMatch);
        rejectBtn.setEnabled(isDonorMatch);

        messageArea.setText("Type: " + n.getType() + " | Recipient: " + n.getRecipientName()
                + " | Date/Time: " + n.getDateTime().format(BloodLinkService.DATE_TIME_FMT)
                + "\n\n" + n.getMessage());
    }

    public void refreshData() {
        populateCombo();
        filterTable();
    }
}

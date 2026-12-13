package ui;

import model.BloodRequest;
import service.BloodLinkService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main application window with Red & White theme, left navigation menu,
 * shared UI helper methods, and CardLayout page switching.
 */
public class MainFrame extends JFrame {
    public static final Color RED_PRIMARY = new Color(183, 28, 28);
    public static final Color RED_EMERGENCY = new Color(211, 47, 47);
    public static final Color RED_SOFT = new Color(255, 235, 238);
    public static final Color BG_LIGHT = new Color(247, 248, 250);
    public static final Color BORDER_GRAY = new Color(220, 224, 230);
    public static final Color TEXT_DARK = new Color(33, 37, 41);

    public static final String PAGE_DASHBOARD = "DASHBOARD";
    public static final String PAGE_DONORS = "DONORS";
    public static final String PAGE_SEARCH = "SEARCH";
    public static final String PAGE_REQUESTS = "REQUESTS";
    public static final String PAGE_EMERGENCY = "EMERGENCY";
    public static final String PAGE_NOTIFICATIONS = "NOTIFICATIONS";
    public static final String PAGE_LEADERBOARD = "LEADERBOARD";
    public static final String PAGE_ABOUT = "ABOUT";

    private final BloodLinkService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private DonorPanel donorPanel;
    private SearchDonorPanel searchDonorPanel;
    private BloodRequestPanel bloodRequestPanel;
    private EmergencyPanel emergencyPanel;
    private NotificationPanel notificationPanel;
    private LeaderboardPanel leaderboardPanel;
    private JButton notifNavBtn;

    public MainFrame(BloodLinkService service) {
        this.service = service;
        setTitle("BloodLink – Blood Donation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        initUI();
        showPage(PAGE_DASHBOARD);
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Top Red Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(RED_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("BloodLink");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Blood Donation Management System");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(RED_SOFT);
        brand.add(title);
        brand.add(subtitle);
        header.add(brand, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);
        JButton emergencyBtn = createEmergencyButton("Emergency Blood Request");
        emergencyBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        emergencyBtn.addActionListener(e -> openCreateRequest("Emergency"));
        headerRight.add(emergencyBtn);
        header.add(headerRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Left Navigation Menu
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_GRAY));

        JPanel menuList = new JPanel();
        menuList.setOpaque(false);
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        addMenuButton(menuList, PAGE_DASHBOARD, "Dashboard");
        addMenuButton(menuList, PAGE_DONORS, "Donor Management");
        addMenuButton(menuList, PAGE_SEARCH, "Search Blood Donors");
        addMenuButton(menuList, PAGE_REQUESTS, "Create Blood Request");
        addMenuButton(menuList, PAGE_EMERGENCY, "Emergency Requests");
        notifNavBtn = addMenuButton(menuList, PAGE_NOTIFICATIONS, "Notifications");
        addMenuButton(menuList, PAGE_LEADERBOARD, "Leaderboard & Awards");
        addMenuButton(menuList, PAGE_ABOUT, "About");

        sidebar.add(menuList, BorderLayout.NORTH);

        JLabel runtimeNote = new JLabel("<html><center>Runtime ArrayList DB<br>Resets on close</center></html>",
                SwingConstants.CENTER);
        runtimeNote.setFont(new Font("SansSerif", Font.PLAIN, 11));
        runtimeNote.setForeground(Color.GRAY);
        runtimeNote.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
        sidebar.add(runtimeNote, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);

        // Pages
        dashboardPanel = new DashboardPanel(service, this);
        donorPanel = new DonorPanel(service, this);
        searchDonorPanel = new SearchDonorPanel(service);
        bloodRequestPanel = new BloodRequestPanel(service, this);
        emergencyPanel = new EmergencyPanel(service, this);
        notificationPanel = new NotificationPanel(service, this);
        leaderboardPanel = new LeaderboardPanel(service, this);

        contentPanel.add(dashboardPanel, PAGE_DASHBOARD);
        contentPanel.add(donorPanel, PAGE_DONORS);
        contentPanel.add(searchDonorPanel, PAGE_SEARCH);
        contentPanel.add(bloodRequestPanel, PAGE_REQUESTS);
        contentPanel.add(emergencyPanel, PAGE_EMERGENCY);
        contentPanel.add(notificationPanel, PAGE_NOTIFICATIONS);
        contentPanel.add(leaderboardPanel, PAGE_LEADERBOARD);
        contentPanel.add(new AboutPanel(), PAGE_ABOUT);

        add(contentPanel, BorderLayout.CENTER);
        updateNotificationBadge();
    }

    private JButton addMenuButton(JPanel container, String key, String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(200, 38));
        btn.addActionListener(e -> showPage(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
        return btn;
    }

    public void showPage(String pageKey) {
        cardLayout.show(contentPanel, pageKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(pageKey);
            JButton btn = entry.getValue();
            btn.setOpaque(true);
            if (active) {
                btn.setBackground(RED_SOFT);
                btn.setForeground(RED_PRIMARY);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, RED_PRIMARY),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(TEXT_DARK);
                btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));
            }
        }
    }

    public void openCreateRequest(String requestType) {
        bloodRequestPanel.setPresetRequestType(requestType);
        showPage(PAGE_REQUESTS);
    }

    public void refreshAll() {
        dashboardPanel.refreshData();
        donorPanel.refreshData();
        searchDonorPanel.runSearch();
        bloodRequestPanel.refreshData();
        emergencyPanel.refreshData();
        notificationPanel.refreshData();
        leaderboardPanel.refreshData();
        updateNotificationBadge();
    }

    public void changeRequestStatus(Component parent, BloodRequest request, String newStatus) {
        if (request == null) {
            JOptionPane.showMessageDialog(parent, "Please select a blood request first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        request.setStatus(newStatus);
        refreshAll();
    }

    private void updateNotificationBadge() {
        int unread = service.getUnreadNotificationCount();
        notifNavBtn.setText(unread > 0 ? "Notifications (" + unread + ")" : "Notifications");
    }

    // ---------- Shared UI Helpers (Eliminates Boilerplate Across Panels) ----------

    public static void initPagePanel(JPanel panel, String titleText) {
        panel.setLayout(new BorderLayout(12, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        if (titleText != null) {
            JLabel header = new JLabel(titleText);
            header.setFont(new Font("SansSerif", Font.BOLD, 22));
            header.setForeground(TEXT_DARK);
            panel.add(header, BorderLayout.NORTH);
        }
    }

    public static JPanel createWhiteCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return card;
    }

    public static JPanel createTitledCard(String titleText, JComponent body) {
        JPanel card = createWhiteCard();
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    public static DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setGridColor(BORDER_GRAY);
        table.setSelectionBackground(RED_SOFT);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        if (table.getTableHeader() != null) {
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            table.getTableHeader().setBackground(new Color(242, 244, 247));
            table.getTableHeader().setReorderingAllowed(false);
        }
    }

    public static void applyPriorityRenderer(JTable table) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                String prio = String.valueOf(tbl.getValueAt(row, 0));
                if (!isSelected) {
                    if (prio.startsWith("Priority 1")) {
                        c.setBackground(RED_SOFT);
                        c.setForeground(RED_PRIMARY);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(TEXT_DARK);
                    }
                }
                return c;
            }
        });
    }

    private static JButton createButton(String text, Color bg, Color fg, boolean bordered) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, bordered ? 12 : 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(bordered
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_GRAY),
                        BorderFactory.createEmptyBorder(7, 12, 7, 12))
                : BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, RED_PRIMARY, Color.WHITE, false);
    }

    public static JButton createEmergencyButton(String text) {
        return createButton(text, RED_EMERGENCY, Color.WHITE, false);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, Color.WHITE, TEXT_DARK, true);
    }
}

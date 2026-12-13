package ui;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * About page explaining BloodLink, OOP concepts, and ArrayList runtime storage.
 */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        MainFrame.initPagePanel(this, "About BloodLink");

        JPanel card = MainFrame.createWhiteCard();
        JTextArea info = new JTextArea(
                "BloodLink – Blood Donation Management System\n"
                        + "University Java OOP Lab Final Project (Pure Java Swing + ArrayList)\n\n"
                        + "KEY FEATURES:\n"
                        + "• No login or registration required — opens directly to the Dashboard.\n"
                        + "• In-Memory Storage: All donors, requests, notifications, and donation records are\n"
                        + "  stored in ArrayList collections and reset automatically when the app closes.\n"
                        + "• Emergency Priority System: Emergency requests (Priority 1) always appear above\n"
                        + "  Normal requests (Priority 2), sorted by earliest required date and older creation time.\n"
                        + "• Smart Donor Search & Matching: Matches available donors with compatible blood groups.\n"
                        + "• Two-Way Notifications: Matching donors receive alerts and can Approve/Reject;\n"
                        + "  approving notifies the requester without auto-completing the request.\n"
                        + "• Leaderboard & Awards: Ranks donors strictly by verified completed donations.\n\n"
                        + "OOP CONCEPTS USED:\n"
                        + "• Abstraction: Person is an abstract class with abstract displayInfo().\n"
                        + "• Inheritance: Donor and Requester extend Person.\n"
                        + "• Polymorphism: displayInfo() is overridden in Donor and Requester.\n"
                        + "• Encapsulation: All model fields are private with getters and setters.\n"
                        + "• Composition: BloodRequest owns a Requester object.\n"
                        + "• Aggregation: BloodRequest references existing Donor objects."
        );
        info.setEditable(false);
        info.setFont(new Font("SansSerif", Font.PLAIN, 14));
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setBackground(Color.WHITE);

        card.add(new JScrollPane(info), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }
}

# BloodLink – Blood Donation Management System

A simple, beginner-friendly **Java Swing** desktop application built for a university **Java OOP Lab Final Project**, organized for **Eclipse** using `ArrayList` collections as an in-memory runtime database.

## Eclipse Package Structure

```text
BloodLink/
├── .project
├── .classpath
├── src/
│   ├── main/
│   │   └── Main.java
│   ├── model/
│   │   ├── Person.java
│   │   ├── Donor.java
│   │   ├── Requester.java
│   │   ├── BloodRequest.java
│   │   ├── Notification.java
│   │   └── Donation.java
│   ├── service/
│   │   └── BloodLinkService.java
│   └── ui/
│       ├── MainFrame.java
│       ├── DashboardPanel.java
│       ├── DonorPanel.java
│       ├── SearchDonorPanel.java
│       ├── BloodRequestPanel.java
│       ├── EmergencyPanel.java
│       ├── NotificationPanel.java
│       ├── LeaderboardPanel.java
│       └── AboutPanel.java
└── bin/
```

## Open & Run in Eclipse

1. Open **Eclipse IDE**.
2. Go to **File → Open Projects from File System...** (or **Import → General → Existing Projects into Workspace**).
3. Select the `asad_labfinal` folder and click **Finish**.
4. Right-click `src/main/Main.java` → **Run As → Java Application**.

## Compile & Run from Terminal

```bash
mkdir -p bin
javac --release 17 -d bin src/model/*.java src/service/*.java src/ui/*.java src/main/Main.java
java -cp bin main.Main
```

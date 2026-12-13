package model;

import java.time.LocalDate;

/**
 * Completed blood donation record used for donation history and leaderboard updates.
 */
public class Donation {
    private final String donationId;
    private final Donor donor;
    private final String bloodGroup;
    private final int units;
    private final String hospitalName;
    private final LocalDate donationDate;
    private final boolean sampleData;

    public Donation(String donationId, Donor donor, String bloodGroup, int units,
                    String hospitalName, LocalDate donationDate, boolean sampleData) {
        this.donationId = donationId;
        this.donor = donor;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.hospitalName = hospitalName;
        this.donationDate = donationDate;
        this.sampleData = sampleData;
    }

    public String getDonationId() {
        return donationId;
    }

    public Donor getDonor() {
        return donor;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getUnits() {
        return units;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public boolean isSampleData() {
        return sampleData;
    }
}

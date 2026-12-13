package model;

/**
 * Donor extends Person and overrides displayInfo().
 */
public class Donor extends Person {
    private final String donorId;
    private String bloodGroup;
    private String homeAddress;
    private String currentLocation;
    private int totalDonations;
    private String availability;
    private final boolean sampleData;

    public Donor(String donorId, String name, String email, String phoneNumber,
                 String bloodGroup, String homeAddress, String currentLocation,
                 int totalDonations, String availability, boolean sampleData) {
        super(name, email, phoneNumber);
        this.donorId = donorId;
        this.bloodGroup = bloodGroup;
        this.homeAddress = homeAddress;
        this.currentLocation = currentLocation;
        this.totalDonations = totalDonations;
        this.availability = availability;
        this.sampleData = sampleData;
    }

    @Override
    public String displayInfo() {
        return "Donor ID: " + donorId + " | Name: " + getName()
                + " | Blood Group: " + bloodGroup + " | Phone: " + getPhoneNumber()
                + " | Location: " + currentLocation + " | Status: " + availability;
    }

    public String getAwardBadge() {
        if (totalDonations >= 20) {
            return "Champion Donor";
        } else if (totalDonations >= 10) {
            return "Hero Donor";
        } else if (totalDonations >= 5) {
            return "Life Saver";
        } else if (totalDonations >= 1) {
            return "First Donation";
        }
        return "New Donor";
    }

    public void addCompletedDonation() {
        totalDonations++;
    }

    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(availability);
    }

    public String getDonorId() {
        return donorId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(String homeAddress) {
        this.homeAddress = homeAddress;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(int totalDonations) {
        this.totalDonations = totalDonations;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public boolean isSampleData() {
        return sampleData;
    }

    @Override
    public String toString() {
        return donorId + " - " + getName() + " (" + bloodGroup + ")";
    }
}

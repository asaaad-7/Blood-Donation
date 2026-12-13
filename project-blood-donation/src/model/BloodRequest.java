package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * BloodRequest demonstrates Composition (owns Requester) and Aggregation (refers to Donor objects).
 */
public class BloodRequest {
    private final String requestId;
    private final Requester requester;
    private final String requiredBloodGroup;
    private final int requiredUnits;
    private final String hospitalName;
    private final String donationLocation;
    private final LocalDate requiredDate;
    private final String requestType;
    private String status;
    private final LocalDateTime createdAt;
    private final boolean sampleData;

    private final ArrayList<Donor> matchedDonors = new ArrayList<>();
    private final ArrayList<Donor> acceptedDonors = new ArrayList<>();
    private final ArrayList<String> respondedDonorIds = new ArrayList<>();

    public BloodRequest(String requestId, Requester requester, String requiredBloodGroup,
                        int requiredUnits, String hospitalName, String donationLocation,
                        LocalDate requiredDate, String requestType, String status,
                        LocalDateTime createdAt, boolean sampleData) {
        this.requestId = requestId;
        this.requester = requester;
        this.requiredBloodGroup = requiredBloodGroup;
        this.requiredUnits = requiredUnits;
        this.hospitalName = hospitalName;
        this.donationLocation = donationLocation;
        this.requiredDate = requiredDate;
        this.requestType = requestType;
        this.status = status;
        this.createdAt = createdAt;
        this.sampleData = sampleData;
    }

    public boolean isEmergency() {
        return "Emergency".equalsIgnoreCase(requestType);
    }

    public int getPriorityNumber() {
        return isEmergency() ? 1 : 2;
    }

    public String getPriorityLabel() {
        return isEmergency() ? "Priority 1: Emergency Request" : "Priority 2: Normal Request";
    }

    public boolean hasDonorResponded(String donorId) {
        return respondedDonorIds.contains(donorId);
    }

    public void recordDonorResponse(Donor donor, boolean approved) {
        respondedDonorIds.add(donor.getDonorId());
        if (approved && !acceptedDonors.contains(donor)) {
            acceptedDonors.add(donor);
        }
    }

    public String getRequestId() {
        return requestId;
    }

    public Requester getRequester() {
        return requester;
    }

    public String getRequiredBloodGroup() {
        return requiredBloodGroup;
    }

    public int getRequiredUnits() {
        return requiredUnits;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getDonationLocation() {
        return donationLocation;
    }

    public LocalDate getRequiredDate() {
        return requiredDate;
    }

    public String getRequestType() {
        return requestType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isSampleData() {
        return sampleData;
    }

    public ArrayList<Donor> getMatchedDonors() {
        return matchedDonors;
    }

    public ArrayList<Donor> getAcceptedDonors() {
        return acceptedDonors;
    }
}

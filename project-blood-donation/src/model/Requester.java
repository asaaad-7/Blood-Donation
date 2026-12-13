package model;

/**
 * Requester extends Person and overrides displayInfo().
 */
public class Requester extends Person {
    private final String requesterId;
    private final String hospitalName;
    private final String locationArea;

    public Requester(String requesterId, String name, String email, String phoneNumber,
                     String hospitalName, String locationArea) {
        super(name, email, phoneNumber);
        this.requesterId = requesterId;
        this.hospitalName = hospitalName;
        this.locationArea = locationArea;
    }

    @Override
    public String displayInfo() {
        return "Requester: " + getName() + " | Phone: " + getPhoneNumber()
                + " | Hospital: " + hospitalName + " (" + locationArea + ")";
    }

    public String getRequesterId() {
        return requesterId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getLocationArea() {
        return locationArea;
    }
}

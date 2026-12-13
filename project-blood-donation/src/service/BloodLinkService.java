package service;

import model.BloodRequest;
import model.Donation;
import model.Donor;
import model.Notification;
import model.Requester;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Central ArrayList-backed service managing donors, blood requests,
 * emergency prioritization, donor matching, notifications, and leaderboard ranking.
 */
public class BloodLinkService {
    public static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ArrayList<Donor> donors = new ArrayList<>();
    private final ArrayList<BloodRequest> requests = new ArrayList<>();
    private final ArrayList<Notification> notifications = new ArrayList<>();
    private final ArrayList<Donation> donations = new ArrayList<>();

    private int donorSeq = 100;
    private int requesterSeq = 200;
    private int requestSeq = 300;
    private int notificationSeq = 400;
    private int donationSeq = 500;

    public BloodLinkService(boolean loadSampleData) {
        if (loadSampleData) {
            seedSampleData();
        }
    }

    // ---------- Shared Validation & Parsing ----------

    public void requireNotBlank(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public int parseIntAtLeast(String text, int min, String errorMessage) {
        try {
            int value = Integer.parseInt(text == null ? "" : text.trim());
            if (value < min) {
                throw new IllegalArgumentException(errorMessage);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE_FMT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void validatePersonContact(String name, String email, String phone) {
        requireNotBlank(name, "Full name");
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        String e = email.trim();
        int at = e.indexOf('@');
        int dot = e.lastIndexOf('.');
        if (at <= 0 || dot <= at + 1 || dot >= e.length() - 1) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        String digits = phone == null ? "" : phone.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Please enter a valid phone number (7-15 digits).");
        }
    }

    // ---------- Donor CRUD ----------

    public Donor addDonor(String name, String email, String phone, String bloodGroup,
                          String homeAddress, String currentLocation, int totalDonations,
                          String availability, boolean sampleData) {
        validateDonor(name, email, phone, homeAddress, currentLocation, totalDonations, null);
        donorSeq++;
        Donor donor = new Donor(
                "D-" + donorSeq, name.trim(), email.trim(), phone.trim(),
                bloodGroup, homeAddress.trim(), currentLocation.trim(),
                totalDonations, availability, sampleData
        );
        donors.add(donor);
        return donor;
    }

    public void updateDonor(Donor donor, String name, String email, String phone, String bloodGroup,
                            String homeAddress, String currentLocation, int totalDonations, String availability) {
        validateDonor(name, email, phone, homeAddress, currentLocation, totalDonations, donor.getDonorId());
        donor.setName(name.trim());
        donor.setEmail(email.trim());
        donor.setPhoneNumber(phone.trim());
        donor.setBloodGroup(bloodGroup);
        donor.setHomeAddress(homeAddress.trim());
        donor.setCurrentLocation(currentLocation.trim());
        donor.setTotalDonations(totalDonations);
        donor.setAvailability(availability);
    }

    public boolean deleteDonor(Donor donor) {
        return donors.remove(donor);
    }

    private void validateDonor(String name, String email, String phone, String homeAddress,
                               String currentLocation, int totalDonations, String ignoreDonorId) {
        validatePersonContact(name, email, phone);
        requireNotBlank(homeAddress, "Home address");
        requireNotBlank(currentLocation, "Current location");
        if (totalDonations < 0) {
            throw new IllegalArgumentException("Total donations cannot be negative.");
        }

        String normPhone = phone.replaceAll("[^0-9]", "");
        for (Donor existing : donors) {
            if (ignoreDonorId != null && existing.getDonorId().equals(ignoreDonorId)) {
                continue;
            }
            if (existing.getEmail().equalsIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("A donor with this email already exists.");
            }
            if (existing.getPhoneNumber().replaceAll("[^0-9]", "").equals(normPhone)) {
                throw new IllegalArgumentException("A donor with this phone number already exists.");
            }
        }
    }

    public ArrayList<Donor> getDonors() {
        return donors;
    }

    public Donor findDonorById(String donorId) {
        for (Donor d : donors) {
            if (d.getDonorId().equals(donorId)) {
                return d;
            }
        }
        return null;
    }

    // ---------- Smart Blood Compatibility & Search ----------

    public boolean isCompatibleBloodGroup(String donorGroup, String recipientGroup) {
        if (donorGroup == null || recipientGroup == null) {
            return false;
        }
        List<String> compatible = switch (recipientGroup) {
            case "O-" -> List.of("O-");
            case "O+" -> List.of("O-", "O+");
            case "A-" -> List.of("O-", "A-");
            case "A+" -> List.of("O-", "O+", "A-", "A+");
            case "B-" -> List.of("O-", "B-");
            case "B+" -> List.of("O-", "O+", "B-", "B+");
            case "AB-" -> List.of("O-", "A-", "B-", "AB-");
            case "AB+" -> List.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+");
            default -> List.of();
        };
        return compatible.contains(donorGroup);
    }

    public ArrayList<Donor> searchDonors(String bloodGroupFilter, String locationQuery,
                                         boolean availableOnly, boolean includeCompatible) {
        String loc = locationQuery == null ? "" : locationQuery.trim().toLowerCase();
        ArrayList<Donor> results = new ArrayList<>();

        for (Donor d : donors) {
            if (availableOnly && !d.isAvailable()) {
                continue;
            }
            if (bloodGroupFilter != null && !"All".equals(bloodGroupFilter)) {
                boolean groupOk = includeCompatible
                        ? isCompatibleBloodGroup(d.getBloodGroup(), bloodGroupFilter)
                        : d.getBloodGroup().equals(bloodGroupFilter);
                if (!groupOk) {
                    continue;
                }
            }
            if (!loc.isEmpty()) {
                boolean locOk = d.getCurrentLocation().toLowerCase().contains(loc)
                        || d.getHomeAddress().toLowerCase().contains(loc);
                if (!locOk) {
                    continue;
                }
            }
            results.add(d);
        }

        results.sort(Comparator
                .comparing((Donor d) -> d.isAvailable() ? 0 : 1)
                .thenComparingInt(d -> (bloodGroupFilter != null && d.getBloodGroup().equals(bloodGroupFilter)) ? 0 : 1)
                .thenComparing(Donor::getTotalDonations, Comparator.reverseOrder())
                .thenComparing(Donor::getName, String.CASE_INSENSITIVE_ORDER));

        return results;
    }

    // ---------- Blood Requests & Emergency Priority ----------

    public BloodRequest createBloodRequest(String patientName, String email, String phone,
                                           String requiredBloodGroup, int requiredUnits,
                                           String hospitalName, String donationLocation,
                                           LocalDate requiredDate, String requestType,
                                           boolean allowPastDate, boolean sampleData) {
        validatePersonContact(patientName, email, phone);
        if (requiredUnits <= 0) {
            throw new IllegalArgumentException("Required blood units must be a positive number.");
        }
        requireNotBlank(hospitalName, "Hospital name");
        requireNotBlank(donationLocation, "Donation location");
        if (requiredDate == null) {
            throw new IllegalArgumentException("Required date must be in yyyy-MM-dd format.");
        }
        if (!allowPastDate && requiredDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Required donation date cannot be in the past.");
        }

        requesterSeq++;
        Requester requester = new Requester(
                "REQ-P" + requesterSeq, patientName.trim(), email.trim(),
                phone.trim(), hospitalName.trim(), donationLocation.trim()
        );

        requestSeq++;
        BloodRequest request = new BloodRequest(
                "BR-" + requestSeq, requester, requiredBloodGroup, requiredUnits,
                hospitalName.trim(), donationLocation.trim(), requiredDate,
                requestType, "Pending", LocalDateTime.now(), sampleData
        );
        requests.add(request);

        if (request.isEmergency()) {
            notifyMatchingDonors(request);
        }
        return request;
    }

    private void notifyMatchingDonors(BloodRequest request) {
        String area = request.getDonationLocation().toLowerCase();
        int matchCount = 0;

        for (Donor donor : donors) {
            if (donor.isAvailable() && isCompatibleBloodGroup(donor.getBloodGroup(), request.getRequiredBloodGroup())) {
                request.getMatchedDonors().add(donor);
                matchCount++;

                boolean nearby = donor.getCurrentLocation().toLowerCase().contains(area)
                        || area.contains(donor.getCurrentLocation().toLowerCase());
                String locTag = nearby
                        ? "Nearby Location: " + donor.getCurrentLocation()
                        : "Location: " + donor.getCurrentLocation();

                String msg = String.format(
                        "EMERGENCY %s: Need %d unit(s) of %s for %s at %s (%s) on %s. [%s] Contact: %s (%s)",
                        request.getRequestId(), request.getRequiredUnits(), request.getRequiredBloodGroup(),
                        request.getRequester().getName(), request.getHospitalName(),
                        request.getDonationLocation(), request.getRequiredDate().format(DATE_FMT),
                        locTag, request.getRequester().getName(), request.getRequester().getPhoneNumber()
                );
                addNotification("Emergency Donor Match", donor.getDonorId(), donor.getName(),
                        request.getRequestId(), msg);
            }
        }

        String alertMsg = String.format(
                "Emergency alert for %s: %d unit(s) of %s at %s (%s) by %s. Notified %d donor(s).",
                request.getRequestId(), request.getRequiredUnits(), request.getRequiredBloodGroup(),
                request.getHospitalName(), request.getDonationLocation(),
                request.getRequiredDate().format(DATE_FMT), matchCount
        );
        addNotification("Emergency Alert", "SYSTEM", "System Alert", request.getRequestId(), alertMsg);
    }

    public ArrayList<BloodRequest> getSortedRequests() {
        ArrayList<BloodRequest> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator
                .comparingInt(BloodRequest::getPriorityNumber)
                .thenComparing(BloodRequest::getRequiredDate)
                .thenComparing(BloodRequest::getCreatedAt));
        return sorted;
    }

    public ArrayList<BloodRequest> getEmergencyRequestsSorted() {
        ArrayList<BloodRequest> emergencyOnly = new ArrayList<>();
        for (BloodRequest r : getSortedRequests()) {
            if (r.isEmergency()) {
                emergencyOnly.add(r);
            }
        }
        return emergencyOnly;
    }

    public BloodRequest findRequestById(String requestId) {
        for (BloodRequest r : requests) {
            if (r.getRequestId().equals(requestId)) {
                return r;
            }
        }
        return null;
    }

    public void respondToRequest(BloodRequest request, Donor donor, boolean approved) {
        if ("Completed".equalsIgnoreCase(request.getStatus()) || "Cancelled".equalsIgnoreCase(request.getStatus())) {
            throw new IllegalStateException("This request is already " + request.getStatus()
                    + " and cannot accept further donor responses.");
        }
        if (request.hasDonorResponded(donor.getDonorId())) {
            throw new IllegalStateException("Donor " + donor.getName()
                    + " has already responded to request " + request.getRequestId() + ".");
        }

        request.recordDonorResponse(donor, approved);

        if (approved) {
            if ("Pending".equalsIgnoreCase(request.getStatus())) {
                request.setStatus("Accepted");
            }
            String msg = String.format(
                    "Donor %s approved %s! Blood Group: %s | Phone: %s | Current Location: %s",
                    donor.getName(), request.getRequestId(), donor.getBloodGroup(),
                    donor.getPhoneNumber(), donor.getCurrentLocation()
            );
            addNotification("Requester Approval", request.getRequester().getRequesterId(),
                    "Requester: " + request.getRequester().getName(), request.getRequestId(), msg);
        } else {
            String msg = String.format(
                    "Donor %s (%s) declined request %s.",
                    donor.getName(), donor.getBloodGroup(), request.getRequestId()
            );
            addNotification("Donor Declined", request.getRequester().getRequesterId(),
                    "Requester: " + request.getRequester().getName(), request.getRequestId(), msg);
        }
    }

    // ---------- Notifications ----------

    public Notification addNotification(String type, String recipientId, String recipientName,
                                        String relatedRequestId, String message) {
        notificationSeq++;
        Notification n = new Notification(
                "N-" + notificationSeq, type, recipientId, recipientName,
                relatedRequestId, message, LocalDateTime.now(), false
        );
        notifications.add(n);
        return n;
    }

    public ArrayList<Notification> getNotificationsNewestFirst() {
        ArrayList<Notification> list = new ArrayList<>(notifications);
        list.sort(Comparator.comparing(Notification::getDateTime).reversed()
                .thenComparing(Notification::getNotificationId, Comparator.reverseOrder()));
        return list;
    }

    public int getUnreadNotificationCount() {
        int count = 0;
        for (Notification n : notifications) {
            if (!n.isRead()) {
                count++;
            }
        }
        return count;
    }

    // ---------- Completed Donations & Leaderboard ----------

    public Donation recordCompletedDonation(Donor donor, int units, String hospitalName,
                                            LocalDate date, boolean sampleData) {
        if (donor == null) {
            throw new IllegalArgumentException("Please select a donor.");
        }
        if (units <= 0) {
            throw new IllegalArgumentException("Units donated must be a positive number.");
        }
        requireNotBlank(hospitalName, "Hospital / blood bank name");
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Please enter a valid donation date (yyyy-MM-dd, not in the future).");
        }

        donor.addCompletedDonation();
        donationSeq++;
        Donation record = new Donation(
                "DN-" + donationSeq, donor, donor.getBloodGroup(),
                units, hospitalName.trim(), date, sampleData
        );
        donations.add(record);
        return record;
    }

    public ArrayList<Donor> getLeaderboardDonors() {
        ArrayList<Donor> ranked = new ArrayList<>(donors);
        ranked.sort(Comparator
                .comparingInt(Donor::getTotalDonations).reversed()
                .thenComparing(Donor::getName, String.CASE_INSENSITIVE_ORDER));
        return ranked;
    }

    public ArrayList<Donation> getDonations() {
        return donations;
    }

    // ---------- Dashboard Counts ----------

    public int getTotalDonors() {
        return donors.size();
    }

    public int getAvailableDonors() {
        int count = 0;
        for (Donor d : donors) {
            if (d.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalRequests() {
        return requests.size();
    }

    public int getEmergencyRequestCount() {
        int count = 0;
        for (BloodRequest r : requests) {
            if (r.isEmergency()) {
                count++;
            }
        }
        return count;
    }

    public int getNormalRequestCount() {
        return requests.size() - getEmergencyRequestCount();
    }

    public int getCompletedRequestCount() {
        int count = 0;
        for (BloodRequest r : requests) {
            if ("Completed".equalsIgnoreCase(r.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getTotalDonationsCount() {
        int total = 0;
        for (Donor d : donors) {
            total += d.getTotalDonations();
        }
        return total;
    }

    // ---------- Sample Startup Data ----------

    private void seedSampleData() {
        Donor d1 = addDonor("Rahim Uddin", "rahim@sample.com", "01711001101", "O-",
                "Road 5, Dhanmondi", "Dhanmondi", 20, "Available", true);
        Donor d2 = addDonor("Nadia Islam", "nadia@sample.com", "01711001102", "A+",
                "Block C, Banani", "Banani", 11, "Available", true);
        Donor d3 = addDonor("Tariq Hasan", "tariq@sample.com", "01711001103", "B+",
                "Sector 7, Uttara", "Uttara", 5, "Available", true);
        Donor d4 = addDonor("Sadia Karim", "sadia@sample.com", "01711001104", "AB+",
                "Road 12, Gulshan", "Gulshan", 2, "Available", true);
        addDonor("Farhan Ahmed", "farhan@sample.com", "01711001105", "O+",
                "Mirpur 10", "Mirpur", 1, "Available", true);
        addDonor("Mehedi Chowdhury", "mehedi@sample.com", "01711001106", "A-",
                "Motijheel", "Motijheel", 7, "Unavailable", true);
        addDonor("Tasnim Akter", "tasnim@sample.com", "01711001107", "B-",
                "Shahbagh", "Shahbagh", 0, "Available", true);

        LocalDate today = LocalDate.now();

        createBloodRequest("Mahmudul Hasan", "mahmud@sample.com", "01812002201",
                "AB+", 1, "Dhaka Medical College", "Shahbagh", today.plusDays(3), "Normal", true, true);

        BloodRequest rEmergency = createBloodRequest("Kamrul Islam", "kamrul@sample.com", "01812002202",
                "A+", 2, "Square Hospital", "Dhanmondi", today, "Emergency", true, true);

        createBloodRequest("Nusrat Jahan", "nusrat@sample.com", "01812002203",
                "B+", 1, "United Hospital", "Gulshan", today.plusDays(1), "Emergency", true, true);

        BloodRequest rDone = createBloodRequest("Salman Farshi", "salman@sample.com", "01812002204",
                "O-", 1, "Labaid Hospital", "Dhanmondi", today.minusDays(2), "Normal", true, true);
        rDone.setStatus("Completed");

        respondToRequest(rEmergency, d2, true);

        donations.add(new Donation("DN-500", d1, d1.getBloodGroup(), 1, "Labaid Hospital", today.minusDays(2), true));
        donations.add(new Donation("DN-499", d3, d3.getBloodGroup(), 1, "Uttara Blood Center", today.minusDays(15), true));
        donations.add(new Donation("DN-498", d4, d4.getBloodGroup(), 1, "Square Hospital", today.minusDays(30), true));
    }
}

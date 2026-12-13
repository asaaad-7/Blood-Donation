package model;

import java.time.LocalDateTime;

/**
 * In-app notification stored in memory.
 */
public class Notification {
    private final String notificationId;
    private final String type;
    private final String recipientId;
    private final String recipientName;
    private final String relatedRequestId;
    private final String message;
    private final LocalDateTime dateTime;
    private boolean read;

    public Notification(String notificationId, String type, String recipientId, String recipientName,
                        String relatedRequestId, String message, LocalDateTime dateTime, boolean read) {
        this.notificationId = notificationId;
        this.type = type;
        this.recipientId = recipientId;
        this.recipientName = recipientName;
        this.relatedRequestId = relatedRequestId;
        this.message = message;
        this.dateTime = dateTime;
        this.read = read;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getType() {
        return type;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getRelatedRequestId() {
        return relatedRequestId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}

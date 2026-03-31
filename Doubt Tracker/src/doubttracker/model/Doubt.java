package doubttracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Doubt implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status {
        PENDING, RESOLVED
    }

    public enum Priority {
        LOW, MEDIUM, HIGH
    }

    private int id;
    private String subject;
    private String topic;
    private String questionText;
    private Status status;
    private Priority priority;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public Doubt(int id, String subject, String topic, String questionText, Priority priority) {
        this.id = id;
        this.subject = subject;
        this.topic = topic;
        this.questionText = questionText;
        this.priority = priority;
        this.status = Status.PENDING;
        this.notes = "";
        this.createdAt = LocalDateTime.now();
        this.resolvedAt = null;
    }

    // Getters
    public int getId() { return id; }
    public String getSubject() { return subject; }
    public String getTopic() { return topic; }
    public String getQuestionText() { return questionText; }
    public Status getStatus() { return status; }
    public Priority getPriority() { return priority; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }

    // Setters
    public void setStatus(Status status) {
        this.status = status;
        if (status == Status.RESOLVED) {
            this.resolvedAt = LocalDateTime.now();
        }
    }
    public void setNotes(String notes) { this.notes = notes; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public String getCreatedAtFormatted() {
        return createdAt.format(FORMATTER);
    }

    public String getResolvedAtFormatted() {
        return resolvedAt != null ? resolvedAt.format(FORMATTER) : "Not resolved yet";
    }

    @Override
    public String toString() {
        return String.format("[#%d] [%s] [%s] %s | %s > %s",
                id, status, priority, questionText, subject, topic);
    }
}

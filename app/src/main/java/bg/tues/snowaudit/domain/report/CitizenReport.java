package bg.tues.snowaudit.domain.report;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

/** A citizen says there is a problem with an object, for example that it is not cleaned. */
@Entity
@Table(name = "citizen_report")
public class CitizenReport {

    static final int MAX_TEXT_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "object_id")
    private CleaningObject object;
    private Long reporterId;
    @Enumerated(EnumType.STRING)
    @Column(name = "report_type")
    private ReportType type;
    private String description;
    private String photoUrl;
    private Instant createdAt;

    protected CitizenReport() {
        // for JPA
    }

    /**
     * @param description optional free text, may be null
     * @param photoUrl    optional http(s) link to a photo, may be null
     */
    public CitizenReport(CleaningObject object, Long reporterId, ReportType type,
                         String description, String photoUrl, Instant createdAt) {
        this.object = Objects.requireNonNull(object, "object");
        this.reporterId = Objects.requireNonNull(reporterId, "reporterId");
        this.type = Objects.requireNonNull(type, "type");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.description = checkLength(description, "Description");
        this.photoUrl = checkPhotoUrl(photoUrl);
    }

    private static String checkLength(String text, String field) {
        if (text != null && text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(field + " must be at most " + MAX_TEXT_LENGTH + " characters");
        }
        return text;
    }

    private static String checkPhotoUrl(String url) {
        if (url != null && !url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("Photo URL must start with http:// or https://");
        }
        return checkLength(url, "Photo URL");
    }

    public Long getId() {
        return id;
    }

    public CleaningObject getObject() {
        return object;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public ReportType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

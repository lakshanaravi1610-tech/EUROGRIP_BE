package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "app_users")
@BatchSize(size = 20)
public class ShopUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(name = "referral_code", nullable = false, unique = true, length = 32)
    private String referralCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(name = "preferred_language", nullable = false, length = 5)
    private String preferredLanguage = "en";

    @Column(nullable = false, length = 5)
    private String theme = "light";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ShopUser() {
    }

    public ShopUser(String phoneNumber, UserRole role) {
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    @PrePersist
    void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (referralCode == null) {
            referralCode = UUID.randomUUID().toString().replace("-", "");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public UserRole getRole() {
        return role;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public String getTheme() {
        return theme;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}

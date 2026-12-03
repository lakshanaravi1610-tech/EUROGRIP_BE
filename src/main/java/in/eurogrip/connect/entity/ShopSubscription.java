package in.eurogrip.connect.entity;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shop_subscriptions")
public class ShopSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false, unique = true)
    private ShopUser owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "activated_at")
    private Instant activatedAt;

    protected ShopSubscription() {
    }

    public ShopSubscription(ShopUser owner) {
        this.owner = owner;
        this.status = SubscriptionStatus.PENDING;
    }

    @PrePersist
    void setRequestedAtIfMissing() {
        if (requestedAt == null) {
            requestedAt = Instant.now();
        }
    }

    public void requestPremium() {
        if (status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.PENDING) {
            throw new IllegalStateException("Premium is already active or awaiting review.");
        }
        status = SubscriptionStatus.PENDING;
        requestedAt = Instant.now();
        activatedAt = null;
    }

    public void activate() {
        if (status != SubscriptionStatus.PENDING) {
            throw new IllegalStateException("Only pending Premium requests can be activated.");
        }
        status = SubscriptionStatus.ACTIVE;
        activatedAt = Instant.now();
    }

    public void deactivate() {
        if (status != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("Only active Premium subscriptions can be deactivated.");
        }
        status = SubscriptionStatus.INACTIVE;
        activatedAt = null;
    }

    public UUID getId() {
        return id;
    }

    public ShopUser getOwner() {
        return owner;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }

    public Instant getActivatedAt() {
        return activatedAt;
    }
}

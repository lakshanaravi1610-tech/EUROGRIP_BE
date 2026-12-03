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
@Table(name = "reward_redemptions")
public class RewardRedemption {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private ShopUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;

    @Column(name = "reward_name_snapshot", nullable = false, length = 120)
    private String rewardName;

    @Enumerated(EnumType.STRING)
    @Column(name = "reward_category_snapshot", nullable = false, length = 20)
    private RewardCategory rewardCategory;

    @Column(name = "points_spent", nullable = false)
    private long pointsSpent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RewardStatus status = RewardStatus.PENDING;

    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;

    protected RewardRedemption() {
    }

    public RewardRedemption(ShopUser owner, Reward reward) {
        this.owner = owner;
        this.reward = reward;
        this.rewardName = reward.getName();
        this.rewardCategory = reward.getCategory();
        this.pointsSpent = reward.getPointsCost();
        this.status = RewardStatus.PENDING;
    }

    public void fulfill() {
        requirePending();
        status = RewardStatus.FULFILLED;
    }

    public void cancel() {
        requirePending();
        status = RewardStatus.CANCELLED;
    }

    private void requirePending() {
        if (status != RewardStatus.PENDING) {
            throw new IllegalStateException("Only pending reward requests can be updated.");
        }
    }

    @PrePersist
    void setRequestedAtIfMissing() {
        if (requestedAt == null) {
            requestedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public ShopUser getOwner() {
        return owner;
    }

    public Reward getReward() {
        return reward;
    }

    public String getRewardName() {
        return rewardName;
    }

    public RewardCategory getRewardCategory() {
        return rewardCategory;
    }

    public long getPointsSpent() {
        return pointsSpent;
    }

    public RewardStatus getStatus() {
        return status;
    }

    public Instant getRequestedAt() {
        return requestedAt;
    }
}

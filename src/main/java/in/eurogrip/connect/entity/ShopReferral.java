package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shop_referrals")
public class ShopReferral {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "referrer_user_id", nullable = false)
    private ShopUser referrer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "referred_user_id", nullable = false)
    private ShopUser referred;

    @Column(name = "credited_at", nullable = false)
    private Instant creditedAt;

    protected ShopReferral() {
    }

    public UUID getId() { return id; }
    public ShopUser getReferrer() { return referrer; }
    public ShopUser getReferred() { return referred; }
    public Instant getCreditedAt() { return creditedAt; }
}

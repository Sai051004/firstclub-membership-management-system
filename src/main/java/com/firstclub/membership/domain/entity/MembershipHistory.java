package com.firstclub.membership.domain.entity;

import com.firstclub.membership.domain.common.BaseEntity;
import com.firstclub.membership.domain.enums.HistoryAction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "membership_history")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MembershipHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private HistoryAction action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "old_tier_id")
    private MembershipTier oldTier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_tier_id")
    private MembershipTier newTier;

    @Column(name = "action_at", nullable = false)
    private Instant timestamp;

    @Column(name = "metadata_json", length = 4096)
    private String metadataJson;

    public static MembershipHistory record(
            Subscription subscription,
            HistoryAction action,
            MembershipTier oldTier,
            MembershipTier newTier,
            String metadataJson,
            Instant timestamp
    ) {
        MembershipHistory history = new MembershipHistory();
        history.subscription = subscription;
        history.user = subscription.getUser();
        history.action = action;
        history.oldTier = oldTier;
        history.newTier = newTier;
        history.metadataJson = metadataJson;
        history.timestamp = timestamp;
        return history;
    }
}

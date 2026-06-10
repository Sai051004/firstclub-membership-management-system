package com.firstclub.membership.domain.valueobject;

import com.firstclub.membership.domain.enums.PlanDuration;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.Instant;
import java.time.ZoneOffset;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MembershipPeriod {

    @Column(name = "start_date", nullable = false)
    private Instant startDate;

    @Column(name = "end_date", nullable = false)
    private Instant endDate;

    public static MembershipPeriod startingNow(Instant now, PlanDuration duration) {
        return of(now, addMonths(now, duration.months()));
    }

    public static MembershipPeriod renewFrom(Instant currentEndDate, Instant now, PlanDuration duration) {
        Instant start = currentEndDate != null && currentEndDate.isAfter(now) ? currentEndDate : now;
        return of(start, addMonths(start, duration.months()));
    }

    public static MembershipPeriod of(Instant startDate, Instant endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Membership period start and end dates are required");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Membership period end date must be after start date");
        }
        return new MembershipPeriod(startDate, endDate);
    }

    public boolean isExpiredAt(Instant instant) {
        return !endDate.isAfter(instant);
    }

    private static Instant addMonths(Instant instant, int months) {
        return instant.atZone(ZoneOffset.UTC).plusMonths(months).toInstant();
    }
}

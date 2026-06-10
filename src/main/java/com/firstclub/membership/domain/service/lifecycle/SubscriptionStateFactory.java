package com.firstclub.membership.domain.service.lifecycle;

import com.firstclub.membership.domain.enums.SubscriptionStatus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionStateFactory {

    private final Map<SubscriptionStatus, SubscriptionState> states = new EnumMap<>(SubscriptionStatus.class);

    public SubscriptionStateFactory(List<SubscriptionState> stateList) {
        stateList.forEach(state -> states.put(state.status(), state));
    }

    public SubscriptionState stateFor(SubscriptionStatus status) {
        SubscriptionState state = states.get(status);
        if (state == null) {
            throw new IllegalArgumentException("No state handler for " + status);
        }
        return state;
    }
}

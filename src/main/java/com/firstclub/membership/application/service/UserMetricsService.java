package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.metrics.TierEvaluationResponse;
import com.firstclub.membership.application.dto.metrics.UserMetricsRequest;
import com.firstclub.membership.application.dto.metrics.UserMetricsResponse;
import com.firstclub.membership.application.mapper.UserMetricsMapper;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.entity.UserMetrics;
import com.firstclub.membership.domain.valueobject.Money;
import com.firstclub.membership.infrastructure.persistence.UserMetricsRepository;
import com.firstclub.membership.infrastructure.persistence.UserRepository;
import com.firstclub.membership.infrastructure.security.CurrentUserService;
import com.firstclub.membership.shared.exception.UserNotFoundException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserMetricsService {

    private final UserRepository userRepository;
    private final UserMetricsRepository metricsRepository;
    private final UserMetricsMapper mapper;
    private final CurrentUserService currentUserService;
    private final MembershipEvaluationService evaluationService;

    @Transactional
    public UserMetricsResponse updateMetrics(UUID userId, UserMetricsRequest request) {
        currentUserService.assertSelfOrAdmin(userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        UserMetrics metrics = metricsRepository.findByUserId(userId).orElseGet(() -> UserMetrics.create(user));
        metrics.update(
                request.totalOrders(),
                Money.of(request.monthlySpend(), request.currency() == null ? "INR" : request.currency()),
                request.cohort(),
                request.region(),
                request.loyaltyPoints(),
                request.purchaseCategories(),
                request.membershipAgeDays()
        );
        return mapper.toResponse(metricsRepository.save(metrics));
    }

    @Transactional(readOnly = true)
    public UserMetricsResponse getMetrics(UUID userId) {
        currentUserService.assertSelfOrAdmin(userId);
        UserMetrics metrics = metricsRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));
        return mapper.toResponse(metrics);
    }

    @Transactional
    public UserMetrics ensureMetrics(User user) {
        return metricsRepository.findByUserId(user.getId()).orElseGet(() -> metricsRepository.save(UserMetrics.create(user)));
    }

    public TierEvaluationResponse evaluate(UUID userId) {
        return evaluationService.evaluate(userId);
    }
}

package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.application.dto.rule.TierRuleRequest;
import com.firstclub.membership.application.dto.rule.TierRuleResponse;
import com.firstclub.membership.application.dto.tier.MembershipTierRequest;
import com.firstclub.membership.application.dto.tier.MembershipTierResponse;
import com.firstclub.membership.application.mapper.BenefitMapper;
import com.firstclub.membership.application.mapper.MembershipTierMapper;
import com.firstclub.membership.application.mapper.TierRuleMapper;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.TierRule;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.infrastructure.persistence.MembershipTierRepository;
import com.firstclub.membership.infrastructure.persistence.TierBenefitRepository;
import com.firstclub.membership.infrastructure.persistence.TierRuleRepository;
import com.firstclub.membership.shared.api.PageResponse;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import com.firstclub.membership.shared.exception.TierNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MembershipTierService {

    private final MembershipTierRepository tierRepository;
    private final TierBenefitRepository tierBenefitRepository;
    private final TierRuleRepository tierRuleRepository;
    private final MembershipTierMapper tierMapper;
    private final BenefitMapper benefitMapper;
    private final TierRuleMapper tierRuleMapper;

    @Transactional(readOnly = true)
    public PageResponse<MembershipTierResponse> getTiers(Status status, Pageable pageable) {
        var page = status == null ? tierRepository.findAll(pageable) : tierRepository.findByStatus(status, pageable);
        return PageResponse.from(page.map(tierMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public MembershipTierResponse getTier(UUID id) {
        MembershipTier tier = findTier(id);
        List<BenefitResponse> benefits = tierBenefitRepository.findByTierId(id).stream()
                .map(tierBenefit -> benefitMapper.toResponse(tierBenefit.getBenefit()))
                .toList();
        List<TierRuleResponse> rules = tierRuleRepository.findByTierIdAndStatusOrderByPriorityAsc(id, Status.ACTIVE).stream()
                .map(tierRuleMapper::toResponse)
                .toList();
        return tierMapper.toResponse(tier, benefits, rules);
    }

    @Transactional
    public MembershipTierResponse create(MembershipTierRequest request) {
        if (tierRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Tier name already exists");
        }
        if (tierRepository.existsByLevel(request.level())) {
            throw new DuplicateResourceException("Tier level already exists");
        }
        return tierMapper.toResponse(tierRepository.save(MembershipTier.create(request.name(), request.level(), request.description())));
    }

    @Transactional
    public MembershipTierResponse update(UUID id, MembershipTierRequest request) {
        MembershipTier tier = findTier(id);
        tier.update(request.name(), request.level(), request.description());
        return tierMapper.toResponse(tierRepository.save(tier));
    }

    @Transactional
    public MembershipTierResponse setActive(UUID id, boolean active) {
        MembershipTier tier = findTier(id);
        if (active) {
            tier.activate();
        } else {
            tier.deactivate();
        }
        return tierMapper.toResponse(tierRepository.save(tier));
    }

    @Transactional
    public TierRuleResponse addRule(UUID tierId, TierRuleRequest request) {
        MembershipTier tier = findTier(tierId);
        TierRule rule = TierRule.create(tier, request.criterion(), request.operator(), request.value(), request.priority());
        return tierRuleMapper.toResponse(tierRuleRepository.save(rule));
    }

    @Transactional
    public TierRuleResponse updateRule(UUID tierId, UUID ruleId, TierRuleRequest request) {
        findTier(tierId);
        TierRule rule = tierRuleRepository.findById(ruleId).orElseThrow(() -> new TierNotFoundException("Tier rule not found: " + ruleId));
        if (!rule.getTier().getId().equals(tierId)) {
            throw new TierNotFoundException("Tier rule does not belong to tier: " + tierId);
        }
        rule.update(request.criterion(), request.operator(), request.value(), request.priority());
        return tierRuleMapper.toResponse(tierRuleRepository.save(rule));
    }

    @Transactional
    public TierRuleResponse setRuleActive(UUID tierId, UUID ruleId, boolean active) {
        findTier(tierId);
        TierRule rule = tierRuleRepository.findById(ruleId).orElseThrow(() -> new TierNotFoundException("Tier rule not found: " + ruleId));
        if (!rule.getTier().getId().equals(tierId)) {
            throw new TierNotFoundException("Tier rule does not belong to tier: " + tierId);
        }
        if (active) {
            rule.activate();
        } else {
            rule.deactivate();
        }
        return tierRuleMapper.toResponse(tierRuleRepository.save(rule));
    }

    public MembershipTier findActiveTier(UUID id) {
        MembershipTier tier = findTier(id);
        if (tier.getStatus() != Status.ACTIVE) {
            throw new TierNotFoundException(id);
        }
        return tier;
    }

    public MembershipTier defaultActiveTier() {
        return tierRepository.findFirstByStatusOrderByLevelAsc(Status.ACTIVE)
                .orElseThrow(() -> new TierNotFoundException("No active tiers configured"));
    }

    public MembershipTier findTier(UUID id) {
        return tierRepository.findById(id).orElseThrow(() -> new TierNotFoundException(id));
    }
}

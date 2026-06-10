package com.firstclub.membership.application.service;

import com.firstclub.membership.application.dto.benefit.BenefitRequest;
import com.firstclub.membership.application.dto.benefit.BenefitResponse;
import com.firstclub.membership.application.mapper.BenefitMapper;
import com.firstclub.membership.domain.entity.Benefit;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.TierBenefit;
import com.firstclub.membership.domain.enums.Status;
import com.firstclub.membership.infrastructure.persistence.BenefitRepository;
import com.firstclub.membership.infrastructure.persistence.TierBenefitRepository;
import com.firstclub.membership.shared.exception.BenefitNotFoundException;
import com.firstclub.membership.shared.exception.DuplicateResourceException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BenefitService {

    private final BenefitRepository benefitRepository;
    private final TierBenefitRepository tierBenefitRepository;
    private final MembershipTierService tierService;
    private final BenefitMapper mapper;

    @Transactional
    public BenefitResponse create(BenefitRequest request) {
        Benefit benefit = Benefit.create(request.type(), request.value(), request.configurationJson());
        return mapper.toResponse(benefitRepository.save(benefit));
    }

    @Transactional
    public BenefitResponse update(UUID id, BenefitRequest request) {
        Benefit benefit = findBenefit(id);
        benefit.update(request.type(), request.value(), request.configurationJson());
        return mapper.toResponse(benefitRepository.save(benefit));
    }

    @Transactional
    public BenefitResponse setActive(UUID id, boolean active) {
        Benefit benefit = findBenefit(id);
        if (active) {
            benefit.activate();
        } else {
            benefit.deactivate();
        }
        return mapper.toResponse(benefitRepository.save(benefit));
    }

    @Transactional
    public void assignBenefitToTier(UUID tierId, UUID benefitId) {
        if (tierBenefitRepository.existsByTierIdAndBenefitId(tierId, benefitId)) {
            throw new DuplicateResourceException("Benefit is already assigned to tier");
        }
        MembershipTier tier = tierService.findActiveTier(tierId);
        Benefit benefit = findActiveBenefit(benefitId);
        tierBenefitRepository.save(new TierBenefit(tier, benefit));
    }

    @Transactional
    public void removeBenefitFromTier(UUID tierId, UUID benefitId) {
        TierBenefit tierBenefit = tierBenefitRepository.findByTierIdAndBenefitId(tierId, benefitId)
                .orElseThrow(() -> new BenefitNotFoundException(benefitId));
        tierBenefitRepository.delete(tierBenefit);
    }

    @Transactional(readOnly = true)
    public List<BenefitResponse> getTierBenefits(UUID tierId) {
        tierService.findTier(tierId);
        return tierBenefitRepository.findByTierId(tierId).stream()
                .map(TierBenefit::getBenefit)
                .map(mapper::toResponse)
                .toList();
    }

    public Benefit findActiveBenefit(UUID id) {
        Benefit benefit = findBenefit(id);
        if (benefit.getStatus() != Status.ACTIVE) {
            throw new BenefitNotFoundException(id);
        }
        return benefit;
    }

    public Benefit findBenefit(UUID id) {
        return benefitRepository.findById(id).orElseThrow(() -> new BenefitNotFoundException(id));
    }
}

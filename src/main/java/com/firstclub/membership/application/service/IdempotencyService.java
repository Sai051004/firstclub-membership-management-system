package com.firstclub.membership.application.service;

import com.firstclub.membership.domain.entity.IdempotencyRecord;
import com.firstclub.membership.infrastructure.persistence.IdempotencyRecordRepository;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;

    @Transactional(readOnly = true)
    public Optional<UUID> resolve(String key, UUID userId, String operation) {
        if (!StringUtils.hasText(key)) {
            return Optional.empty();
        }
        return repository.findByUserIdAndOperationAndRequestKey(userId, operation, key.trim())
                .map(IdempotencyRecord::getResourceId);
    }

    @Transactional
    public void remember(String key, UUID userId, String operation, UUID resourceId) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        if (repository.findByUserIdAndOperationAndRequestKey(userId, operation, key.trim()).isEmpty()) {
            repository.save(new IdempotencyRecord(key.trim(), userId, operation, resourceId));
        }
    }
}

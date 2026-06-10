package com.firstclub.membership.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.firstclub.membership.domain.entity.MembershipPlan;
import com.firstclub.membership.domain.entity.MembershipTier;
import com.firstclub.membership.domain.entity.Role;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.entity.User;
import com.firstclub.membership.domain.enums.PlanDuration;
import com.firstclub.membership.domain.enums.RoleName;
import com.firstclub.membership.domain.valueobject.Money;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.RollbackException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@DataJpaTest
@ActiveProfiles("test")
@Import(SubscriptionConcurrencyTest.JpaAuditingConfig.class)
class SubscriptionConcurrencyTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void optimisticLockingAllowsOnlyOneConcurrentTierChangeToCommit() {
        SeedData seedData = new TransactionTemplate(transactionManager).execute(status -> seedSubscription());

        EntityManager first = entityManagerFactory.createEntityManager();
        EntityManager second = entityManagerFactory.createEntityManager();
        try {
            first.getTransaction().begin();
            second.getTransaction().begin();

            Subscription firstCopy = first.find(Subscription.class, seedData.subscriptionId());
            Subscription secondCopy = second.find(Subscription.class, seedData.subscriptionId());
            MembershipTier gold = first.find(MembershipTier.class, seedData.goldTierId());
            MembershipTier platinum = second.find(MembershipTier.class, seedData.platinumTierId());

            firstCopy.changeTier(gold);
            secondCopy.changeTier(platinum);

            first.getTransaction().commit();
            assertThatThrownBy(second.getTransaction()::commit).isInstanceOf(RollbackException.class);
        } finally {
            if (first.getTransaction().isActive()) {
                first.getTransaction().rollback();
            }
            if (second.getTransaction().isActive()) {
                second.getTransaction().rollback();
            }
            first.close();
            second.close();
        }
    }

    private SeedData seedSubscription() {
        Role role = new Role(RoleName.USER, "User");
        entityManager.persist(role);
        User user = User.register("concurrent@example.com", "hash", "Concurrent User", role);
        entityManager.persist(user);
        MembershipPlan plan = MembershipPlan.create("Monthly", PlanDuration.MONTHLY, Money.of(BigDecimal.valueOf(299), "INR"), "Monthly");
        entityManager.persist(plan);
        MembershipTier silver = seedTier("Silver", 1);
        MembershipTier gold = seedTier("Gold", 2);
        MembershipTier platinum = seedTier("Platinum", 3);
        Subscription subscription = Subscription.subscribe(user, plan, silver, Instant.now(), null);
        entityManager.persist(subscription);
        entityManager.flush();
        entityManager.clear();
        return new SeedData(subscription.getId(), gold.getId(), platinum.getId());
    }

    private MembershipTier seedTier(String name, int level) {
        MembershipTier tier = MembershipTier.create(name, level, name);
        entityManager.persist(tier);
        entityManager.flush();
        return tier;
    }

    @TestConfiguration
    @EnableJpaAuditing
    static class JpaAuditingConfig {
    }

    private record SeedData(UUID subscriptionId, UUID goldTierId, UUID platinumTierId) {
    }
}

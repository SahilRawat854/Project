package com.bikerental.repository;

import com.bikerental.model.PricingRule;
import com.bikerental.model.enums.PricingRuleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for PricingRule entity operations.
 */
@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    /**
     * Find all active pricing rules ordered by priority
     */
    @Query("SELECT pr FROM PricingRule pr WHERE pr.isActive = true " +
           "ORDER BY pr.priority ASC")
    List<PricingRule> findActiveRulesOrderedByPriority();

    /**
     * Find pricing rules by type
     */
    Page<PricingRule> findByType(PricingRuleType type, Pageable pageable);

    /**
     * Find active pricing rules
     */
    Page<PricingRule> findByIsActiveTrue(Pageable pageable);

    /**
     * Find pricing rules by creator
     */
    Page<PricingRule> findByCreatedById(Long createdBy, Pageable pageable);

    /**
     * Find active rules that apply to current time
     */
    @Query("SELECT pr FROM PricingRule pr WHERE pr.isActive = true " +
           "AND (pr.startTime IS NULL OR pr.startTime <= :now) " +
           "AND (pr.endTime IS NULL OR pr.endTime >= :now) " +
           "ORDER BY pr.priority ASC")
    List<PricingRule> findActiveRulesForTime(@Param("now") LocalDateTime now);

    /**
     * Find rules by name
     */
    List<PricingRule> findByNameContainingIgnoreCase(String name);

    /**
     * Find expired rules
     */
    @Query("SELECT pr FROM PricingRule pr WHERE pr.endTime IS NOT NULL AND pr.endTime < :now")
    List<PricingRule> findExpiredRules(@Param("now") LocalDateTime now);

    /**
     * Find rules that will start soon
     */
    @Query("SELECT pr FROM PricingRule pr WHERE pr.startTime IS NOT NULL " +
           "AND pr.startTime BETWEEN :now AND :futureTime AND pr.isActive = true")
    List<PricingRule> findRulesStartingSoon(@Param("now") LocalDateTime now, 
                                           @Param("futureTime") LocalDateTime futureTime);

    /**
     * Count active rules
     */
    long countByIsActiveTrue();

    /**
     * Count rules by type
     */
    long countByType(PricingRuleType type);

    /**
     * Find most used rules
     */
    @Query("SELECT pr FROM PricingRule pr WHERE pr.usageCount > 0 " +
           "ORDER BY pr.usageCount DESC")
    List<PricingRule> findMostUsedRules(Pageable pageable);
}

package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.PricingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {
    List<PricingRule> findByActiveTrue();

    @Query("SELECT pr FROM PricingRule pr WHERE pr.active = true " +
           "AND ((pr.dayOfWeek = :dayOfWeek AND pr.specificDate IS NULL) " +
           "OR pr.specificDate = :specificDate) " +
           "AND ((pr.startTime IS NULL AND pr.endTime IS NULL) " +
           "OR (pr.startTime <= :time AND pr.endTime >= :time))")
    List<PricingRule> findApplicableRules(@Param("dayOfWeek") DayOfWeek dayOfWeek,
                                            @Param("specificDate") LocalDate specificDate,
                                            @Param("time") LocalTime time);
}

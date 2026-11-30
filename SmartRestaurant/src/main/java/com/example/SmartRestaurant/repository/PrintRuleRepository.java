package com.example.SmartRestaurant.repository;

import com.example.SmartRestaurant.entity.PrintRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrintRuleRepository extends JpaRepository<PrintRuleEntity, Long> {
    boolean existsByName(String printRuleName);

    List<PrintRuleEntity> findAllByNameIn(List<String> printRuleNames);

    PrintRuleEntity findByName(String kitchenOrder);

}

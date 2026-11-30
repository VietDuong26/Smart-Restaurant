package com.example.SmartRestaurant.repository;

import com.example.SmartRestaurant.entity.PrinterAreaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrinterAreaRepository extends JpaRepository<PrinterAreaEntity, Long> {
    boolean existsByName(String printerAreaName);

    PrinterAreaEntity findByName(String kitchen);

}

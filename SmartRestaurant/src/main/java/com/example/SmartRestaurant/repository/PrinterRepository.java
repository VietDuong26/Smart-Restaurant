package com.example.SmartRestaurant.repository;

import com.example.SmartRestaurant.entity.PrinterAreaEntity;
import com.example.SmartRestaurant.entity.PrinterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrinterRepository extends JpaRepository<PrinterEntity, Long> {
    boolean existsBySystemNameAndHostDevice_Id(String systemName, Long id);

    List<PrinterEntity> findAllByHostDevice_IdAndArea(Long id, PrinterAreaEntity printerArea);

    List<PrinterEntity> findAllByHostDevice_Shop_Id(Long shopId);

}

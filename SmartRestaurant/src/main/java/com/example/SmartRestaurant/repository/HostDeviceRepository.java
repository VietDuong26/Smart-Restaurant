package com.example.SmartRestaurant.repository;

import com.example.SmartRestaurant.common.enums.HostDeviceStatus;
import com.example.SmartRestaurant.entity.HostDeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HostDeviceRepository extends JpaRepository<HostDeviceEntity, Long> {
    HostDeviceEntity findByShop_IdAndStatus(Long shopId, HostDeviceStatus status);

    HostDeviceEntity findByShop_Id(Long shopId);

}

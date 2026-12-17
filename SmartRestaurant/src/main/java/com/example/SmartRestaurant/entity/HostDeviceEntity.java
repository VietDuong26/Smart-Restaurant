package com.example.SmartRestaurant.entity;

import com.example.SmartRestaurant.common.enums.HostDeviceStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "tbl_host_device")
public class HostDeviceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private HostDeviceStatus status;

    @OneToMany(
            mappedBy = "hostDevice",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    private List<PrinterEntity> printers;


    @OneToOne
    @JoinColumn(name = "shop_id", nullable = false)
    private ShopEntity shop;


    @Column
    private String token;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

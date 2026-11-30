package com.example.SmartRestaurant.entity;

import com.example.SmartRestaurant.common.enums.ConnectionType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "tbl_printer")
public class PrinterEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    //usb
    private String systemName;

    //wifi-lan
    private String ipAddress;
    private Integer port;

    @ManyToOne
    @JoinColumn(name = "host_device_id")
    private HostDeviceEntity hostDevice;

    @Enumerated(EnumType.STRING)
    private ConnectionType type;

    @ManyToOne
    @JoinColumn(name = "printer_area_id")
    private PrinterAreaEntity area;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

}

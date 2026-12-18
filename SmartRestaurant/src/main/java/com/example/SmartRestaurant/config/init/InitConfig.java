package com.example.SmartRestaurant.config.init;


import com.example.SmartRestaurant.common.enums.AccountType;
import com.example.SmartRestaurant.common.enums.RoleStatus;
import com.example.SmartRestaurant.common.enums.UserStatus;
import com.example.SmartRestaurant.entity.*;
import com.example.SmartRestaurant.repository.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class InitConfig {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    UserRepository userRepository;
    PrinterAreaRepository printerAreaRepository;
    PrintRuleRepository printRuleRepository;
    PasswordEncoder passwordEncoder;

    List<String> permissions = List.of(
            //SHOP
            "PERM_SHOP_VIEW",
            "PERM_SHOP_ACTION",

            //AREA
            "PERM_AREA_VIEW",
            "PERM_AREA_ACTION",

            //TABLE
            "PERM_TABLE_VIEW",
            "PERM_TABLE_ACTION",

            //CATEGORY
            "PERM_CATEGORY_VIEW",
            "PERM_CATEGORY_ACTION",

            //PRODUCT
            "PERM_PRODUCT_VIEW",
            "PERM_PRODUCT_ACTION",

            //RECIPE
            "PERM_RECIPE_INGREDIENT_VIEW",
            "PERM_RECIPE_INGREDIENT_ACTION",

            //INGREDIENT
            "PERM_INGREDIENT_VIEW",
            "PERM_INGREDIENT_ACTION",

            //EMPLOYMENT
            "PERM_EMPLOYMENT_VIEW",
            "PERM_EMPLOYMENT_ACTION",

            //INVENTORY
            "PERM_INVENTORY_VIEW",
            "PERM_INVENTORY_ACTION",

            //SHIFT
            "PERM_SHIFT_VIEW",
            "PERM_SHIFT_ACTION",

            //WORK_SCHEDULE
            "PERM_WORK_SCHEDULE_VIEW",
            "PERM_WORK_SCHEDULE_ACTION",
            "PERM_WORK_SCHEDULE_EXPLAIN",
            "PERM_WORK_SCHEDULE_ATTENDANCE_VIEW",

            //ORDER
            "PERM_ORDER_VIEW",
            "PERM_ORDER_ACTION",
            "PERM_ORDER_PAYMENT",
            "PERM_ORDER_PRINT",
            "PERM_ORDER_TABLE_ACTION",

            //HOST-DEVICE
            "PERM_HOST_DEVICE_ACTION",

            //ATTENDANCE
            "PERM_CHECK_ATTENDANCE",

            //PRINTER
            "PERM_PRINTER_VIEW",
            "PERM_PRINTER_ACTION",
            "PERM_PRINTER_TEST_PRINT",

            //DASHBOARD
            "PERM_DASHBOARD_OVERVIEW",
            //XGBOOST
            "PERM_TOTAL_CONSUMPTION_PREDICT"
    );
    List<String> roles = List.of(
            "ROLE_ADMIN"
            , "ROLE_OWNER"
    );
    List<String> printerAreas = List.of("KITCHEN", "BAR");
    List<String> printRulesOfKitchen = List.of("KITCHEN_ORDER", "VOID_ITEM");
    List<String> printRulesOfBar = List.of("PROVISIONAL_BILL", "RECEIPT");

    @Bean
    CommandLineRunner init(@Value("${admin.email}") String adminEmail,
                           @Value("${admin.password}") String adminPassword) {
        return args -> {
            try {
                initRoleAndPermission();
                initPrinterAreaAndPrintRule();
                initAdmin(adminEmail, adminPassword);
            } catch (Exception e) {
                log.error("Init role data failed: " + e.getMessage());
            }
            log.info("Init data finished");
        };
    }

    private void initRoleAndPermission() {
        //mặc định 2 role admin và owner
        //mặc định các permissions như trên
        //kiểm tra mỗi lần có role hoặc permission bị xóa

        for (String permissionName : permissions
        ) {
            if (!permissionRepository.existsByName(permissionName)) {
                PermissionEntity permission = new PermissionEntity();
                permission.setName(permissionName);
                permissionRepository.save(permission);
            }
        }
        List<PermissionEntity> permissionList = permissionRepository.findAll();
        for (String roleName : roles
        ) {
            RoleEntity role = roleRepository.findByName(roleName);
            if (role == null) {
                role = new RoleEntity();
                role.setName(roleName);
                role.setStatus(RoleStatus.ACTIVE);
            }
            // Gán tất cả permission cho admin và owner
            role.setPermissions(new HashSet<>(permissionList));
            roleRepository.save(role);
        }
    }

    private void initPrinterAreaAndPrintRule() {
        for (String printRuleName : printRulesOfKitchen) {
            if (!printRuleRepository.existsByName(printRuleName)) {
                PrintRuleEntity printRule = new PrintRuleEntity();
                printRule.setName(printRuleName);
                printRuleRepository.save(printRule);
            }
        }

        for (String printRuleName : printRulesOfBar) {
            if (!printRuleRepository.existsByName(printRuleName)) {
                PrintRuleEntity printRule = new PrintRuleEntity();
                printRule.setName(printRuleName);
                printRuleRepository.save(printRule);
            }
        }

        List<PrintRuleEntity> printRuleEntitiesOfKitchen = printRuleRepository.findAllByNameIn(printRulesOfKitchen);
        List<PrintRuleEntity> printRuleEntitiesOfBar = printRuleRepository.findAllByNameIn(printRulesOfBar);
        for (String printerAreaName : printerAreas) {
            if (!printerAreaRepository.existsByName(printerAreaName)) {
                PrinterAreaEntity printerArea = new PrinterAreaEntity();
                printerArea.setName(printerAreaName);
                PrinterAreaEntity savedPrinterAreaEntity = printerAreaRepository.save(printerArea);
                switch (printerAreaName) {
                    case "KITCHEN" -> {
                        for (PrintRuleEntity printRule : printRuleEntitiesOfKitchen) {
                            printRule.setPrinterArea(savedPrinterAreaEntity);
                        }
                        printRuleRepository.saveAll(printRuleEntitiesOfKitchen);
                    }
                    case "BAR" -> {
                        for (PrintRuleEntity printRule : printRuleEntitiesOfBar) {
                            printRule.setPrinterArea(savedPrinterAreaEntity);
                        }
                        printRuleRepository.saveAll(printRuleEntitiesOfBar);
                    }
                }

            }
            PrinterAreaEntity printerArea = printerAreaRepository.findByName(printerAreaName);
            switch (printerAreaName) {
                case "KITCHEN" -> {
                    for (PrintRuleEntity printRule : printRuleEntitiesOfKitchen) {
                        printRule.setPrinterArea(printerArea);
                    }
                    printRuleRepository.saveAll(printRuleEntitiesOfKitchen);
                }
                case "BAR" -> {
                    for (PrintRuleEntity printRule : printRuleEntitiesOfBar) {
                        printRule.setPrinterArea(printerArea);
                    }
                    printRuleRepository.saveAll(printRuleEntitiesOfBar);
                }
            }
        }
    }

    private void initAdmin(String adminEmail
            , String adminPassword) {
        if (userRepository.findByEmail(adminEmail) == null) {
            UserEntity admin = new UserEntity();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setName("ADMIN");
            admin.setStatus(UserStatus.ACTIVE);
            admin.setType(AccountType.ADMIN);
            admin.setRoles(new HashSet<>(List.of(roleRepository.findByName("ROLE_ADMIN"))));
            userRepository.save(admin);
        }
    }

}

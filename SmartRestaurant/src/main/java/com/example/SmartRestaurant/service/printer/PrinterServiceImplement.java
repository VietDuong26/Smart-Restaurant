package com.example.SmartRestaurant.service.printer;

import com.example.SmartRestaurant.common.enums.HostCommand;
import com.example.SmartRestaurant.common.enums.HostDeviceStatus;
import com.example.SmartRestaurant.dto.request.MessageRequest;
import com.example.SmartRestaurant.dto.request.PrinterRequest;
import com.example.SmartRestaurant.dto.response.PrinterResponse;
import com.example.SmartRestaurant.entity.*;
import com.example.SmartRestaurant.exception.NotFoundException;
import com.example.SmartRestaurant.exception.ValidateException;
import com.example.SmartRestaurant.mapper.PrinterMapper;
import com.example.SmartRestaurant.repository.*;
import com.example.SmartRestaurant.service.authorization.AuthorizationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.SmartRestaurant.validator.PrinterValidator.validateRequest;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PrinterServiceImplement implements PrinterService {
    PrinterRepository repository;
    ShopRepository shopRepository;
    AuthorizationService authorizationService;
    PrinterMapper mapper;
    HostDeviceRepository hostDeviceRepository;
    SimpMessagingTemplate template;
    PrinterAreaRepository printerAreaRepository;
    PrintRuleRepository printRuleRepository;

    @Override
    public PrinterResponse create(PrinterRequest request, Long shopId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_PRINTER_ACTION");
        validateRequest(request);
        HostDeviceEntity hostDevice = hostDeviceRepository.findByShop_IdAndStatus(shopId, HostDeviceStatus.READY);
        if (hostDevice == null) {
            throw new ValidateException("Shop chưa đăng ký máy chủ");
        }
        boolean findPrinterByNameAndHostId = repository.existsBySystemNameAndHostDevice_Id(request.getSystemName()
                , hostDevice.getId());
        if (findPrinterByNameAndHostId) {
            throw new ValidateException("Tên máy in đã được đăng ký");
        }
        PrinterAreaEntity printerArea = printerAreaRepository.findById(request.getPrinterAreaId())
                .orElseThrow(() -> new NotFoundException("Khu vực máy in"));
        PrinterEntity printer = mapper.toEntity(request);
        printer.setHostDevice(hostDevice);
        printer.setArea(printerArea);
        return mapper.toResponse(repository.save(printer));
    }

    @Override
    public String getAllSystemNameByShopId(Long shopId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_PRINTER_ACTION");
        HostDeviceEntity hostDevice = hostDeviceRepository.findByShop_IdAndStatus(shopId,HostDeviceStatus.READY);
        if (hostDevice == null) {
            throw new ValidateException("Shop chưa đăng ký máy chủ");
        }
        String messageId = HostCommand.GET_PRINTERS + "_" + LocalDateTime.now();
        template.convertAndSend("/host/" + hostDevice.getId(),
                new MessageRequest<>(
                        messageId,
                        HostCommand.GET_PRINTERS,
                        null));
        return messageId;
    }

    @Override
    public void deleteById(Long id) {
        PrinterEntity printer = repository.findById(id).orElseThrow(() -> new NotFoundException("Máy in"));
        authorizationService.checkOwnerOrPermissionInShop(printer.getHostDevice().getShop(),
                "PERM_PRINTER_ACTION");
        repository.deleteById(id);
    }

    @Override
    public String testPrint(Long printerId, Long printRuleId) {
        PrinterEntity printer = repository.findById(printerId)
                .orElseThrow(() -> new NotFoundException("Máy in"));
        HostDeviceEntity hostDevice = printer.getHostDevice();
        if (hostDevice == null) {
            throw new ValidateException("Shop chưa đăng ký máy chủ");
        }
        authorizationService.checkOwnerOrPermissionInShop(printer.getHostDevice().getShop(),
                "PERM_PRINTER_TEST_PRINT");
        PrintRuleEntity rule = printRuleRepository.findById(printRuleId)
                .orElseThrow(() -> new NotFoundException("Quy tắc in"));
        if(!rule.getPrinterArea().getId().equals(printer.getArea().getId())){
            throw new ValidateException("Máy in không hỗ trợ chức năng này");
        }
        String messageId = HostCommand.TEST_PRINT + "_" + LocalDateTime.now();
        template.convertAndSend("/host/" + hostDevice.getId(),
                new MessageRequest<>(
                        messageId,
                        HostCommand.TEST_PRINT,
                        mapper.toResponseWithRule(printer, rule.getName())));
        return messageId;
    }

    @Override
    public List<PrinterResponse> getAllByShopId(Long shopId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_PRINTER_VIEW");
        return repository.findAllByHostDevice_Shop_Id(shopId)
                .stream()
                .map(x->mapper.toResponse(x))
                .collect(Collectors.toList());
    }
}

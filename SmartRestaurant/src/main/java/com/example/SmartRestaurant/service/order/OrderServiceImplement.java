package com.example.SmartRestaurant.service.order;

import com.example.SmartRestaurant.common.enums.*;
import com.example.SmartRestaurant.dto.request.OrderItemDeleteRequest;
import com.example.SmartRestaurant.dto.request.OrderRequest;
import com.example.SmartRestaurant.dto.request.PrintJobRequest;
import com.example.SmartRestaurant.dto.response.OrderItemResponse;
import com.example.SmartRestaurant.dto.response.OrderResponse;
import com.example.SmartRestaurant.entity.*;
import com.example.SmartRestaurant.exception.InvalidStatusException;
import com.example.SmartRestaurant.exception.NotFoundException;
import com.example.SmartRestaurant.exception.ValidateException;
import com.example.SmartRestaurant.mapper.OrderMapper;
import com.example.SmartRestaurant.repository.*;
import com.example.SmartRestaurant.security.CurrentUserProvider;
import com.example.SmartRestaurant.service.authorization.AuthorizationService;
import com.example.SmartRestaurant.service.inventorydocument.InventoryDocumentService;
import com.example.SmartRestaurant.service.orderitem.OrderItemService;
import com.example.SmartRestaurant.service.printjob.PrintJobService;
import com.example.SmartRestaurant.util.PrintJobUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.SmartRestaurant.validator.OrderValidator.validateOrderItemDeleteRequest;
import static com.example.SmartRestaurant.validator.OrderValidator.validateOrderRequest;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Transactional
public class OrderServiceImplement implements OrderService {
    OrderRepository repository;

    AuthorizationService authorizationService;

    ShopRepository shopRepository;

    TableRepository tableRepository;

    OrderItemService orderItemService;

    OrderMapper mapper;

    CurrentUserProvider currentUserProvider;

    PrintJobService printJobService;

    HostDeviceRepository hostDeviceRepository;

    PrinterRepository printerRepository;

    InventoryDocumentService inventoryDocumentService;
    PrinterAreaRepository printerAreaRepository;
    PrintRuleRepository printRuleRepository;


    @Override
    public OrderResponse create(OrderRequest request, Long shopId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_CREATE");
        validateOrderRequest(request);
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!table.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (table.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (table.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        //kiểm tra xem có order nào thuộc bàn này tại điểm tạo không
        List<OrderEntity> orderIsPendingInTable = repository.findAllByTableIdAndOrderStatus(
                request.getTableId(),
                OrderStatus.PENDING);
        OrderEntity order;
        if (orderIsPendingInTable.isEmpty()) {
            order = new OrderEntity();
            order.setTable(table);
            order.setOrderStatus(OrderStatus.PENDING);
            order.setPaymentStatus(PaymentStatus.PENDING);
            order = repository.save(order);

        } else if (orderIsPendingInTable.size() == 1) {
            order = orderIsPendingInTable.get(0);
        } else {
            throw new ValidateException("Bàn có nhiều đơn hàng cùng lúc");
        }
        //set orderId cho các item và lưu các item
        List<OrderItemResponse> itemResponses = orderItemService.createAll(order,
                request.getItemRequests(),
                currentUserProvider.getCurrentUser().getUser());
        OrderResponse orderResponse = mapper.toResponse(order);
        orderResponse.setItemResponses(itemResponses);
        table.setOrderStatus(TableOrderStatus.OCCUPIED);
        tableRepository.save(table);
        // tạo printjobrequest
        PrintJobRequest printJobRequest = new PrintJobRequest();
        printJobRequest.setContentData(PrintJobUtil.generateKitchenOrderContentData(
                "KITCHEN_ORDER",
                table.getName(),
                table.getArea().getName(),
                currentUserProvider.getCurrentUsername(),
                String.valueOf(order.getCreatedAt()),
                itemResponses,
                itemResponses.stream().mapToInt(OrderItemResponse::getQuantity).sum()
        ));
        createPrintJobRequest(shopId, "KITCHEN", "KITCHEN_ORDER", printJobRequest);
        return orderResponse;
    }

    @Override
    public void deleteAll(Long shopId, OrderItemDeleteRequest request) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_ITEM_DELETE");
        validateOrderItemDeleteRequest(request);
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!table.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (table.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (table.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        //kiểm tra xem có order nào thuộc bàn này tại điểm tạo không
        List<OrderEntity> orderIsPendingInTable = repository.findAllByTableIdAndOrderStatus(
                request.getTableId(),
                OrderStatus.PENDING);
        OrderEntity order;
        if (orderIsPendingInTable.isEmpty()) {
            throw new ValidateException("Hiện tại không có đơn hàng nào trong bàn");
        }
        if (orderIsPendingInTable.size() > 1) {
            throw new ValidateException("Bàn có nhiều đơn hàng cùng lúc");
        }
        order = orderIsPendingInTable.get(0);
        List<OrderItemResponse> itemResponses = orderItemService.deleteAll(order, request.getOrderItemIds());
        // tạo printjobrequest
        PrintJobRequest printJobRequest = new PrintJobRequest();
        printJobRequest.setContentData(PrintJobUtil.generateKitchenOrderContentData(
                "VOID_ITEM",
                table.getName(),
                table.getArea().getName(),
                currentUserProvider.getCurrentUsername(),
                String.valueOf(order.getCreatedAt()),
                itemResponses,
                itemResponses.stream().mapToInt(OrderItemResponse::getQuantity).sum()
        ));
        createPrintJobRequest(shopId, "KITCHEN", "VOID_ITEM", printJobRequest);


    }

    @Override
    public OrderResponse createByQR(OrderRequest request) {
        validateOrderRequest(request);
        TableEntity table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (table.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (table.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        //kiểm tra xem có order nào thuộc bàn này tại điểm tạo không
        List<OrderEntity> orderIsPendingInTable = repository.findAllByTableIdAndOrderStatus(
                request.getTableId(),
                OrderStatus.PENDING);
        OrderEntity order;
        if (orderIsPendingInTable.isEmpty()) {
            order = new OrderEntity();
            order.setTable(table);
            order.setOrderStatus(OrderStatus.PENDING);
            order.setPaymentStatus(PaymentStatus.PENDING);
            order = repository.save(order);

        } else if (orderIsPendingInTable.size() == 1) {
            order = orderIsPendingInTable.get(0);
        } else {
            throw new ValidateException("Bàn có nhiều đơn hàng cùng lúc");
        }
        //set orderId cho các item và lưu các item
        List<OrderItemResponse> itemResponses = orderItemService.createAll(order,
                request.getItemRequests(),
                null);
        OrderResponse orderResponse = mapper.toResponse(order);
        orderResponse.setItemResponses(itemResponses);
        table.setOrderStatus(TableOrderStatus.OCCUPIED);
        tableRepository.save(table);
        // tạo printjobrequest
        PrintJobRequest printJobRequest = new PrintJobRequest();
        printJobRequest.setContentData(PrintJobUtil.generateKitchenOrderContentData(
                "KITCHEN_ORDER",
                table.getName(),
                table.getArea().getName(),
                currentUserProvider.getCurrentUsername(),
                String.valueOf(order.getCreatedAt()),
                itemResponses,
                itemResponses.stream().mapToInt(OrderItemResponse::getQuantity).sum()
        ));
        createPrintJobRequest(table.getArea().getShop().getId(), "KITCHEN", "KITCHEN_ORDER", printJobRequest);
        return orderResponse;
    }

    @Override
    public List<OrderResponse> getAllByShopIdAndDate(Long shopId, LocalDate date) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_VIEW");
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        List<OrderEntity> orders = repository.findAllByTable_Area_Shop_IdAndCreatedAtGreaterThanEqualAndCreatedAtBefore(
                shopId, start, end);
        return orders.stream().map(x -> {
            OrderResponse response = mapper.toResponse(x);
            response.setTotalPrice(orderItemService.getTotalPriceByOrderId(x.getId()));
            response.setItemResponses(orderItemService.getAllByOrderId(x.getId(), null));
            return response;
        }).collect(Collectors.toList());
    }

    @Override
    public void mergeOrderTable(Long shopId, Long fromId, Long toId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_TABLE_MERGE");
        if (fromId.equals(toId)) {
            throw new ValidateException("Id bàn nguồn và bàn mục tiêu không được trùng nhau");
        }
        TableEntity fromTable = tableRepository.findById(fromId)
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!fromTable.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (fromTable.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (fromTable.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        TableEntity toTable = tableRepository.findById(toId)
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!toTable.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (toTable.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (toTable.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        //rule sẽ là nếu bàn source/target không có đơn hàng pending thì không cho merge
        List<OrderEntity> orderIsPendingInFromTable = repository.findAllByTableIdAndOrderStatus(
                fromId,
                OrderStatus.PENDING);
        if (orderIsPendingInFromTable.isEmpty()) {
            throw new ValidateException("Bàn nguồn không có đơn hàng để gộp");
        }
        if (orderIsPendingInFromTable.size() > 1) {
            throw new ValidateException("Bàn nguồn có nhiều đơn hàng cùng lúc");
        }

        OrderEntity fromOrder = orderIsPendingInFromTable.get(0);
        List<OrderEntity> orderIsPendingInToTable = repository.findAllByTableIdAndOrderStatus(
                toId,
                OrderStatus.PENDING);
        if (orderIsPendingInToTable.isEmpty()) {
            throw new ValidateException("Bàn mục tiêu không có đơn hàng để gộp");
        }
        if (orderIsPendingInToTable.size() > 1) {
            throw new ValidateException("Bàn mục tiêu có nhiều đơn hàng cùng lúc");
        }
        OrderEntity toOrder = orderIsPendingInToTable.get(0);
        orderItemService.mergeOrder(fromOrder, toOrder);
        fromOrder.setOrderStatus(OrderStatus.MERGED);
        fromTable.setOrderStatus(TableOrderStatus.EMPTY);
        tableRepository.save(fromTable);
    }

    @Override
    public void moveOrderTable(Long shopId, Long fromId, Long toId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_TABLE_MOVE");
        if (fromId.equals(toId)) {
            throw new ValidateException("Id bàn nguồn và bàn mục tiêu không được trùng nhau");
        }
        TableEntity fromTable = tableRepository.findById(fromId)
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!fromTable.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (fromTable.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (fromTable.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        TableEntity toTable = tableRepository.findById(toId)
                .orElseThrow(() -> new NotFoundException("Bàn"));
        if (!toTable.getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Bàn không thuộc cửa hàng");
        }
        if (toTable.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (toTable.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        //rule sẽ là nếu bàn target không có đơn hàng pending và bàn source phải có order pending thì mới cho move
        List<OrderEntity> orderIsPendingInFromTable = repository.findAllByTableIdAndOrderStatus(
                fromId,
                OrderStatus.PENDING);
        if (orderIsPendingInFromTable.isEmpty()) {
            throw new ValidateException("Bàn nguồn không có đơn hàng để di chuyển");
        }
        if (orderIsPendingInFromTable.size() > 1) {
            throw new ValidateException("Bàn nguồn có nhiều đơn hàng cùng lúc");
        }

        OrderEntity fromOrder = orderIsPendingInFromTable.get(0);
        List<OrderEntity> orderIsPendingInToTable = repository.findAllByTableIdAndOrderStatus(
                toId,
                OrderStatus.PENDING);
        if (!orderIsPendingInToTable.isEmpty()) {
            throw new ValidateException("Bàn mục tiêu đã có người");
        }
        fromOrder.setTable(toTable);
        fromTable.setOrderStatus(TableOrderStatus.EMPTY);
        toTable.setOrderStatus(TableOrderStatus.OCCUPIED);
    }

    @Override
    public OrderResponse pay(Long shopId, Long orderId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_PAYMENT");
        OrderEntity order = repository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Đơn hàng"));
        if (!order.getTable().getArea().getShop().getId().equals(shopId)) {
            throw new ValidateException("Đơn hàng không thuộc cửa hàng");
        }
        if (!order.getOrderStatus().equals(OrderStatus.PENDING)) {
            throw new InvalidStatusException("đơn hàng");
        }
        BigDecimal totalPrice = orderItemService.getTotalPriceByOrderId(orderId);
        order.setOrderStatus(OrderStatus.PAID);
        order.setPaymentStatus(PaymentStatus.COMPLETED);
        order.setPaidAt(LocalDateTime.now());
        order.getTable().setOrderStatus(TableOrderStatus.EMPTY);
        order.setPaymentMethod(PaymentMethod.CASH);
        //thực hiện trừ kho
        inventoryDocumentService.deductStockByOrderId(orderId);
        OrderResponse orderResponse = mapper.toResponse(order);
        orderResponse.setTotalPrice(totalPrice);
        orderResponse.setItemResponses(orderItemService.getAllByOrderId(order.getId(), OrderItemStatus.ACTIVE));
        // tạo printjobrequest
        PrintJobRequest printJobRequest = new PrintJobRequest();
        printJobRequest.setContentData(PrintJobUtil.generateReceiptContentData(
                "RECEIPT",
                shop.getName(),
                shop.getPhoneNumber(),
                shop.getAddress(),
                orderId,
                order.getTable().getName(),
                order.getTable().getArea().getName(),
                order.getCreatedAt(),
                orderResponse.getItemResponses().stream().mapToInt(OrderItemResponse::getQuantity).sum(),
                totalPrice,
                String.valueOf(order.getPaymentMethod()),
                orderResponse.getItemResponses()
        ));
        createPrintJobRequest(shopId, "BAR", "RECEIPT", printJobRequest);
        return orderResponse;
    }

    @Override
    public OrderResponse getByTableId(Long tableId) {
        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new NotFoundException("Bàn"));
        authorizationService.checkOwnerOrPermissionInShop(table.getArea().getShop(), "PERM_ORDER_VIEW");
        if (table.getArea().getStatus().equals(AreaStatus.INACTIVE)) {
            throw new InvalidStatusException("khu vực");
        }
        if (table.getStatus().equals(TableStatus.INACTIVE)) {
            throw new InvalidStatusException("bàn");
        }
        List<OrderEntity> orderIsPendingInTable = repository.findAllByTableIdAndOrderStatus(tableId,
                OrderStatus.PENDING);
        if (orderIsPendingInTable.isEmpty()) {
            throw new ValidateException("Bàn đang trống");
        }
        if (orderIsPendingInTable.size() > 1) {
            throw new ValidateException("Bàn có nhiều đơn hàng cùng lúc");
        }
        OrderEntity order = orderIsPendingInTable.get(0);
        OrderResponse response = mapper.toResponse(order);
        response.setTotalPrice(orderItemService.getTotalPriceByOrderId(order.getId()));
        response.setItemResponses(orderItemService.getAllByOrderId(order.getId(), null));
        return response;
    }

    @Override
    public void print(Long shopId, Long orderId, Long printRuleId) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_ORDER_PRINT");
        OrderEntity order = repository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Đơn hàng"));
        BigDecimal totalPrice = orderItemService.getTotalPriceByOrderId(orderId);
        OrderResponse orderResponse = mapper.toResponse(order);
        orderResponse.setTotalPrice(totalPrice);
        orderResponse.setItemResponses(orderItemService.getAllByOrderId(order.getId(), OrderItemStatus.ACTIVE));
        PrintRuleEntity rule = printRuleRepository.findById(printRuleId)
                .orElseThrow(() -> new NotFoundException("Quy tắc in"));
        PrintJobRequest printJobRequest = new PrintJobRequest();
        switch (rule.getName()) {
            case "KITCHEN_ORDER" -> {
                List<OrderItemResponse> itemResponses=orderItemService.getAllByOrderId(order.getId(),
                        OrderItemStatus.ACTIVE);
                printJobRequest.setContentData(PrintJobUtil.generateKitchenOrderContentData(
                        "KITCHEN_ORDER",
                        order.getTable().getName(),
                        order.getTable().getArea().getName(),
                        currentUserProvider.getCurrentUsername(),
                        String.valueOf(order.getCreatedAt()),
                        itemResponses,
                        itemResponses.stream().mapToInt(OrderItemResponse::getQuantity).sum()
                ));
            }
            case "VOID_ITEM" -> {
                List<OrderItemResponse> itemResponses=orderItemService.getAllByOrderId(order.getId(),
                        OrderItemStatus.INACTIVE);
                printJobRequest.setContentData(PrintJobUtil.generateKitchenOrderContentData(
                        "VOID_ITEM",
                        order.getTable().getName(),
                        order.getTable().getArea().getName(),
                        currentUserProvider.getCurrentUsername(),
                        String.valueOf(order.getCreatedAt()),
                        itemResponses,
                        itemResponses.stream().mapToInt(OrderItemResponse::getQuantity).sum()
                ));
            }
            case "PROVISIONAL_BILL" -> {
                printJobRequest.setContentData(PrintJobUtil.generateReceiptContentData(
                        "PROVISIONAL_BILL",
                        shop.getName(),
                        shop.getPhoneNumber(),
                        shop.getAddress(),
                        orderId,
                        order.getTable().getName(),
                        order.getTable().getArea().getName(),
                        order.getCreatedAt(),
                        orderResponse.getItemResponses().stream().mapToInt(OrderItemResponse::getQuantity).sum(),
                        totalPrice,
                        null,
                        orderResponse.getItemResponses()
                ));
            }
            case "RECEIPT" -> {
                printJobRequest.setContentData(PrintJobUtil.generateReceiptContentData(
                        "RECEIPT",
                        shop.getName(),
                        shop.getPhoneNumber(),
                        shop.getAddress(),
                        orderId,
                        order.getTable().getName(),
                        order.getTable().getArea().getName(),
                        order.getCreatedAt(),
                        orderResponse.getItemResponses().stream().mapToInt(OrderItemResponse::getQuantity).sum(),
                        totalPrice,
                        String.valueOf(order.getPaymentMethod()==null
                                ?"Chưa thanh toán"
                                :order.getPaymentMethod()),
                        orderResponse.getItemResponses()
                ));
            }
        }
        createPrintJobRequest(shopId,rule.getPrinterArea().getName(),rule.getName(),printJobRequest);
    }


    private void createPrintJobRequest(
            Long shopId,
            String printerAreaName,
            String printRuleName,
            PrintJobRequest request
    ) {
        // Lấy host device
        HostDeviceEntity hostDevice = hostDeviceRepository.findByShop_IdAndStatus(shopId,HostDeviceStatus.READY);

        if (hostDevice == null) {
            throw new ValidateException("Shop chưa đăng ký máy chủ");
        }

        // Lấy printer area
        PrinterAreaEntity printerArea =
                printerAreaRepository.findByName(printerAreaName);

        if (printerArea == null) {
            throw new NotFoundException("Khu vực máy in");
        }

        // Lấy print rule
        PrintRuleEntity printRule =
                printRuleRepository.findByName(printRuleName);

        if (printRule == null) {
            throw new NotFoundException("Quy tắc in");
        }

        // Lấy danh sách máy in thuộc area
        List<PrinterEntity> printers =
                printerRepository.findAllByHostDevice_IdAndArea(
                        hostDevice.getId(),
                        printerArea
                );

        if (printers.isEmpty()) {
            throw new ValidateException("Shop chưa có máy in thuộc khu vực " + printerAreaName);
        }

        // Tạo PrintJob cho từng máy in
        for (PrinterEntity printer : printers) {
            request.setHostDevice(hostDevice);
            request.setType(printRule);
            request.setPrinter(printer);
            printJobService.create(request);
        }
    }
}

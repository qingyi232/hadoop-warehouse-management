package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.Result;
import com.warehouse.dto.InboundOrderDTO;
import com.warehouse.entity.InboundOrder;
import com.warehouse.entity.InboundOrderItem;
import com.warehouse.entity.Location;
import com.warehouse.service.InboundService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inbound")
@RequiredArgsConstructor
public class InboundController {

    private final InboundService inboundService;

    @PostMapping
    public Result<InboundOrder> createOrder(@Valid @RequestBody InboundOrderDTO dto, Authentication auth) {
        return Result.success(inboundService.createOrder(dto, auth.getName()));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approveOrder(@PathVariable Long id) {
        inboundService.approveOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/receive")
    public Result<Void> receiveGoods(@PathVariable Long id,
                                     @RequestBody List<InboundOrderDTO.InboundItemDTO> items) {
        inboundService.receiveGoods(id, items);
        return Result.success();
    }

    @PutMapping("/{id}/shelf")
    public Result<Void> putOnShelf(@PathVariable Long id) {
        inboundService.putOnShelf(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<InboundOrder>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {
        return Result.success(inboundService.listOrders(page, size, status, orderNo));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("order", inboundService.getOrderDetail(id));
        detail.put("items", inboundService.getOrderItems(id));
        return Result.success(detail);
    }

    @GetMapping("/locations/recommend")
    public Result<List<Location>> recommendLocations(
            @RequestParam Long warehouseId,
            @RequestParam(defaultValue = "5") int limit) {
        return Result.success(inboundService.recommendLocations(warehouseId, limit));
    }
}

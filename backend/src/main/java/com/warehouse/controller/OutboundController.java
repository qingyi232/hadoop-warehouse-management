package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.Result;
import com.warehouse.dto.OutboundOrderDTO;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.entity.OutboundOrderItem;
import com.warehouse.service.OutboundService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outbound")
@RequiredArgsConstructor
public class OutboundController {

    private final OutboundService outboundService;

    @PostMapping
    public Result<OutboundOrder> createOrder(@Valid @RequestBody OutboundOrderDTO dto, Authentication auth) {
        return Result.success(outboundService.createOrder(dto, auth.getName()));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approveOrder(@PathVariable Long id) {
        outboundService.approveOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/pick")
    public Result<Void> pickGoods(@PathVariable Long id,
                                  @RequestParam Long itemId,
                                  @RequestParam Integer quantity,
                                  @RequestParam(required = false) String barcode) {
        outboundService.pickGoods(id, itemId, quantity, barcode);
        return Result.success();
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> confirmOutbound(@PathVariable Long id) {
        outboundService.confirmOutbound(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<OutboundOrder>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {
        return Result.success(outboundService.listOrders(page, size, status, orderNo));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("order", outboundService.getOrderDetail(id));
        detail.put("items", outboundService.getOrderItems(id));
        return Result.success(detail);
    }
}

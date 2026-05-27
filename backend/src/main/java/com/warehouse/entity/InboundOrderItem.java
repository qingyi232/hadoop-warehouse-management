package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_inbound_order_item")
public class InboundOrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long productId;
    private String batchNo;
    private Integer expectedQuantity;  // 预期数量
    private Integer actualQuantity;    // 实际到货数量
    private BigDecimal unitPrice;
    private Long locationId;           // 上架库位
    private Integer status;            // 0-待收货 1-已收货 2-已上架 3-异常
    private LocalDateTime productionDate;
    private LocalDateTime expirationDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

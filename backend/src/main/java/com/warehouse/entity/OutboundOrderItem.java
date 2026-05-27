package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_outbound_order_item")
public class OutboundOrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long productId;
    private Long inventoryId;
    private String batchNo;
    private Integer requiredQuantity;  // 需求数量
    private Integer pickedQuantity;    // 拣货数量
    private BigDecimal unitPrice;
    private Long locationId;
    private Integer status;            // 0-待拣货 1-已拣货 2-已校验 3-异常
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

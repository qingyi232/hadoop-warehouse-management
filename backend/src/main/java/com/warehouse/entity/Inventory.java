package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warehouseId;
    private Long locationId;
    private Long productId;
    private String batchNo;
    private Integer quantity;
    private Integer lockedQuantity; // 锁定数量（待出库）
    private BigDecimal unitPrice;
    private LocalDateTime productionDate;
    private LocalDateTime expirationDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}

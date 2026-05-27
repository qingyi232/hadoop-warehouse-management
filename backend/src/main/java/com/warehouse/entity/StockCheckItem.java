package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_stock_check_item")
public class StockCheckItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long checkId;
    private Long productId;
    private Long locationId;
    private Long inventoryId;
    private String batchNo;
    private Integer systemQuantity;   // 系统库存数量
    private Integer actualQuantity;   // 实盘数量
    private Integer diffQuantity;     // 差异数量
    private String diffReason;        // 差异原因
    private Integer status;           // 0-待盘 1-已盘 2-有差异 3-已处理
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

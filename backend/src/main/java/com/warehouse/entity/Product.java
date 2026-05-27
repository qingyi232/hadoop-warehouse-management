package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wms_product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String skuCode;
    private String skuName;
    private String category;
    private String unit;
    private BigDecimal price;
    private String barcode;
    private String specification;
    private String supplier;
    private Integer safetyStock;   // 安全库存
    private Integer status;        // 0-停用 1-启用
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}

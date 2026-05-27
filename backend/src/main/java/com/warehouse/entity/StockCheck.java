package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_stock_check")
public class StockCheck {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String checkNo;
    private Long warehouseId;
    private String checkType;        // FULL-全盘 ZONE-区域盘 PRODUCT-商品盘
    private String targetZone;       // 盘点区域（区域盘时使用）
    private Integer status;          // 0-待盘点 1-盘点中 2-已完成 3-已审核
    private String operator;
    private Integer totalItems;      // 盘点总项数
    private Integer diffItems;       // 差异项数
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}

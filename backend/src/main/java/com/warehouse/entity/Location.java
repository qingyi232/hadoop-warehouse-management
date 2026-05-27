package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wms_location")
public class Location {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warehouseId;
    private String locationCode;
    private String zoneName;       // 区域名称（A区、B区、C区 - ABC分类法）
    private String zoneType;       // A-高频 B-中频 C-低频
    private Integer shelfNo;       // 货架号
    private Integer layerNo;       // 层号
    private Integer positionNo;    // 位号
    private Double capacity;       // 容量
    private Double usedCapacity;   // 已用容量
    private Integer status;        // 0-停用 1-空闲 2-占用 3-满载
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}

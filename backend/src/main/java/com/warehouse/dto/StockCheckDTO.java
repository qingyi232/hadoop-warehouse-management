package com.warehouse.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class StockCheckDTO {
    @NotNull(message = "仓库不能为空")
    private Long warehouseId;
    @NotNull(message = "盘点类型不能为空")
    private String checkType; // FULL, ZONE, PRODUCT
    private String targetZone;
    private Long productId;
    private String remark;
}

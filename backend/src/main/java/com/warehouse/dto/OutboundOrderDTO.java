package com.warehouse.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OutboundOrderDTO {
    private String salesOrderNo;
    @NotNull(message = "仓库不能为空")
    private Long warehouseId;
    private String customer;
    private String remark;
    private List<OutboundItemDTO> items;

    @Data
    public static class OutboundItemDTO {
        @NotNull(message = "商品不能为空")
        private Long productId;
        private String batchNo;
        @NotNull(message = "需求数量不能为空")
        private Integer requiredQuantity;
        private BigDecimal unitPrice;
    }
}

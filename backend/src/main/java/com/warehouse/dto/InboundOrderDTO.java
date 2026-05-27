package com.warehouse.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InboundOrderDTO {
    private String purchaseOrderNo;
    @NotNull(message = "仓库不能为空")
    private Long warehouseId;
    private String supplier;
    private String remark;
    private List<InboundItemDTO> items;

    @Data
    public static class InboundItemDTO {
        @NotNull(message = "商品不能为空")
        private Long productId;
        private String batchNo;
        @NotNull(message = "预期数量不能为空")
        private Integer expectedQuantity;
        private Integer actualQuantity;
        private BigDecimal unitPrice;
        private Long locationId;
        private LocalDateTime productionDate;
        private LocalDateTime expirationDate;
    }
}

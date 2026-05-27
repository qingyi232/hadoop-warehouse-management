package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("<script>SELECT SUM(quantity) FROM wms_inventory WHERE product_id = #{productId} AND deleted = 0" +
            "<if test='warehouseId != null'> AND warehouse_id = #{warehouseId}</if></script>")
    Integer getTotalQuantity(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId);

    @Update("UPDATE wms_inventory SET quantity = quantity - #{quantity}, update_time = NOW() WHERE id = #{id} AND quantity >= #{quantity} AND deleted = 0")
    int deductQuantity(@Param("id") Long id, @Param("quantity") int quantity);

    @Select("<script>SELECT p.sku_name as productName, SUM(i.quantity) as totalQuantity, SUM(i.quantity * i.unit_price) as totalValue " +
            "FROM wms_inventory i JOIN wms_product p ON i.product_id = p.id " +
            "WHERE i.deleted = 0 AND p.deleted = 0" +
            "<if test='warehouseId != null'> AND i.warehouse_id = #{warehouseId}</if>" +
            " GROUP BY p.id, p.sku_name ORDER BY totalValue DESC LIMIT 10</script>")
    List<Map<String, Object>> getTopInventoryByValue(@Param("warehouseId") Long warehouseId);

    @Select("SELECT SUM(quantity * unit_price) FROM wms_inventory WHERE deleted = 0")
    java.math.BigDecimal getTotalInventoryValue();

    @Select("SELECT COUNT(DISTINCT product_id) FROM wms_inventory WHERE deleted = 0 AND quantity > 0")
    Integer getActiveProductCount();
}

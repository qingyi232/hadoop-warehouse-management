package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LocationMapper extends BaseMapper<Location> {

    @Select("SELECT * FROM wms_location WHERE warehouse_id = #{warehouseId} AND status = 1 AND deleted = 0 ORDER BY zone_type ASC, used_capacity ASC LIMIT #{limit}")
    List<Location> findAvailableLocations(@Param("warehouseId") Long warehouseId, @Param("limit") int limit);
}

package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {

    @Select("SELECT COUNT(*) FROM wms_outbound_order WHERE DATE(create_time) = CURDATE() AND deleted = 0")
    Integer getTodayOutboundCount();

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM wms_outbound_order " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) AND deleted = 0 " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> getOutboundTrend(@Param("days") int days);
}

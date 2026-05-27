package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.InboundOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface InboundOrderMapper extends BaseMapper<InboundOrder> {

    @Select("SELECT COUNT(*) FROM wms_inbound_order WHERE DATE(create_time) = CURDATE() AND deleted = 0")
    Integer getTodayInboundCount();

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count FROM wms_inbound_order " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) AND deleted = 0 " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> getInboundTrend(@Param("days") int days);
}

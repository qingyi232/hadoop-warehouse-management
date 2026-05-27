import React, { useState, useEffect } from 'react'
import { Row, Col, Card, Statistic, Spin } from 'antd'
import {
  DollarOutlined, ShopOutlined, ImportOutlined, ExportOutlined,
  EnvironmentOutlined, PercentageOutlined,
} from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { dashboardApi } from '../utils/api'

const Dashboard = () => {
  const [overview, setOverview] = useState({})
  const [trends, setTrends] = useState({})
  const [topInventory, setTopInventory] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    setLoading(true)
    try {
      const [overviewRes, trendsRes, topRes] = await Promise.all([
        dashboardApi.getOverview(),
        dashboardApi.getTrends(30),
        dashboardApi.getTopInventory(),
      ])
      setOverview(overviewRes.data || {})
      setTrends(trendsRes.data || {})
      setTopInventory(topRes.data || [])
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  const statCards = [
    { title: '总库存价值', value: overview.totalInventoryValue, prefix: '¥', icon: <DollarOutlined />, color: '#1b2a4a', bg: 'rgba(27,42,74,0.08)' },
    { title: '在库商品种类', value: overview.activeProductCount, suffix: '种', icon: <ShopOutlined />, color: '#0d9488', bg: 'rgba(13,148,136,0.08)' },
    { title: '今日入库单', value: overview.todayInboundCount, suffix: '单', icon: <ImportOutlined />, color: '#c9a96e', bg: 'rgba(201,169,110,0.1)' },
    { title: '今日出库单', value: overview.todayOutboundCount, suffix: '单', icon: <ExportOutlined />, color: '#e76f51', bg: 'rgba(231,111,81,0.08)' },
    { title: '库位总数', value: overview.totalLocations, suffix: '个', icon: <EnvironmentOutlined />, color: '#6366f1', bg: 'rgba(99,102,241,0.08)' },
    { title: '库容使用率', value: overview.locationUsageRate, suffix: '%', icon: <PercentageOutlined />, color: '#0ea5e9', bg: 'rgba(14,165,233,0.08)' },
  ]

  const trendOption = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['入库', '出库'], bottom: 0 },
    grid: { left: 40, right: 20, top: 20, bottom: 40 },
    xAxis: {
      type: 'category',
      data: (trends.inboundTrend || []).map(t => t.date),
      axisLabel: { rotate: 30, fontSize: 11 },
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: '入库', type: 'line', smooth: true, data: (trends.inboundTrend || []).map(t => t.count),
        areaStyle: { opacity: 0.1 }, itemStyle: { color: '#1b2a4a' }, lineStyle: { width: 2.5 } },
      { name: '出库', type: 'line', smooth: true, data: (trends.outboundTrend || []).map(t => t.count),
        areaStyle: { opacity: 0.1 }, itemStyle: { color: '#c9a96e' }, lineStyle: { width: 2.5 } },
    ],
  }

  const topOption = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 120, right: 40, top: 10, bottom: 20 },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: (topInventory || []).map(t => t.productName).reverse(),
      axisLabel: { width: 100, overflow: 'truncate' },
    },
    series: [{
      type: 'bar',
      data: (topInventory || []).map(t => t.totalValue).reverse(),
      itemStyle: {
        color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
          colorStops: [{ offset: 0, color: '#1b2a4a' }, { offset: 1, color: '#c9a96e' }] },
        borderRadius: [0, 4, 4, 0],
      },
    }],
  }

  const capacityOption = {
    tooltip: { trigger: 'item', formatter: '{b}: {c}个 ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'],
      label: { show: false },
      data: [
        { value: overview.usedLocations || 0, name: '已使用', itemStyle: { color: '#1b2a4a' } },
        { value: (overview.totalLocations || 0) - (overview.usedLocations || 0), name: '空闲', itemStyle: { color: '#e8ecf1' } },
      ],
    }],
  }

  if (loading) {
    return <div style={{ display: 'flex', justifyContent: 'center', padding: 100 }}><Spin size="large" /></div>
  }

  return (
    <div>
      <h2 style={{ marginBottom: 20, fontSize: 20, fontWeight: 600, color: '#1a202c', letterSpacing: 0.5 }}>数据驾驶舱</h2>
      <Row gutter={[16, 16]}>
        {statCards.map((card, idx) => (
          <Col xs={24} sm={12} md={8} lg={4} key={idx}>
            <div className="stat-card">
              <div style={{ color: card.color, background: card.bg }} className="stat-icon">{card.icon}</div>
              <Statistic title={card.title} value={card.value || 0} prefix={card.prefix} suffix={card.suffix}
                         valueStyle={{ fontSize: 24, fontWeight: 700, color: '#1a202c' }} />
            </div>
          </Col>
        ))}
      </Row>

      <Row gutter={16} style={{ marginTop: 16 }}>
        <Col xs={24} lg={16}>
          <div className="chart-card">
            <h3>出入库趋势（近30天）</h3>
            <ReactECharts option={trendOption} style={{ height: 320 }} />
          </div>
        </Col>
        <Col xs={24} lg={8}>
          <div className="chart-card">
            <h3>库容使用率</h3>
            <ReactECharts option={capacityOption} style={{ height: 320 }} />
          </div>
        </Col>
      </Row>

      <Row gutter={16} style={{ marginTop: 0 }}>
        <Col xs={24}>
          <div className="chart-card">
            <h3>库存价值TOP10</h3>
            <ReactECharts option={topOption} style={{ height: 360 }} />
          </div>
        </Col>
      </Row>
    </div>
  )
}

export default Dashboard

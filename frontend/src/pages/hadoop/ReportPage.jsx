import React, { useState } from 'react'
import { Card, Button, Space, DatePicker, Select, Table, Descriptions, Statistic, Row, Col, message, Spin } from 'antd'
import { FileTextOutlined, DownloadOutlined } from '@ant-design/icons'
import { reportApi } from '../../utils/api'
import dayjs from 'dayjs'

const ReportPage = () => {
  const [reportType, setReportType] = useState('daily')
  const [dateRange, setDateRange] = useState([dayjs().subtract(7, 'day'), dayjs()])
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(false)

  const handleGenerate = async () => {
    if (!dateRange || dateRange.length < 2) { message.warning('请选择日期范围'); return }
    setLoading(true)
    try {
      const res = await reportApi.generate(
        reportType,
        dateRange[0].format('YYYY-MM-DD'),
        dateRange[1].format('YYYY-MM-DD')
      )
      setReport(res.data)
      message.success('报表生成成功，已同步归档到HDFS')
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleTrigger = async (type) => {
    try {
      if (type === 'daily') await reportApi.triggerDaily()
      else if (type === 'weekly') await reportApi.triggerWeekly()
      else await reportApi.triggerMonthly()
      message.success(`${type === 'daily' ? '日报' : type === 'weekly' ? '周报' : '月报'}生成成功`)
    } catch (err) { /* handled */ }
  }

  const warehouseColumns = [
    { title: '仓库ID', dataIndex: 'warehouseId', width: 80 },
    { title: '仓库名称', dataIndex: 'warehouseName', width: 150 },
    { title: '库存TOP品项', dataIndex: 'topInventory', render: items => (
      items && items.length > 0 ? items.slice(0, 3).map((item, idx) => (
        <div key={idx} style={{ fontSize: 12 }}>
          {item.productName}: {item.totalQuantity}件 (¥{Number(item.totalValue).toFixed(0)})
        </div>
      )) : '-'
    )},
  ]

  return (
    <div>
      <div className="page-header"><h2>报表管理</h2></div>

      <Card title="生成报表" style={{ marginBottom: 16 }}>
        <Space wrap>
          <Select value={reportType} onChange={setReportType} style={{ width: 120 }}
                  options={[
                    { value: 'daily', label: '日报' },
                    { value: 'weekly', label: '周报' },
                    { value: 'monthly', label: '月报' },
                  ]} />
          <DatePicker.RangePicker value={dateRange} onChange={setDateRange} />
          <Button type="primary" icon={<FileTextOutlined />} onClick={handleGenerate} loading={loading}>
            生成报表
          </Button>
        </Space>
        <div style={{ marginTop: 16 }}>
          <Space>
            <Button onClick={() => handleTrigger('daily')}>触发日报</Button>
            <Button onClick={() => handleTrigger('weekly')}>触发周报</Button>
            <Button onClick={() => handleTrigger('monthly')}>触发月报</Button>
          </Space>
          <div style={{ fontSize: 12, color: '#999', marginTop: 8 }}>
            定时任务：日报(每日1:00) | 周报(每周一2:00) | 月报(每月1日3:00)，报表自动归档到HDFS
          </div>
        </div>
      </Card>

      {report && (
        <>
          <Card title={`报表结果 (${report.startDate} ~ ${report.endDate})`} style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={6}>
                <Statistic title="入库单总数" value={report.inboundSummary?.total} suffix="单" />
              </Col>
              <Col span={6}>
                <Statistic title="入库完成率" value={report.inboundSummary?.completionRate} />
              </Col>
              <Col span={6}>
                <Statistic title="出库单总数" value={report.outboundSummary?.total} suffix="单" />
              </Col>
              <Col span={6}>
                <Statistic title="出库完成率" value={report.outboundSummary?.completionRate} />
              </Col>
            </Row>
            <Row gutter={16} style={{ marginTop: 16 }}>
              <Col span={8}>
                <Statistic title="总库存价值" value={report.inventorySummary?.totalValue} prefix="¥" precision={2} />
              </Col>
              <Col span={8}>
                <Statistic title="在库商品种类" value={report.inventorySummary?.activeProductCount} suffix="种" />
              </Col>
              <Col span={8}>
                <Statistic title="库存周转率" value={report.turnoverRate} />
              </Col>
            </Row>
          </Card>

          <Card title="各仓库统计">
            <Table columns={warehouseColumns} dataSource={report.warehouseStats || []}
                   rowKey="warehouseId" pagination={false} size="small" />
          </Card>
        </>
      )}
    </div>
  )
}

export default ReportPage

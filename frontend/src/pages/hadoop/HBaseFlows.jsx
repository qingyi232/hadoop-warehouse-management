import React, { useState, useEffect } from 'react'
import { Card, Table, Select, Button, Space, Tag, Spin } from 'antd'
import { ReloadOutlined } from '@ant-design/icons'
import { hadoopApi } from '../../utils/api'

const typeMap = {
  INBOUND: { text: '入库', color: 'green' },
  OUTBOUND: { text: '出库', color: 'red' },
  STOCK_CHECK: { text: '盘点', color: 'blue' },
}

const HBaseFlows = () => {
  const [flows, setFlows] = useState([])
  const [loading, setLoading] = useState(false)
  const [typeFilter, setTypeFilter] = useState(undefined)

  useEffect(() => { fetchFlows() }, [])

  const fetchFlows = async () => {
    setLoading(true)
    try {
      const res = typeFilter
        ? await hadoopApi.getFlowsByType(typeFilter, 100)
        : await hadoopApi.getRecentFlows(100)
      setFlows(res.data || [])
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const columns = [
    { title: 'RowKey', dataIndex: 'rowKey', width: 280, ellipsis: true,
      render: v => <span style={{ fontSize: 11, fontFamily: 'monospace' }}>{v}</span> },
    { title: '操作类型', dataIndex: 'operation_type', width: 100,
      render: v => <Tag color={typeMap[v]?.color}>{typeMap[v]?.text || v}</Tag> },
    { title: '单号', dataIndex: 'order_no', width: 200 },
    { title: '仓库ID', dataIndex: 'warehouse_id', width: 80 },
    { title: '商品ID', dataIndex: 'product_id', width: 80 },
    { title: '批次号', dataIndex: 'batch_no', width: 120 },
    { title: '数量', dataIndex: 'quantity', width: 80,
      render: v => <span style={{ fontWeight: 600 }}>{v}</span> },
    { title: '操作人', dataIndex: 'operator', width: 100 },
    { title: '时间', dataIndex: 'timestamp', width: 170 },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>HBase操作流水</h2>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space>
          <Select placeholder="操作类型" value={typeFilter} onChange={v => setTypeFilter(v)}
                  style={{ width: 140 }} allowClear
                  options={Object.entries(typeMap).map(([k, v]) => ({ value: k, label: v.text }))} />
          <Button type="primary" icon={<ReloadOutlined />} onClick={fetchFlows}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={flows} rowKey="rowKey" loading={loading}
               scroll={{ x: 1200 }} pagination={{ pageSize: 20, showTotal: t => `共 ${t} 条` }} />
      </Card>
    </div>
  )
}

export default HBaseFlows

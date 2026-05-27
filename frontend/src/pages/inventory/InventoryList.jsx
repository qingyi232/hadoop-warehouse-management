import React, { useState, useEffect } from 'react'
import { Table, Card, Space, Select, Input, Button, Tag } from 'antd'
import { SearchOutlined } from '@ant-design/icons'
import { inventoryApi, warehouseApi, productApi } from '../../utils/api'
import dayjs from 'dayjs'

const InventoryList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [warehouses, setWarehouses] = useState([])
  const [warehouseId, setWarehouseId] = useState(undefined)
  const [batchNo, setBatchNo] = useState('')

  useEffect(() => {
    warehouseApi.listAll().then(res => setWarehouses(res.data || []))
  }, [])

  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await inventoryApi.list({ ...params, warehouseId, batchNo: batchNo || undefined })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const columns = [
    { title: 'ID', dataIndex: 'id', width: 60 },
    { title: '仓库ID', dataIndex: 'warehouseId', width: 80 },
    { title: '库位ID', dataIndex: 'locationId', width: 80 },
    { title: '商品ID', dataIndex: 'productId', width: 80 },
    { title: '批次号', dataIndex: 'batchNo', width: 120 },
    { title: '库存数量', dataIndex: 'quantity', width: 100,
      render: (v, r) => <span style={{ fontWeight: 600 }}>{v}</span> },
    { title: '锁定数量', dataIndex: 'lockedQuantity', width: 100 },
    { title: '单价', dataIndex: 'unitPrice', width: 100, render: v => v ? `¥${v}` : '-' },
    { title: '库存价值', width: 120, render: (_, r) => `¥${((r.quantity || 0) * (r.unitPrice || 0)).toFixed(2)}` },
    { title: '更新时间', dataIndex: 'updateTime', width: 170,
      render: t => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-' },
  ]

  return (
    <div>
      <div className="page-header"><h2>库存查询</h2></div>
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Select placeholder="选择仓库" value={warehouseId} onChange={v => setWarehouseId(v)}
                  style={{ width: 180 }} allowClear options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
          <Input placeholder="批次号" prefix={<SearchOutlined />} value={batchNo}
                 onChange={e => setBatchNo(e.target.value)} style={{ width: 160 }} allowClear />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1000 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
    </div>
  )
}

export default InventoryList

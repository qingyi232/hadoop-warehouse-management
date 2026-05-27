import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Table, Button, Tag, Space, Input, Select, Card, message } from 'antd'
import { PlusOutlined, SearchOutlined, EyeOutlined } from '@ant-design/icons'
import { inboundApi } from '../../utils/api'
import dayjs from 'dayjs'

const statusMap = {
  0: { text: '待审核', color: 'default' },
  1: { text: '已审核', color: 'blue' },
  2: { text: '收货中', color: 'orange' },
  3: { text: '已完成', color: 'green' },
  4: { text: '已取消', color: 'red' },
}

const InboundList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [searchNo, setSearchNo] = useState('')
  const [searchStatus, setSearchStatus] = useState(undefined)
  const navigate = useNavigate()

  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await inboundApi.list({ ...params, orderNo: searchNo, status: searchStatus })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleApprove = async (id) => {
    try {
      await inboundApi.approve(id)
      message.success('审核成功')
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleShelf = async (id) => {
    try {
      await inboundApi.putOnShelf(id)
      message.success('上架成功')
      fetchData()
    } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '入库单号', dataIndex: 'orderNo', key: 'orderNo', width: 200 },
    { title: '采购单号', dataIndex: 'purchaseOrderNo', key: 'purchaseOrderNo', width: 160 },
    { title: '供应商', dataIndex: 'supplier', key: 'supplier', width: 150 },
    { title: '状态', dataIndex: 'status', key: 'status', width: 100,
      render: (s) => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag> },
    { title: '操作人', dataIndex: 'operator', key: 'operator', width: 100 },
    { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 180,
      render: (t) => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-' },
    { title: '操作', key: 'action', width: 220, fixed: 'right',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => navigate(`/inbound/${record.id}`)}>详情</Button>
          {record.status === 0 && <Button type="link" onClick={() => handleApprove(record.id)}>审核</Button>}
          {record.status === 2 && <Button type="link" onClick={() => handleShelf(record.id)}>上架</Button>}
        </Space>
      )
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>入库管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/inbound/create')}>新建入库单</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input placeholder="搜索入库单号" prefix={<SearchOutlined />} value={searchNo}
                 onChange={e => setSearchNo(e.target.value)} style={{ width: 200 }} allowClear />
          <Select placeholder="状态筛选" value={searchStatus} onChange={v => setSearchStatus(v)}
                  style={{ width: 120 }} allowClear options={Object.entries(statusMap).map(([k, v]) => ({ value: Number(k), label: v.text }))} />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1100 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true, showTotal: t => `共 ${t} 条`,
                 onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
    </div>
  )
}

export default InboundList

import React, { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Descriptions, Table, Tag, Button, Space, Spin, message } from 'antd'
import { ArrowLeftOutlined } from '@ant-design/icons'
import { inboundApi } from '../../utils/api'
import dayjs from 'dayjs'

const statusMap = {
  0: { text: '待审核', color: 'default' }, 1: { text: '已审核', color: 'blue' },
  2: { text: '收货中', color: 'orange' }, 3: { text: '已完成', color: 'green' }, 4: { text: '已取消', color: 'red' },
}
const itemStatusMap = {
  0: { text: '待收货', color: 'default' }, 1: { text: '已收货', color: 'blue' },
  2: { text: '已上架', color: 'green' }, 3: { text: '异常', color: 'red' },
}

const InboundDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [order, setOrder] = useState(null)
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => { fetchDetail() }, [id])

  const fetchDetail = async () => {
    setLoading(true)
    try {
      const res = await inboundApi.getDetail(id)
      setOrder(res.data.order)
      setItems(res.data.items || [])
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleApprove = async () => {
    try { await inboundApi.approve(id); message.success('审核成功'); fetchDetail() } catch (err) { /* handled */ }
  }

  const handleShelf = async () => {
    try { await inboundApi.putOnShelf(id); message.success('上架完成'); fetchDetail() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '商品ID', dataIndex: 'productId', width: 80 },
    { title: '批次号', dataIndex: 'batchNo', width: 120 },
    { title: '预期数量', dataIndex: 'expectedQuantity', width: 100 },
    { title: '实际数量', dataIndex: 'actualQuantity', width: 100 },
    { title: '单价', dataIndex: 'unitPrice', width: 100, render: v => v ? `¥${v}` : '-' },
    { title: '库位ID', dataIndex: 'locationId', width: 80 },
    { title: '状态', dataIndex: 'status', width: 100,
      render: s => <Tag color={itemStatusMap[s]?.color}>{itemStatusMap[s]?.text}</Tag> },
  ]

  if (loading) return <div style={{ textAlign: 'center', padding: 100 }}><Spin size="large" /></div>

  return (
    <div>
      <div className="page-header">
        <Space><Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/inbound')}>返回</Button><h2>入库单详情</h2></Space>
        <Space>
          {order?.status === 0 && <Button type="primary" onClick={handleApprove}>审核通过</Button>}
          {order?.status === 2 && <Button type="primary" onClick={handleShelf}>确认上架</Button>}
        </Space>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Descriptions bordered column={3}>
          <Descriptions.Item label="入库单号">{order?.orderNo}</Descriptions.Item>
          <Descriptions.Item label="采购单号">{order?.purchaseOrderNo || '-'}</Descriptions.Item>
          <Descriptions.Item label="状态"><Tag color={statusMap[order?.status]?.color}>{statusMap[order?.status]?.text}</Tag></Descriptions.Item>
          <Descriptions.Item label="供应商">{order?.supplier || '-'}</Descriptions.Item>
          <Descriptions.Item label="操作人">{order?.operator}</Descriptions.Item>
          <Descriptions.Item label="创建时间">{order?.createTime ? dayjs(order.createTime).format('YYYY-MM-DD HH:mm:ss') : '-'}</Descriptions.Item>
          <Descriptions.Item label="备注" span={3}>{order?.remark || '-'}</Descriptions.Item>
        </Descriptions>
      </Card>
      <Card title="商品明细">
        <Table columns={columns} dataSource={items} rowKey="id" pagination={false} />
      </Card>
    </div>
  )
}

export default InboundDetail

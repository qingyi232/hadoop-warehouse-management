import React, { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Descriptions, Table, Tag, Button, Space, Spin, message } from 'antd'
import { ArrowLeftOutlined } from '@ant-design/icons'
import { outboundApi } from '../../utils/api'
import dayjs from 'dayjs'

const statusMap = {
  0: { text: '待审核', color: 'default' }, 1: { text: '已审核', color: 'blue' },
  2: { text: '拣货中', color: 'orange' }, 3: { text: '已出库', color: 'green' }, 4: { text: '已取消', color: 'red' },
}
const itemStatusMap = {
  0: { text: '待拣货', color: 'default' }, 1: { text: '已拣货', color: 'blue' },
  2: { text: '已校验', color: 'green' }, 3: { text: '异常', color: 'red' },
}

const OutboundDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [order, setOrder] = useState(null)
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => { fetchDetail() }, [id])

  const fetchDetail = async () => {
    setLoading(true)
    try {
      const res = await outboundApi.getDetail(id)
      setOrder(res.data.order)
      setItems(res.data.items || [])
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleApprove = async () => {
    try { await outboundApi.approve(id); message.success('审核成功'); fetchDetail() } catch (err) { /* handled */ }
  }

  const handlePick = async (itemId, qty) => {
    try { await outboundApi.pick(id, { itemId, quantity: qty }); message.success('拣货成功'); fetchDetail() } catch (err) { /* handled */ }
  }

  const handleConfirm = async () => {
    try { await outboundApi.confirm(id); message.success('出库确认成功'); fetchDetail() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '商品ID', dataIndex: 'productId', width: 80 },
    { title: '批次号', dataIndex: 'batchNo', width: 120 },
    { title: '需求数量', dataIndex: 'requiredQuantity', width: 100 },
    { title: '拣货数量', dataIndex: 'pickedQuantity', width: 100 },
    { title: '单价', dataIndex: 'unitPrice', width: 100, render: v => v ? `¥${v}` : '-' },
    { title: '状态', dataIndex: 'status', width: 100,
      render: s => <Tag color={itemStatusMap[s]?.color}>{itemStatusMap[s]?.text}</Tag> },
    { title: '操作', width: 100,
      render: (_, r) => order?.status === 1 || order?.status === 2 ? (
        r.status === 0 && <Button type="link" onClick={() => handlePick(r.id, r.requiredQuantity)}>拣货</Button>
      ) : null
    },
  ]

  if (loading) return <div style={{ textAlign: 'center', padding: 100 }}><Spin size="large" /></div>

  return (
    <div>
      <div className="page-header">
        <Space><Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/outbound')}>返回</Button><h2>出库单详情</h2></Space>
        <Space>
          {order?.status === 0 && <Button type="primary" onClick={handleApprove}>审核通过</Button>}
          {order?.status === 2 && <Button type="primary" onClick={handleConfirm}>确认出库</Button>}
        </Space>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Descriptions bordered column={3}>
          <Descriptions.Item label="出库单号">{order?.orderNo}</Descriptions.Item>
          <Descriptions.Item label="销售单号">{order?.salesOrderNo || '-'}</Descriptions.Item>
          <Descriptions.Item label="状态"><Tag color={statusMap[order?.status]?.color}>{statusMap[order?.status]?.text}</Tag></Descriptions.Item>
          <Descriptions.Item label="客户">{order?.customer || '-'}</Descriptions.Item>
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

export default OutboundDetail

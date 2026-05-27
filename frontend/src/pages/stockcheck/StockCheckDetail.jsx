import React, { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Descriptions, Table, Tag, Button, Space, Spin, InputNumber, message } from 'antd'
import { ArrowLeftOutlined } from '@ant-design/icons'
import { stockCheckApi } from '../../utils/api'
import dayjs from 'dayjs'

const statusMap = {
  0: { text: '待盘点', color: 'default' }, 1: { text: '盘点中', color: 'orange' },
  2: { text: '已完成', color: 'blue' }, 3: { text: '已审核', color: 'green' },
}
const itemStatusMap = {
  0: { text: '待盘', color: 'default' }, 1: { text: '已盘', color: 'green' },
  2: { text: '有差异', color: 'red' }, 3: { text: '已处理', color: 'blue' },
}
const checkTypeMap = { FULL: '全盘', ZONE: '区域盘', PRODUCT: '商品盘' }

const StockCheckDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [check, setCheck] = useState(null)
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [editItems, setEditItems] = useState({})

  useEffect(() => { fetchDetail() }, [id])

  const fetchDetail = async () => {
    setLoading(true)
    try {
      const res = await stockCheckApi.getDetail(id)
      setCheck(res.data.check)
      setItems(res.data.items || [])
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleActualQtyChange = (itemId, value) => {
    setEditItems({ ...editItems, [itemId]: value })
  }

  const handleSubmit = async () => {
    const results = items.map(item => ({
      id: item.id,
      actualQuantity: editItems[item.id] !== undefined ? editItems[item.id] : item.systemQuantity,
    }))
    try {
      await stockCheckApi.submit(id, results)
      message.success('盘点结果提交成功')
      fetchDetail()
    } catch (err) { /* handled */ }
  }

  const handleApprove = async () => {
    try { await stockCheckApi.approve(id); message.success('审核通过，库存已调整'); fetchDetail() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '商品ID', dataIndex: 'productId', width: 80 },
    { title: '库位ID', dataIndex: 'locationId', width: 80 },
    { title: '批次号', dataIndex: 'batchNo', width: 120 },
    { title: '系统数量', dataIndex: 'systemQuantity', width: 100 },
    { title: '实盘数量', dataIndex: 'actualQuantity', width: 140,
      render: (v, r) => (check?.status === 0 || check?.status === 1) ? (
        <InputNumber value={editItems[r.id] !== undefined ? editItems[r.id] : (v || r.systemQuantity)}
                     onChange={val => handleActualQtyChange(r.id, val)} min={0} style={{ width: 110 }} />
      ) : (v !== null ? v : '-')
    },
    { title: '差异数量', dataIndex: 'diffQuantity', width: 100,
      render: v => v !== null && v !== undefined ? (
        <span style={{ color: v !== 0 ? '#e76f51' : '#0d9488', fontWeight: 600 }}>{v > 0 ? `+${v}` : v}</span>
      ) : '-'
    },
    { title: '差异原因', dataIndex: 'diffReason', width: 150 },
    { title: '状态', dataIndex: 'status', width: 100,
      render: s => <Tag color={itemStatusMap[s]?.color}>{itemStatusMap[s]?.text}</Tag> },
  ]

  if (loading) return <div style={{ textAlign: 'center', padding: 100 }}><Spin size="large" /></div>

  return (
    <div>
      <div className="page-header">
        <Space><Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/stock-check')}>返回</Button><h2>盘点单详情</h2></Space>
        <Space>
          {(check?.status === 0 || check?.status === 1) && <Button type="primary" onClick={handleSubmit}>提交盘点结果</Button>}
          {check?.status === 2 && <Button type="primary" onClick={handleApprove}>审核通过</Button>}
        </Space>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Descriptions bordered column={3}>
          <Descriptions.Item label="盘点单号">{check?.checkNo}</Descriptions.Item>
          <Descriptions.Item label="盘点类型">{checkTypeMap[check?.checkType]}</Descriptions.Item>
          <Descriptions.Item label="状态"><Tag color={statusMap[check?.status]?.color}>{statusMap[check?.status]?.text}</Tag></Descriptions.Item>
          <Descriptions.Item label="目标区域">{check?.targetZone || '全部'}</Descriptions.Item>
          <Descriptions.Item label="总项数">{check?.totalItems}</Descriptions.Item>
          <Descriptions.Item label="差异项数"><span style={{ color: check?.diffItems > 0 ? '#e76f51' : '#0d9488' }}>{check?.diffItems}</span></Descriptions.Item>
          <Descriptions.Item label="操作人">{check?.operator}</Descriptions.Item>
          <Descriptions.Item label="创建时间">{check?.createTime ? dayjs(check.createTime).format('YYYY-MM-DD HH:mm:ss') : '-'}</Descriptions.Item>
          <Descriptions.Item label="备注">{check?.remark || '-'}</Descriptions.Item>
        </Descriptions>
      </Card>
      <Card title="盘点明细">
        <Table columns={columns} dataSource={items} rowKey="id" pagination={false} scroll={{ x: 900 }} />
      </Card>
    </div>
  )
}

export default StockCheckDetail

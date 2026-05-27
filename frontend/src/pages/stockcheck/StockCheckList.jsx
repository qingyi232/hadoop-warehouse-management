import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Table, Button, Tag, Space, Select, Card, Modal, Form, Input, message } from 'antd'
import { PlusOutlined, EyeOutlined } from '@ant-design/icons'
import { stockCheckApi, warehouseApi } from '../../utils/api'
import dayjs from 'dayjs'

const statusMap = {
  0: { text: '待盘点', color: 'default' }, 1: { text: '盘点中', color: 'orange' },
  2: { text: '已完成', color: 'blue' }, 3: { text: '已审核', color: 'green' },
}
const checkTypeMap = { FULL: '全盘', ZONE: '区域盘', PRODUCT: '商品盘' }

const StockCheckList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [searchStatus, setSearchStatus] = useState(undefined)
  const [modalOpen, setModalOpen] = useState(false)
  const [warehouses, setWarehouses] = useState([])
  const [form] = Form.useForm()
  const navigate = useNavigate()

  useEffect(() => { warehouseApi.listAll().then(res => setWarehouses(res.data || [])) }, [])
  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await stockCheckApi.list({ ...params, status: searchStatus })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const handleCreate = async () => {
    try {
      const values = await form.validateFields()
      await stockCheckApi.create(values)
      message.success('盘点单创建成功')
      setModalOpen(false)
      form.resetFields()
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleApprove = async (id) => {
    try { await stockCheckApi.approve(id); message.success('审核成功，库存已调整'); fetchData() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '盘点单号', dataIndex: 'checkNo', width: 200 },
    { title: '盘点类型', dataIndex: 'checkType', width: 100, render: t => checkTypeMap[t] || t },
    { title: '目标区域', dataIndex: 'targetZone', width: 100, render: v => v || '全部' },
    { title: '总项数', dataIndex: 'totalItems', width: 80 },
    { title: '差异项', dataIndex: 'diffItems', width: 80,
      render: v => <span style={{ color: v > 0 ? '#e76f51' : '#0d9488', fontWeight: 600 }}>{v}</span> },
    { title: '状态', dataIndex: 'status', width: 100,
      render: s => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag> },
    { title: '操作人', dataIndex: 'operator', width: 100 },
    { title: '创建时间', dataIndex: 'createTime', width: 170,
      render: t => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-' },
    { title: '操作', key: 'action', width: 180, fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => navigate(`/stock-check/${r.id}`)}>详情</Button>
          {r.status === 2 && <Button type="link" onClick={() => handleApprove(r.id)}>审核</Button>}
        </Space>
      )
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>库存盘点</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => setModalOpen(true)}>新建盘点</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space>
          <Select placeholder="状态筛选" value={searchStatus} onChange={v => setSearchStatus(v)}
                  style={{ width: 120 }} allowClear options={Object.entries(statusMap).map(([k, v]) => ({ value: Number(k), label: v.text }))} />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1100 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
      <Modal title="新建盘点单" open={modalOpen} onOk={handleCreate} onCancel={() => { setModalOpen(false); form.resetFields() }} okText="创建">
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="warehouseId" label="仓库" rules={[{ required: true, message: '请选择仓库' }]}>
            <Select placeholder="选择仓库" options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
          </Form.Item>
          <Form.Item name="checkType" label="盘点类型" rules={[{ required: true, message: '请选择盘点类型' }]}>
            <Select placeholder="选择类型" options={[
              { value: 'FULL', label: '全盘' }, { value: 'ZONE', label: '区域盘' }, { value: 'PRODUCT', label: '商品盘' },
            ]} />
          </Form.Item>
          <Form.Item name="targetZone" label="目标区域（区域盘时填写）">
            <Input placeholder="如：A区、B区" />
          </Form.Item>
          <Form.Item name="remark" label="备注"><Input.TextArea rows={2} /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default StockCheckList

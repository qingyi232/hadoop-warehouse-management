import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Form, Input, Select, Button, Card, Table, InputNumber, Space, message, Row, Col } from 'antd'
import { PlusOutlined, DeleteOutlined, ArrowLeftOutlined } from '@ant-design/icons'
import { outboundApi, productApi, warehouseApi } from '../../utils/api'

const OutboundCreate = () => {
  const [form] = Form.useForm()
  const [items, setItems] = useState([])
  const [products, setProducts] = useState([])
  const [warehouses, setWarehouses] = useState([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    productApi.listAll().then(res => setProducts(res.data || []))
    warehouseApi.listAll().then(res => setWarehouses(res.data || []))
  }, [])

  const addItem = () => {
    setItems([...items, { key: Date.now(), productId: undefined, batchNo: '', requiredQuantity: 1, unitPrice: 0 }])
  }

  const removeItem = (key) => setItems(items.filter(i => i.key !== key))

  const updateItem = (key, field, value) => {
    setItems(items.map(i => {
      if (i.key === key) {
        const updated = { ...i, [field]: value }
        if (field === 'productId') {
          const p = products.find(p => p.id === value)
          if (p) updated.unitPrice = p.price
        }
        return updated
      }
      return i
    }))
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (items.length === 0) { message.warning('请添加商品明细'); return }
      setLoading(true)
      await outboundApi.create({
        ...values,
        items: items.map(i => ({
          productId: i.productId, batchNo: i.batchNo,
          requiredQuantity: i.requiredQuantity, unitPrice: i.unitPrice,
        }))
      })
      message.success('出库单创建成功')
      navigate('/outbound')
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const itemColumns = [
    { title: '商品', width: 220, render: (_, r) => (
      <Select value={r.productId} onChange={v => updateItem(r.key, 'productId', v)} style={{ width: '100%' }}
              placeholder="选择商品" showSearch optionFilterProp="label"
              options={products.map(p => ({ value: p.id, label: `${p.skuCode} - ${p.skuName}` }))} />
    )},
    { title: '批次号', width: 140, render: (_, r) => (
      <Input value={r.batchNo} onChange={e => updateItem(r.key, 'batchNo', e.target.value)} placeholder="批次号(可选)" />
    )},
    { title: '需求数量', width: 120, render: (_, r) => (
      <InputNumber value={r.requiredQuantity} onChange={v => updateItem(r.key, 'requiredQuantity', v)} min={1} style={{ width: '100%' }} />
    )},
    { title: '单价', width: 120, render: (_, r) => (
      <InputNumber value={r.unitPrice} onChange={v => updateItem(r.key, 'unitPrice', v)} min={0} precision={2} style={{ width: '100%' }} />
    )},
    { title: '操作', width: 60, render: (_, r) => (
      <Button type="link" danger icon={<DeleteOutlined />} onClick={() => removeItem(r.key)} />
    )},
  ]

  return (
    <div>
      <div className="page-header">
        <Space><Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/outbound')}>返回</Button><h2>新建出库单</h2></Space>
      </div>
      <Card title="基本信息" style={{ marginBottom: 16 }}>
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="warehouseId" label="出库仓库" rules={[{ required: true, message: '请选择仓库' }]}>
                <Select placeholder="选择仓库" options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="salesOrderNo" label="销售单号"><Input placeholder="关联销售单号" /></Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="customer" label="客户"><Input placeholder="客户名称" /></Form.Item>
            </Col>
          </Row>
          <Form.Item name="remark" label="备注"><Input.TextArea rows={2} placeholder="备注信息" /></Form.Item>
        </Form>
      </Card>
      <Card title="商品明细" extra={<Button type="dashed" icon={<PlusOutlined />} onClick={addItem}>添加商品</Button>}>
        <Table columns={itemColumns} dataSource={items} rowKey="key" pagination={false} scroll={{ x: 700 }}
               locale={{ emptyText: '请点击"添加商品"按钮添加出库商品' }} />
      </Card>
      <div style={{ marginTop: 16, textAlign: 'center' }}>
        <Space>
          <Button onClick={() => navigate('/outbound')}>取消</Button>
          <Button type="primary" loading={loading} onClick={handleSubmit}>提交出库单</Button>
        </Space>
      </div>
    </div>
  )
}

export default OutboundCreate

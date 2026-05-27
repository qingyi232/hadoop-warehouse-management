import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Form, Input, Select, Button, Card, Table, InputNumber, DatePicker, Space, message, Row, Col } from 'antd'
import { PlusOutlined, DeleteOutlined, ArrowLeftOutlined } from '@ant-design/icons'
import { inboundApi, productApi, warehouseApi } from '../../utils/api'

const InboundCreate = () => {
  const [form] = Form.useForm()
  const [items, setItems] = useState([])
  const [products, setProducts] = useState([])
  const [warehouses, setWarehouses] = useState([])
  const [locations, setLocations] = useState([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    productApi.listAll().then(res => setProducts(res.data || []))
    warehouseApi.listAll().then(res => setWarehouses(res.data || []))
  }, [])

  const handleWarehouseChange = async (whId) => {
    try {
      const res = await inboundApi.recommendLocations(whId, 20)
      setLocations(res.data || [])
    } catch (err) { /* handled */ }
  }

  const addItem = () => {
    setItems([...items, { key: Date.now(), productId: undefined, batchNo: '', expectedQuantity: 1, unitPrice: 0, locationId: undefined }])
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
      await inboundApi.create({
        ...values,
        items: items.map(i => ({
          productId: i.productId, batchNo: i.batchNo,
          expectedQuantity: i.expectedQuantity, actualQuantity: i.expectedQuantity,
          unitPrice: i.unitPrice, locationId: i.locationId,
        }))
      })
      message.success('入库单创建成功')
      navigate('/inbound')
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const itemColumns = [
    { title: '商品', width: 200, render: (_, r) => (
      <Select value={r.productId} onChange={v => updateItem(r.key, 'productId', v)} style={{ width: '100%' }}
              placeholder="选择商品" showSearch optionFilterProp="label"
              options={products.map(p => ({ value: p.id, label: `${p.skuCode} - ${p.skuName}` }))} />
    )},
    { title: '批次号', width: 130, render: (_, r) => (
      <Input value={r.batchNo} onChange={e => updateItem(r.key, 'batchNo', e.target.value)} placeholder="批次号" />
    )},
    { title: '数量', width: 100, render: (_, r) => (
      <InputNumber value={r.expectedQuantity} onChange={v => updateItem(r.key, 'expectedQuantity', v)} min={1} style={{ width: '100%' }} />
    )},
    { title: '单价', width: 120, render: (_, r) => (
      <InputNumber value={r.unitPrice} onChange={v => updateItem(r.key, 'unitPrice', v)} min={0} precision={2} style={{ width: '100%' }} />
    )},
    { title: '推荐库位', width: 160, render: (_, r) => (
      <Select value={r.locationId} onChange={v => updateItem(r.key, 'locationId', v)} style={{ width: '100%' }}
              placeholder="选择库位" allowClear options={locations.map(l => ({ value: l.id, label: `${l.locationCode} (${l.zoneName})` }))} />
    )},
    { title: '操作', width: 60, render: (_, r) => (
      <Button type="link" danger icon={<DeleteOutlined />} onClick={() => removeItem(r.key)} />
    )},
  ]

  return (
    <div>
      <div className="page-header">
        <Space><Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/inbound')}>返回</Button><h2>新建入库单</h2></Space>
      </div>
      <Card title="基本信息" style={{ marginBottom: 16 }}>
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="warehouseId" label="目标仓库" rules={[{ required: true, message: '请选择仓库' }]}>
                <Select placeholder="选择仓库" onChange={handleWarehouseChange}
                        options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="purchaseOrderNo" label="采购单号">
                <Input placeholder="关联采购单号" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="supplier" label="供应商">
                <Input placeholder="供应商名称" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="remark" label="备注"><Input.TextArea rows={2} placeholder="备注信息" /></Form.Item>
        </Form>
      </Card>
      <Card title="商品明细" extra={<Button type="dashed" icon={<PlusOutlined />} onClick={addItem}>添加商品</Button>}>
        <Table columns={itemColumns} dataSource={items} rowKey="key" pagination={false} scroll={{ x: 800 }}
               locale={{ emptyText: '请点击"添加商品"按钮添加入库商品' }} />
      </Card>
      <div style={{ marginTop: 16, textAlign: 'center' }}>
        <Space>
          <Button onClick={() => navigate('/inbound')}>取消</Button>
          <Button type="primary" loading={loading} onClick={handleSubmit}>提交入库单</Button>
        </Space>
      </div>
    </div>
  )
}

export default InboundCreate

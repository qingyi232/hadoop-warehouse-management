import React, { useState, useEffect } from 'react'
import { Table, Button, Tag, Space, Input, Card, Modal, Form, InputNumber, Select, message, Popconfirm } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import { productApi } from '../../utils/api'
import dayjs from 'dayjs'

const ProductList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [keyword, setKeyword] = useState('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editRecord, setEditRecord] = useState(null)
  const [form] = Form.useForm()

  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await productApi.list({ ...params, keyword: keyword || undefined })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const openModal = (record = null) => {
    setEditRecord(record)
    if (record) { form.setFieldsValue(record) } else { form.resetFields() }
    setModalOpen(true)
  }

  const handleSave = async () => {
    try {
      const values = await form.validateFields()
      if (editRecord) {
        await productApi.update(editRecord.id, values)
        message.success('更新成功')
      } else {
        await productApi.create(values)
        message.success('创建成功')
      }
      setModalOpen(false)
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleDelete = async (id) => {
    try { await productApi.delete(id); message.success('删除成功'); fetchData() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: 'SKU编码', dataIndex: 'skuCode', width: 110 },
    { title: '商品名称', dataIndex: 'skuName', width: 180 },
    { title: '类别', dataIndex: 'category', width: 100 },
    { title: '单位', dataIndex: 'unit', width: 60 },
    { title: '单价', dataIndex: 'price', width: 90, render: v => `¥${v}` },
    { title: '条码', dataIndex: 'barcode', width: 140 },
    { title: '规格', dataIndex: 'specification', width: 150 },
    { title: '供应商', dataIndex: 'supplier', width: 120 },
    { title: '安全库存', dataIndex: 'safetyStock', width: 90 },
    { title: '状态', dataIndex: 'status', width: 80,
      render: s => <Tag color={s === 1 ? 'green' : 'red'}>{s === 1 ? '启用' : '停用'}</Tag> },
    { title: '操作', key: 'action', width: 140, fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="link" icon={<EditOutlined />} onClick={() => openModal(r)}>编辑</Button>
          <Popconfirm title="确认删除?" onConfirm={() => handleDelete(r.id)}>
            <Button type="link" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      )
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2>商品管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => openModal()}>新增商品</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space>
          <Input placeholder="搜索名称/编码/条码" prefix={<SearchOutlined />} value={keyword}
                 onChange={e => setKeyword(e.target.value)} style={{ width: 240 }} allowClear />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1300 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
      <Modal title={editRecord ? '编辑商品' : '新增商品'} open={modalOpen} onOk={handleSave}
             onCancel={() => setModalOpen(false)} width={640} okText="保存">
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Space style={{ display: 'flex', flexWrap: 'wrap' }} size={[16, 0]}>
            <Form.Item name="skuCode" label="SKU编码" rules={[{ required: true }]} style={{ width: 280 }}>
              <Input placeholder="如 SKU001" disabled={!!editRecord} />
            </Form.Item>
            <Form.Item name="skuName" label="商品名称" rules={[{ required: true }]} style={{ width: 280 }}>
              <Input placeholder="商品名称" />
            </Form.Item>
            <Form.Item name="category" label="类别" style={{ width: 280 }}>
              <Select placeholder="选择类别" allowClear options={[
                { value: '电子产品' }, { value: '办公用品' }, { value: '食品饮料' },
                { value: '五金配件' }, { value: '劳保用品' }, { value: '办公家具' },
              ]} />
            </Form.Item>
            <Form.Item name="unit" label="单位" style={{ width: 280 }}><Input placeholder="如 台、箱" /></Form.Item>
            <Form.Item name="price" label="单价" style={{ width: 280 }}>
              <InputNumber placeholder="单价" min={0} precision={2} style={{ width: '100%' }} />
            </Form.Item>
            <Form.Item name="barcode" label="条码" style={{ width: 280 }}><Input placeholder="商品条码" /></Form.Item>
            <Form.Item name="specification" label="规格" style={{ width: 280 }}><Input placeholder="规格描述" /></Form.Item>
            <Form.Item name="supplier" label="供应商" style={{ width: 280 }}><Input placeholder="供应商名称" /></Form.Item>
            <Form.Item name="safetyStock" label="安全库存" style={{ width: 280 }}>
              <InputNumber placeholder="安全库存" min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Space>
        </Form>
      </Modal>
    </div>
  )
}

export default ProductList

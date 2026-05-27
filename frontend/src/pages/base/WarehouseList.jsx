import React, { useState, useEffect } from 'react'
import { Table, Button, Space, Input, Card, Modal, Form, InputNumber, message, Popconfirm, Tag } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import { warehouseApi } from '../../utils/api'

const WarehouseList = () => {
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
      const res = await warehouseApi.list({ ...params, keyword: keyword || undefined })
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
        await warehouseApi.update(editRecord.id, values)
        message.success('更新成功')
      } else {
        await warehouseApi.create(values)
        message.success('创建成功')
      }
      setModalOpen(false)
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleDelete = async (id) => {
    try { await warehouseApi.delete(id); message.success('删除成功'); fetchData() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '仓库编码', dataIndex: 'warehouseCode', width: 110 },
    { title: '仓库名称', dataIndex: 'warehouseName', width: 150 },
    { title: '地址', dataIndex: 'address', width: 200 },
    { title: '负责人', dataIndex: 'manager', width: 100 },
    { title: '联系电话', dataIndex: 'phone', width: 130 },
    { title: '总面积(m²)', dataIndex: 'totalArea', width: 110 },
    { title: '已用面积(m²)', dataIndex: 'usedArea', width: 120 },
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
        <h2>仓库管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => openModal()}>新增仓库</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space>
          <Input placeholder="搜索仓库名称/编码" prefix={<SearchOutlined />} value={keyword}
                 onChange={e => setKeyword(e.target.value)} style={{ width: 220 }} allowClear />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1100 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
      <Modal title={editRecord ? '编辑仓库' : '新增仓库'} open={modalOpen} onOk={handleSave}
             onCancel={() => setModalOpen(false)} width={560} okText="保存">
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="warehouseCode" label="仓库编码" rules={[{ required: true }]}>
            <Input placeholder="如 WH001" disabled={!!editRecord} />
          </Form.Item>
          <Form.Item name="warehouseName" label="仓库名称" rules={[{ required: true }]}>
            <Input placeholder="仓库名称" />
          </Form.Item>
          <Form.Item name="address" label="地址"><Input placeholder="仓库地址" /></Form.Item>
          <Form.Item name="manager" label="负责人"><Input placeholder="负责人" /></Form.Item>
          <Form.Item name="phone" label="联系电话"><Input placeholder="联系电话" /></Form.Item>
          <Form.Item name="totalArea" label="总面积(m²)">
            <InputNumber placeholder="总面积" min={0} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default WarehouseList

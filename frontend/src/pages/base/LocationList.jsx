import React, { useState, useEffect } from 'react'
import { Table, Button, Space, Select, Card, Modal, Form, Input, InputNumber, Tag, message, Popconfirm } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import { warehouseApi } from '../../utils/api'

const statusMap = { 0: { text: '停用', color: 'red' }, 1: { text: '空闲', color: 'green' }, 2: { text: '占用', color: 'blue' }, 3: { text: '满载', color: 'orange' } }

const LocationList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [warehouses, setWarehouses] = useState([])
  const [warehouseId, setWarehouseId] = useState(undefined)
  const [zoneFilter, setZoneFilter] = useState(undefined)
  const [modalOpen, setModalOpen] = useState(false)
  const [editRecord, setEditRecord] = useState(null)
  const [form] = Form.useForm()

  useEffect(() => { warehouseApi.listAll().then(res => setWarehouses(res.data || [])) }, [])
  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await warehouseApi.listLocations({ ...params, warehouseId, zone: zoneFilter })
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
        await warehouseApi.updateLocation(editRecord.id, values)
        message.success('更新成功')
      } else {
        await warehouseApi.createLocation(values)
        message.success('创建成功')
      }
      setModalOpen(false)
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleDelete = async (id) => {
    try { await warehouseApi.deleteLocation(id); message.success('删除成功'); fetchData() } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '库位编码', dataIndex: 'locationCode', width: 130 },
    { title: '仓库ID', dataIndex: 'warehouseId', width: 80 },
    { title: '区域', dataIndex: 'zoneName', width: 80 },
    { title: '类型', dataIndex: 'zoneType', width: 80,
      render: v => ({ A: '高频(A)', B: '中频(B)', C: '低频(C)' }[v] || v) },
    { title: '货架号', dataIndex: 'shelfNo', width: 80 },
    { title: '层号', dataIndex: 'layerNo', width: 70 },
    { title: '位号', dataIndex: 'positionNo', width: 70 },
    { title: '容量', dataIndex: 'capacity', width: 80 },
    { title: '已用', dataIndex: 'usedCapacity', width: 80 },
    { title: '使用率', width: 90, render: (_, r) => `${r.capacity > 0 ? Math.round(r.usedCapacity / r.capacity * 100) : 0}%` },
    { title: '状态', dataIndex: 'status', width: 80,
      render: s => <Tag color={statusMap[s]?.color}>{statusMap[s]?.text}</Tag> },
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
        <h2>库位管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => openModal()}>新增库位</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Select placeholder="选择仓库" value={warehouseId} onChange={v => setWarehouseId(v)}
                  style={{ width: 180 }} allowClear options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
          <Select placeholder="区域筛选" value={zoneFilter} onChange={v => setZoneFilter(v)}
                  style={{ width: 120 }} allowClear options={[{ value: 'A区', label: 'A区' }, { value: 'B区', label: 'B区' }, { value: 'C区', label: 'C区' }]} />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1100 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
      <Modal title={editRecord ? '编辑库位' : '新增库位'} open={modalOpen} onOk={handleSave}
             onCancel={() => setModalOpen(false)} width={560} okText="保存">
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="warehouseId" label="仓库" rules={[{ required: true }]}>
            <Select placeholder="选择仓库" options={warehouses.map(w => ({ value: w.id, label: w.warehouseName }))} />
          </Form.Item>
          <Form.Item name="locationCode" label="库位编码" rules={[{ required: true }]}>
            <Input placeholder="如 A-01-01-01" />
          </Form.Item>
          <Form.Item name="zoneName" label="区域名称"><Input placeholder="如 A区" /></Form.Item>
          <Form.Item name="zoneType" label="区域类型">
            <Select placeholder="选择类型" options={[
              { value: 'A', label: 'A-高频' }, { value: 'B', label: 'B-中频' }, { value: 'C', label: 'C-低频' },
            ]} />
          </Form.Item>
          <Space>
            <Form.Item name="shelfNo" label="货架号"><InputNumber min={1} /></Form.Item>
            <Form.Item name="layerNo" label="层号"><InputNumber min={1} /></Form.Item>
            <Form.Item name="positionNo" label="位号"><InputNumber min={1} /></Form.Item>
          </Space>
          <Form.Item name="capacity" label="容量"><InputNumber min={0} style={{ width: '100%' }} /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default LocationList

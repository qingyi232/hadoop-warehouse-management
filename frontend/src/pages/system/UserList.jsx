import React, { useState, useEffect } from 'react'
import { Table, Button, Space, Input, Select, Card, Modal, Form, Tag, message, Popconfirm, Switch } from 'antd'
import { PlusOutlined, SearchOutlined, EditOutlined, DeleteOutlined, KeyOutlined } from '@ant-design/icons'
import { userApi } from '../../utils/api'
import dayjs from 'dayjs'

const roleMap = { ADMIN: { text: '管理员', color: 'red' }, MANAGER: { text: '经理', color: 'blue' }, OPERATOR: { text: '操作员', color: 'green' } }

const UserList = () => {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [total, setTotal] = useState(0)
  const [params, setParams] = useState({ page: 1, size: 10 })
  const [keyword, setKeyword] = useState('')
  const [roleFilter, setRoleFilter] = useState(undefined)
  const [modalOpen, setModalOpen] = useState(false)
  const [pwdModalOpen, setPwdModalOpen] = useState(false)
  const [editRecord, setEditRecord] = useState(null)
  const [resetUserId, setResetUserId] = useState(null)
  const [form] = Form.useForm()
  const [pwdForm] = Form.useForm()

  useEffect(() => { fetchData() }, [params])

  const fetchData = async () => {
    setLoading(true)
    try {
      const res = await userApi.list({ ...params, username: keyword || undefined, role: roleFilter })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const openModal = (record = null) => {
    setEditRecord(record)
    if (record) { form.setFieldsValue({ ...record, password: '' }) } else { form.resetFields() }
    setModalOpen(true)
  }

  const handleSave = async () => {
    try {
      const values = await form.validateFields()
      if (editRecord) {
        await userApi.update(editRecord.id, values)
        message.success('更新成功')
      } else {
        await userApi.create(values)
        message.success('创建成功')
      }
      setModalOpen(false)
      fetchData()
    } catch (err) { /* handled */ }
  }

  const handleDelete = async (id) => {
    try { await userApi.delete(id); message.success('删除成功'); fetchData() } catch (err) { /* handled */ }
  }

  const handleStatusChange = async (id, checked) => {
    try { await userApi.updateStatus(id, checked ? 1 : 0); message.success('状态更新成功'); fetchData() } catch (err) { /* handled */ }
  }

  const handleResetPassword = async () => {
    try {
      const values = await pwdForm.validateFields()
      await userApi.resetPassword(resetUserId, values.password)
      message.success('密码重置成功')
      setPwdModalOpen(false)
    } catch (err) { /* handled */ }
  }

  const columns = [
    { title: '用户名', dataIndex: 'username', width: 120 },
    { title: '姓名', dataIndex: 'realName', width: 100 },
    { title: '手机', dataIndex: 'phone', width: 130 },
    { title: '邮箱', dataIndex: 'email', width: 180 },
    { title: '角色', dataIndex: 'role', width: 100,
      render: r => <Tag color={roleMap[r]?.color}>{roleMap[r]?.text || r}</Tag> },
    { title: '状态', dataIndex: 'status', width: 80,
      render: (s, r) => <Switch size="small" checked={s === 1} onChange={c => handleStatusChange(r.id, c)} /> },
    { title: '创建时间', dataIndex: 'createTime', width: 170,
      render: t => t ? dayjs(t).format('YYYY-MM-DD HH:mm:ss') : '-' },
    { title: '操作', key: 'action', width: 200, fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="link" icon={<EditOutlined />} onClick={() => openModal(r)}>编辑</Button>
          <Button type="link" icon={<KeyOutlined />} onClick={() => { setResetUserId(r.id); pwdForm.resetFields(); setPwdModalOpen(true) }}>重置密码</Button>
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
        <h2>用户管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => openModal()}>新增用户</Button>
      </div>
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input placeholder="搜索用户名" prefix={<SearchOutlined />} value={keyword}
                 onChange={e => setKeyword(e.target.value)} style={{ width: 180 }} allowClear />
          <Select placeholder="角色筛选" value={roleFilter} onChange={v => setRoleFilter(v)}
                  style={{ width: 120 }} allowClear options={Object.entries(roleMap).map(([k, v]) => ({ value: k, label: v.text }))} />
          <Button type="primary" onClick={() => setParams({ ...params, page: 1 })}>查询</Button>
        </Space>
      </Card>
      <Card>
        <Table columns={columns} dataSource={data} rowKey="id" loading={loading} scroll={{ x: 1100 }}
               pagination={{ current: params.page, pageSize: params.size, total, showSizeChanger: true,
                 showTotal: t => `共 ${t} 条`, onChange: (page, size) => setParams({ page, size }) }} />
      </Card>
      <Modal title={editRecord ? '编辑用户' : '新增用户'} open={modalOpen} onOk={handleSave}
             onCancel={() => setModalOpen(false)} width={480} okText="保存">
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="username" label="用户名" rules={[{ required: true }]}>
            <Input placeholder="用户名" disabled={!!editRecord} />
          </Form.Item>
          {!editRecord && (
            <Form.Item name="password" label="密码" rules={[{ required: true, min: 6, message: '密码至少6位' }]}>
              <Input.Password placeholder="密码" />
            </Form.Item>
          )}
          <Form.Item name="realName" label="姓名"><Input placeholder="真实姓名" /></Form.Item>
          <Form.Item name="phone" label="手机"><Input placeholder="手机号" /></Form.Item>
          <Form.Item name="email" label="邮箱"><Input placeholder="邮箱" /></Form.Item>
          <Form.Item name="role" label="角色" rules={[{ required: true }]}>
            <Select placeholder="选择角色" options={Object.entries(roleMap).map(([k, v]) => ({ value: k, label: v.text }))} />
          </Form.Item>
        </Form>
      </Modal>
      <Modal title="重置密码" open={pwdModalOpen} onOk={handleResetPassword}
             onCancel={() => setPwdModalOpen(false)} okText="确认重置">
        <Form form={pwdForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="password" label="新密码" rules={[{ required: true, min: 6, message: '密码至少6位' }]}>
            <Input.Password placeholder="输入新密码" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}

export default UserList

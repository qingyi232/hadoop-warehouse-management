import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Form, Input, Button, message } from 'antd'
import { UserOutlined, LockOutlined, DatabaseOutlined } from '@ant-design/icons'
import { authApi } from '../utils/api'

const Login = () => {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const res = await authApi.login(values)
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify({
        username: res.data.username,
        realName: res.data.realName,
        role: res.data.role,
      }))
      message.success('登录成功')
      navigate('/dashboard')
    } catch (err) {
      // error handled by interceptor
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-container">
      <div className="login-left">
        <div className="login-deco" />
        <div className="login-deco2" />
        <h2>仓库管理系统</h2>
        <div className="login-subtitle">HADOOP WAREHOUSE MANAGEMENT</div>
      </div>
      <div className="login-right">
        <div className="login-card">
          <div className="login-logo">
            <DatabaseOutlined style={{ fontSize: 24, color: '#c9a96e' }} />
          </div>
          <h1>欢迎登录</h1>
          <p>基于Hadoop的智能仓储管理平台</p>
          <Form name="login" onFinish={onFinish} size="large" autoComplete="off">
            <Form.Item name="username" rules={[{ required: true, message: '请输入用户名' }]}>
              <Input prefix={<UserOutlined style={{ color: '#94a3b8' }} />} placeholder="用户名"
                     style={{ height: 46 }} />
            </Form.Item>
            <Form.Item name="password" rules={[{ required: true, message: '请输入密码' }]}>
              <Input.Password prefix={<LockOutlined style={{ color: '#94a3b8' }} />} placeholder="密码"
                              style={{ height: 46 }} />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" loading={loading} block
                      style={{ height: 46, fontSize: 15 }}>
                登 录
              </Button>
            </Form.Item>
          </Form>
          <div style={{ textAlign: 'center', color: '#94a3b8', fontSize: 12, lineHeight: 1.8 }}>
            admin / admin123 &nbsp;|&nbsp; manager / admin123 &nbsp;|&nbsp; operator / admin123
          </div>
        </div>
      </div>
    </div>
  )
}

export default Login

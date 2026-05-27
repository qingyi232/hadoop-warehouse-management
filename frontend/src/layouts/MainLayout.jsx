import React, { useState, useEffect } from 'react'
import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { Layout, Menu, Avatar, Dropdown, Space, Typography } from 'antd'
import {
  DashboardOutlined, ImportOutlined, ExportOutlined, DatabaseOutlined,
  AuditOutlined, ShopOutlined, AppstoreOutlined, EnvironmentOutlined,
  UserOutlined, LogoutOutlined, MenuFoldOutlined, MenuUnfoldOutlined,
  CloudServerOutlined, BarChartOutlined, UnorderedListOutlined, FileTextOutlined,
} from '@ant-design/icons'

const { Header, Sider, Content } = Layout
const { Text } = Typography

const MainLayout = () => {
  const [collapsed, setCollapsed] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const [userInfo, setUserInfo] = useState({})

  useEffect(() => {
    const info = localStorage.getItem('userInfo')
    if (info) setUserInfo(JSON.parse(info))
  }, [])

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    navigate('/login')
  }

  const menuItems = [
    { key: '/dashboard', icon: <DashboardOutlined />, label: '数据驾驶舱' },
    {
      key: 'business', icon: <DatabaseOutlined />, label: '业务管理',
      children: [
        { key: '/inbound', icon: <ImportOutlined />, label: '入库管理' },
        { key: '/outbound', icon: <ExportOutlined />, label: '出库管理' },
        { key: '/inventory', icon: <DatabaseOutlined />, label: '库存查询' },
        { key: '/stock-check', icon: <AuditOutlined />, label: '库存盘点' },
      ]
    },
    {
      key: 'base', icon: <AppstoreOutlined />, label: '基础数据',
      children: [
        { key: '/products', icon: <ShopOutlined />, label: '商品管理' },
        { key: '/warehouses', icon: <EnvironmentOutlined />, label: '仓库管理' },
        { key: '/locations', icon: <EnvironmentOutlined />, label: '库位管理' },
      ]
    },
    {
      key: 'hadoop', icon: <CloudServerOutlined />, label: 'Hadoop平台',
      children: [
        { key: '/hadoop-status', icon: <CloudServerOutlined />, label: '集群状态' },
        { key: '/hbase-flows', icon: <UnorderedListOutlined />, label: 'HBase流水' },
        { key: '/reports', icon: <FileTextOutlined />, label: '报表管理' },
      ]
    },
    {
      key: 'system', icon: <UserOutlined />, label: '系统管理',
      children: [
        { key: '/users', icon: <UserOutlined />, label: '用户管理' },
      ]
    },
  ]

  const dropdownItems = [
    { key: 'logout', icon: <LogoutOutlined />, label: '退出登录', onClick: handleLogout }
  ]

  const selectedKey = '/' + location.pathname.split('/').filter(Boolean)[0]

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed} theme="dark" width={230}
             style={{ overflow: 'auto', height: '100vh', position: 'fixed', left: 0, top: 0, bottom: 0,
                      background: '#1b2a4a' }}>
        <div style={{ height: 64, display: 'flex', alignItems: 'center', justifyContent: collapsed ? 'center' : 'flex-start',
                      padding: collapsed ? 0 : '0 20px', borderBottom: '1px solid rgba(255,255,255,0.08)' }}>
          <div style={{ width: 34, height: 34, background: 'rgba(201,169,110,0.2)', borderRadius: 8,
                        display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
            <DatabaseOutlined style={{ fontSize: 18, color: '#c9a96e' }} />
          </div>
          {!collapsed && <span style={{ color: 'rgba(255,255,255,0.9)', fontSize: 15, fontWeight: 600,
                                         marginLeft: 12, letterSpacing: 1 }}>
            仓库管理系统
          </span>}
        </div>
        <Menu theme="dark" mode="inline" selectedKeys={[selectedKey]}
              defaultOpenKeys={['business', 'base', 'hadoop', 'system']}
              items={menuItems} onClick={({ key }) => navigate(key)}
              style={{ borderRight: 'none', marginTop: 8 }} />
      </Sider>
      <Layout style={{ marginLeft: collapsed ? 80 : 230, transition: 'all 0.2s' }}>
        <Header style={{ padding: '0 28px', background: '#fff', display: 'flex',
                         alignItems: 'center', justifyContent: 'space-between',
                         borderBottom: '1px solid #e8ecf1', position: 'sticky', top: 0, zIndex: 10, height: 56 }}>
          <div style={{ cursor: 'pointer', fontSize: 18, color: '#64748b' }} onClick={() => setCollapsed(!collapsed)}>
            {collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
          </div>
          <Dropdown menu={{ items: dropdownItems }} placement="bottomRight">
            <Space style={{ cursor: 'pointer' }}>
              <Avatar size={32} style={{ backgroundColor: '#1b2a4a', fontSize: 13 }}>
                {(userInfo.realName || userInfo.username || '用')[0]}
              </Avatar>
              <Text style={{ color: '#1a202c', fontWeight: 500 }}>{userInfo.realName || userInfo.username || '用户'}</Text>
            </Space>
          </Dropdown>
        </Header>
        <Content style={{ margin: 20, padding: 24, background: '#f4f6f9', minHeight: 'calc(100vh - 96px)' }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}

export default MainLayout

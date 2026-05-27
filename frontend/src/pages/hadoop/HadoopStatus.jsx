import React, { useState, useEffect } from 'react'
import { Card, Row, Col, Tag, Descriptions, Spin, Button, Table, message, Breadcrumb, Input } from 'antd'
import { CloudServerOutlined, DatabaseOutlined, HddOutlined, ReloadOutlined, FolderOutlined, FileOutlined } from '@ant-design/icons'
import { hadoopApi } from '../../utils/api'

const HadoopStatus = () => {
  const [status, setStatus] = useState({})
  const [loading, setLoading] = useState(true)
  const [hdfsFiles, setHdfsFiles] = useState([])
  const [hdfsPath, setHdfsPath] = useState('/warehouse')
  const [hdfsLoading, setHdfsLoading] = useState(false)
  const [fileContent, setFileContent] = useState(null)
  const [contentModalPath, setContentModalPath] = useState('')

  useEffect(() => { fetchStatus(); fetchHdfsFiles('/warehouse') }, [])

  const fetchStatus = async () => {
    setLoading(true)
    try {
      const res = await hadoopApi.getStatus()
      setStatus(res.data || {})
    } catch (err) { /* handled */ } finally { setLoading(false) }
  }

  const fetchHdfsFiles = async (path) => {
    setHdfsLoading(true)
    setHdfsPath(path)
    try {
      const res = await hadoopApi.listHdfsFiles(path)
      setHdfsFiles(res.data || [])
    } catch (err) { /* handled */ } finally { setHdfsLoading(false) }
  }

  const handleReadFile = async (path) => {
    try {
      const res = await hadoopApi.readHdfsFile(path)
      setFileContent(res.data)
      setContentModalPath(path)
    } catch (err) { message.error('读取文件失败') }
  }

  const navigateUp = () => {
    const parts = hdfsPath.split('/').filter(Boolean)
    if (parts.length > 1) {
      parts.pop()
      fetchHdfsFiles('/' + parts.join('/'))
    }
  }

  const hdfsColumns = [
    { title: '名称', dataIndex: 'name', render: (name, r) => (
      <span style={{ cursor: r.isDirectory ? 'pointer' : 'default', color: r.isDirectory ? '#1b2a4a' : '#1a202c' }}
            onClick={() => r.isDirectory ? fetchHdfsFiles(r.path.replace(status.hdfsUri || '', '')) : handleReadFile(r.path.replace(status.hdfsUri || '', ''))}>
        {r.isDirectory ? <FolderOutlined style={{ marginRight: 6, color: '#c9a96e' }} /> : <FileOutlined style={{ marginRight: 6, color: '#94a3b8' }} />}
        {name}
      </span>
    )},
    { title: '类型', width: 80, render: (_, r) => r.isDirectory ? '目录' : '文件' },
    { title: '大小', dataIndex: 'size', width: 100, render: v => v > 0 ? `${(v / 1024).toFixed(1)} KB` : '-' },
    { title: '副本数', dataIndex: 'replication', width: 80 },
  ]

  if (loading) return <div style={{ textAlign: 'center', padding: 100 }}><Spin size="large" /></div>

  return (
    <div>
      <div className="page-header">
        <h2>Hadoop集群状态</h2>
        <Button icon={<ReloadOutlined />} onClick={fetchStatus}>刷新</Button>
      </div>

      <Row gutter={16}>
        <Col xs={24} md={8}>
          <Card>
            <div style={{ textAlign: 'center' }}>
              <DatabaseOutlined style={{ fontSize: 40, color: status.hbaseConnected ? '#0d9488' : '#e76f51' }} />
              <h3 style={{ margin: '12px 0 4px' }}>HBase</h3>
              <Tag color={status.hbaseConnected ? 'green' : 'red'}>{status.hbaseConnected ? '已连接' : '未连接'}</Tag>
              {status.hbaseConnected && (
                <div style={{ marginTop: 12, fontSize: 13, color: '#666' }}>
                  <div>集群ID: {status.hbaseClusterId}</div>
                  <div>RegionServer: {status.hbaseRegionServers} 个</div>
                </div>
              )}
              {status.hbaseError && <div style={{ color: '#e76f51', fontSize: 12, marginTop: 8 }}>{status.hbaseError}</div>}
            </div>
          </Card>
        </Col>
        <Col xs={24} md={8}>
          <Card>
            <div style={{ textAlign: 'center' }}>
              <HddOutlined style={{ fontSize: 40, color: status.hdfsConnected ? '#0d9488' : '#e76f51' }} />
              <h3 style={{ margin: '12px 0 4px' }}>HDFS</h3>
              <Tag color={status.hdfsConnected ? 'green' : 'red'}>{status.hdfsConnected ? '已连接' : '未连接'}</Tag>
              {status.hdfsConnected && (
                <div style={{ marginTop: 12, fontSize: 13, color: '#666' }}>
                  <div>URI: {status.hdfsUri}</div>
                  <div>总容量: {status.hdfsTotalGB} GB</div>
                  <div>已用: {status.hdfsUsedGB} GB ({status.hdfsUsageRate})</div>
                  <div>剩余: {status.hdfsRemainingGB} GB</div>
                </div>
              )}
              {status.hdfsError && <div style={{ color: '#e76f51', fontSize: 12, marginTop: 8 }}>{status.hdfsError}</div>}
            </div>
          </Card>
        </Col>
        <Col xs={24} md={8}>
          <Card>
            <div style={{ textAlign: 'center' }}>
              <CloudServerOutlined style={{ fontSize: 40, color: '#1b2a4a' }} />
              <h3 style={{ margin: '12px 0 4px' }}>Kafka</h3>
              <Tag color="blue">消息队列</Tag>
              <div style={{ marginTop: 12, fontSize: 13, color: '#666' }}>
                <div>服务器: {status.kafkaBootstrapServers || '-'}</div>
                <div>Topics: {status.kafkaTopicCount || 0}</div>
                {(status.kafkaTopics || []).map((t, idx) => (
                  <div key={idx}>{t.name} ({t.description})</div>
                ))}
              </div>
            </div>
          </Card>
        </Col>
      </Row>

      <Card title="HDFS文件浏览器" style={{ marginTop: 16 }}
            extra={<Button size="small" onClick={navigateUp} disabled={hdfsPath === '/'}>上级目录</Button>}>
        <div style={{ marginBottom: 12, color: '#666' }}>
          <Breadcrumb>
            {hdfsPath.split('/').filter(Boolean).map((part, idx, arr) => (
              <Breadcrumb.Item key={idx}>
                <a onClick={() => fetchHdfsFiles('/' + arr.slice(0, idx + 1).join('/'))}>{part}</a>
              </Breadcrumb.Item>
            ))}
          </Breadcrumb>
        </div>
        <Table columns={hdfsColumns} dataSource={hdfsFiles} rowKey="path" loading={hdfsLoading}
               pagination={false} size="small" />
      </Card>

      {fileContent && (
        <Card title={`文件内容: ${contentModalPath}`} style={{ marginTop: 16 }}
              extra={<Button size="small" onClick={() => setFileContent(null)}>关闭</Button>}>
          <pre style={{ maxHeight: 400, overflow: 'auto', background: '#f8f9fb', padding: 16, borderRadius: 8, fontSize: 12, border: '1px solid #e8ecf1' }}>
            {typeof fileContent === 'string' ? fileContent : JSON.stringify(JSON.parse(fileContent), null, 2)}
          </pre>
        </Card>
      )}
    </div>
  )
}

export default HadoopStatus

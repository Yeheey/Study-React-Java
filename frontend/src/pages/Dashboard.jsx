import { Card, Row, Col, Statistic, Spin } from 'antd'
import { TeamOutlined, UserOutlined, SafetyOutlined, BookOutlined } from '@ant-design/icons'
import { useEffect, useState } from 'react'
import { getDashboardStats } from '../api/dashboard'

export default function Dashboard() {
  const [stats, setStats] = useState({ studentCount: 0, userCount: 0, roleCount: 0, dictCount: 0 })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getDashboardStats()
      .then((data) => setStats(data))
      .catch(() => {})
      .finally(() => setLoading(false))
  }, [])

  return (
    <div>
      <h2 style={{ marginBottom: 24 }}>仪表盘</h2>
      <Spin spinning={loading}>
        <Row gutter={16}>
          <Col span={6}>
            <Card>
              <Statistic title="学生总数" value={stats.studentCount} prefix={<TeamOutlined />} />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic title="用户总数" value={stats.userCount} prefix={<UserOutlined />} />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic title="角色总数" value={stats.roleCount} prefix={<SafetyOutlined />} />
            </Card>
          </Col>
          <Col span={6}>
            <Card>
              <Statistic title="字典总数" value={stats.dictCount} prefix={<BookOutlined />} />
            </Card>
          </Col>
        </Row>
      </Spin>
    </div>
  )
}

import { useState, useEffect } from 'react'
import AdminLayout from '../../components/admin/AdminLayout'
import { getDashboard } from '../../api/admin'

export default function DashboardPage() {
  const [stats, setStats]   = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getDashboard().then(r => setStats(r.data.data)).finally(() => setLoading(false))
  }, [])

  if (loading) return <AdminLayout title="Dashboard"><div className="loading-center"><div className="spinner"></div></div></AdminLayout>

  const cards = [
    { label: 'Total Tests',    value: stats?.totalTests    ?? 0, icon: '📝' },
    { label: 'Active Tests',   value: stats?.activeTests   ?? 0, icon: '✅' },
    { label: 'Questions',      value: stats?.totalQuestions ?? 0, icon: '❓' },
    { label: 'Students',       value: stats?.totalStudents ?? 0, icon: '👥' },
    { label: 'Categories',     value: stats?.totalCategories ?? 0, icon: '🗂' },
    { label: 'Attempts',       value: stats?.totalAttempts  ?? 0, icon: '🎯' },
  ]

  return (
    <AdminLayout title="Dashboard">
      <div className="page-header"><h1 className="page-title">Dashboard</h1></div>
      <div className="stats-grid">
        {cards.map(c => (
          <div key={c.label} className="stat-card">
            <div style={{fontSize:'2rem'}}>{c.icon}</div>
            <div className="stat-value">{c.value}</div>
            <div className="stat-label">{c.label}</div>
          </div>
        ))}
      </div>
      <div className="card">
        <div className="card-header"><span className="card-title">Quick Start</span></div>
        <p className="text-muted">Use the sidebar to manage categories, questions, tests, and view student results.</p>
      </div>
    </AdminLayout>
  )
}

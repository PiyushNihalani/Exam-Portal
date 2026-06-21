import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { getAvailableTests } from '../../api/student'
import { useAuth } from '../../context/AuthContext'
import Topbar from '../../components/common/Topbar'

const statusBadge = s => ({
  NOT_STARTED: <span className="badge badge-info">Not Started</span>,
  IN_PROGRESS: <span className="badge badge-warning">In Progress</span>,
  COMPLETED:   <span className="badge badge-success">Completed</span>,
}[s] || null)

export default function StudentTestsPage() {
  const { logout } = useAuth()
  const navigate   = useNavigate()
  const [tests, setTests]     = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getAvailableTests().then(r => setTests(r.data.data?.content || [])).finally(() => setLoading(false))
  }, [])

  const handleAction = async t => {
    if (t.status === 'COMPLETED') {
      navigate(`/student/result/${t.studentTestUuid || t.uuid}`)
    } else {
      navigate(`/student/exam/${t.uuid}`)
    }
  }

  return (
    <div className="page-wrapper">
      <Topbar title="My Tests" />
      <main style={{padding:'2rem', maxWidth:'900px', margin:'0 auto'}}>
        <div className="page-header">
          <h1 className="page-title">Available Tests</h1>
          <button className="btn btn-outline" onClick={() => { logout(); navigate('/login') }}>Logout</button>
        </div>
        {loading ? (
          <div className="loading-center"><div className="spinner"></div></div>
        ) : tests.length === 0 ? (
          <div className="card empty-state">
            <div className="empty-state-icon">📭</div>
            <p>No tests available at the moment.</p>
          </div>
        ) : (
          <div style={{display:'grid', gap:'1rem'}}>
            {tests.map(t => (
              <div key={t.uuid} className="card">
                <div className="flex items-center justify-between">
                  <div>
                    <h2 style={{fontWeight:600, marginBottom:'0.25rem'}}>{t.name}</h2>
                    <div className="flex gap-3" style={{color:'var(--text-muted)', fontSize:'0.875rem', flexWrap:'wrap'}}>
                      <span>⏱ {t.durationMinutes} minutes</span>
                      <span>📊 {t.totalMarks} marks</span>
                      <span>❓ {t.questionCount} questions</span>
                      {t.status === 'COMPLETED' && <span>✅ Score: <strong>{t.score}</strong>/{t.totalMarks}</span>}
                    </div>
                  </div>
                  <div className="flex gap-2 items-center">
                    {statusBadge(t.status)}
                    <button
                      className={`btn ${t.status === 'COMPLETED' ? 'btn-outline' : t.status === 'IN_PROGRESS' ? 'btn-success' : 'btn-primary'}`}
                      onClick={() => handleAction(t)}>
                      {t.status === 'COMPLETED' ? 'View Result' : t.status === 'IN_PROGRESS' ? '▶ Resume' : 'Start Test'}
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}

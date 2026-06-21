import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getResult } from '../../api/student'

export default function ResultPage() {
  const { studentTestUuid } = useParams()
  const navigate = useNavigate()
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getResult(studentTestUuid).then(r => setResult(r.data.data)).finally(() => setLoading(false))
  }, [studentTestUuid])

  if (loading) return <div className="loading-center" style={{minHeight:'100vh'}}><div className="spinner"></div></div>
  if (!result) return <div className="loading-center"><p>Result not found.</p></div>

  const pct = result.totalMarks > 0 ? Math.round((result.score / result.totalMarks) * 100) : 0
  const passed = pct >= 40

  return (
    <div style={{minHeight:'100vh', background:'var(--bg)', padding:'2rem'}}>
      <div style={{maxWidth:'760px', margin:'0 auto'}}>
        <div className="card" style={{textAlign:'center', marginBottom:'1.5rem'}}>
          <div style={{fontSize:'3rem', marginBottom:'0.5rem'}}>{passed ? '🏆' : '📉'}</div>
          <h1 style={{fontSize:'1.5rem', fontWeight:700}}>{result.testName}</h1>
          <div style={{fontSize:'3rem', fontWeight:800, color: passed ? 'var(--success)' : 'var(--danger)', margin:'0.5rem 0'}}>
            {result.score} <span style={{fontSize:'1.5rem', color:'var(--text-muted)'}}>/ {result.totalMarks}</span>
          </div>
          <p style={{fontSize:'1.1rem', color: passed ? 'var(--success)' : 'var(--danger)', fontWeight:600}}>
            {pct}% — {passed ? 'Passed ✅' : 'Failed ❌'}
          </p>
          <div className="flex gap-3 mt-3" style={{justifyContent:'center', flexWrap:'wrap'}}>
            <span className="badge badge-success">✓ Correct: {result.correctAnswers}</span>
            <span className="badge badge-danger">✗ Wrong: {result.totalQuestions - result.correctAnswers}</span>
            <span className="badge badge-info">Total: {result.totalQuestions} questions</span>
          </div>
          <button className="btn btn-primary mt-4" onClick={() => navigate('/student/tests')}>← Back to Tests</button>
        </div>

        <div className="card">
          <h2 style={{fontWeight:600, marginBottom:'1rem'}}>Answer Review</h2>
          {result.answers.map((a, i) => (
            <div key={i} style={{padding:'1rem', border:'1px solid var(--border)', borderRadius:'var(--radius)', marginBottom:'0.75rem', borderLeft:`4px solid ${a.isCorrect ? 'var(--success)' : 'var(--danger)'}`}}>
              <p style={{fontWeight:500, marginBottom:'0.5rem'}}>{i+1}. {a.questionText}</p>
              <div className="flex gap-3" style={{flexWrap:'wrap', fontSize:'0.875rem'}}>
                <span>Your answer: <strong className={a.isCorrect ? 'result-correct' : 'result-incorrect'}>{a.selectedAnswer}</strong></span>
                {!a.isCorrect && <span>Correct: <strong className="result-correct">{a.correctAnswer}</strong></span>}
                <span>Marks: <strong>{a.marksAwarded}</strong></span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

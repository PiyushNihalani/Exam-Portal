import { useState, useEffect, useRef, useCallback } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { startTest, ping as pingApi, submitTest } from '../../api/student'

export default function ExamPage() {
  const { testUuid } = useParams()
  const navigate     = useNavigate()

  const [data, setData]             = useState(null)
  const [currentQ, setCurrentQ]     = useState(0)
  const [answers, setAnswers]       = useState({})   // testQuestionUuid -> AnswerOption
  const [remaining, setRemaining]   = useState(0)
  const [loading, setLoading]       = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [confirmModal, setConfirm]  = useState(false)
  const stUuid = useRef(null)
  const loadedTestUuidRef = useRef(null)
  const remainingRef = useRef(0)
  const answersRef = useRef({})
  const submittingRef = useRef(false)
  const deadlineRef = useRef(null)
  const autoSubmitTriggeredRef = useRef(false)

  useEffect(() => {
    answersRef.current = answers
  }, [answers])

  useEffect(() => {
    submittingRef.current = submitting
  }, [submitting])

  const doSubmit = useCallback(async () => {
    if (!stUuid.current || submittingRef.current) return
    autoSubmitTriggeredRef.current = true
    submittingRef.current = true
    setSubmitting(true)
    const payload = {
      answers: Object.entries(answersRef.current).map(([uuid, opt]) => ({
        testQuestionUuid: uuid, selectedAnswer: opt
      }))
    }
    try {
      const response = await submitTest(stUuid.current, payload)
      const resultUuid = response.data?.data?.studentTestUuid || stUuid.current
      navigate(`/student/result/${resultUuid}`)
    } catch(e) {
      alert(e.response?.data?.message || 'Submission error')
      autoSubmitTriggeredRef.current = false
      submittingRef.current = false
      setSubmitting(false)
    }
  }, [navigate])

  // Load test
  useEffect(() => {
    if (loadedTestUuidRef.current === testUuid) return
    loadedTestUuidRef.current = testUuid
    autoSubmitTriggeredRef.current = false
    setLoading(true)

    startTest(testUuid).then(r => {
      const d = r.data.data
      if (d.completed) {
        navigate(`/student/result/${d.studentTestUuid || testUuid}`)
        return
      }

      setData(d)
      stUuid.current = d.studentTestUuid
      setRemaining(d.remainingTimeSeconds)
      remainingRef.current = d.remainingTimeSeconds
      deadlineRef.current = Date.now() + (d.remainingTimeSeconds * 1000)
      // Pre-fill saved answers
      const saved = {}
      d.questions.forEach(q => { if (q.selectedAnswer) saved[q.uuid] = q.selectedAnswer })
      setAnswers(saved)
      answersRef.current = saved
    }).catch(e => {
      alert(e.response?.data?.message || 'Could not load test')
      navigate('/student/tests')
    }).finally(() => setLoading(false))
  }, [navigate, testUuid])

  // Countdown
  useEffect(() => {
    if (!data || deadlineRef.current == null) return

    const syncRemaining = () => {
      const next = Math.max(0, Math.ceil((deadlineRef.current - Date.now()) / 1000))
      remainingRef.current = next
      setRemaining(prev => (prev === next ? prev : next))
    }

    syncRemaining()
    const id = setInterval(() => {
      syncRemaining()
    }, 1000)
    return () => clearInterval(id)
  }, [data])

  useEffect(() => {
    if (!data || remaining > 0 || autoSubmitTriggeredRef.current || submittingRef.current) return
    autoSubmitTriggeredRef.current = true
    doSubmit()
  }, [data, doSubmit, remaining])

  // Ping every 30s
  useEffect(() => {
    if (!data) return
    const id = setInterval(() => {
      if (stUuid.current && remainingRef.current > 0 && !submittingRef.current) {
        pingApi(stUuid.current, remainingRef.current)
      }
    }, 30000)
    return () => clearInterval(id)
  }, [data])

  const fmt = s => {
    const m = Math.floor(s / 60), sec = s % 60
    return `${String(m).padStart(2,'0')}:${String(sec).padStart(2,'0')}`
  }

  if (loading) return <div className="loading-center" style={{minHeight:'100vh'}}><div className="spinner"></div></div>
  if (!data)   return null

  const q = data.questions[currentQ]
  const opts = [
    { key: 'OPTION_A', label: 'A', text: q.optionA },
    { key: 'OPTION_B', label: 'B', text: q.optionB },
    { key: 'OPTION_C', label: 'C', text: q.optionC },
    { key: 'OPTION_D', label: 'D', text: q.optionD },
  ]
  const answeredCount = Object.keys(answers).length

  return (
    <div className="page-wrapper">
      {/* Top bar */}
      <div className="topbar">
        <span className="topbar-title">{data.testName}</span>
        <div className="flex gap-3 items-center">
          <span className="text-muted" style={{fontSize:'0.875rem'}}>Q {currentQ+1}/{data.questions.length}</span>
          <span className={`timer ${remaining < 120 ? 'danger' : ''}`}>{fmt(remaining)}</span>
          <button className="btn btn-primary" onClick={() => setConfirm(true)} disabled={submitting}>
            {submitting ? 'Submitting…' : 'Submit Test'}
          </button>
        </div>
      </div>

      <div className="exam-layout">
        {/* Question area */}
        <div className="exam-question-area">
          <div className="card">
            <div className="flex justify-between items-center mb-3">
              <span className="badge badge-info">Question {currentQ + 1} of {data.questions.length}</span>
              <span className="badge badge-success">{q.marks} mark{q.marks > 1 ? 's' : ''}</span>
            </div>
            <p style={{fontSize:'1.05rem', fontWeight:500, marginBottom:'1.5rem', lineHeight:1.6}}>{q.questionText}</p>
            {opts.map(o => (
              <button key={o.key} className={`option-btn ${answers[q.uuid] === o.key ? 'selected' : ''}`}
                onClick={() => setAnswers(p => ({ ...p, [q.uuid]: o.key }))}>
                <span className="option-key">{o.label}</span>
                <span>{o.text}</span>
              </button>
            ))}
          </div>

          <div className="flex gap-2 mt-3">
            <button className="btn btn-outline" disabled={currentQ === 0} onClick={() => setCurrentQ(p => p-1)}>← Previous</button>
            <button className="btn btn-primary" disabled={currentQ === data.questions.length-1} onClick={() => setCurrentQ(p => p+1)}>Next →</button>
          </div>
        </div>

        {/* Sidebar */}
        <div className="exam-sidebar">
          <p style={{fontWeight:600, marginBottom:'0.5rem'}}>Question Palette</p>
          <p className="text-muted" style={{fontSize:'0.8rem', marginBottom:'0.75rem'}}>Answered: {answeredCount}/{data.questions.length}</p>
          <div className="question-palette">
            {data.questions.map((qq, i) => (
              <button key={qq.uuid}
                className={`palette-btn ${answers[qq.uuid] ? 'answered' : ''} ${i === currentQ ? 'current' : ''}`}
                onClick={() => setCurrentQ(i)}>{i+1}</button>
            ))}
          </div>
          <div className="mt-4" style={{fontSize:'0.8rem'}}>
            <div className="flex gap-2 items-center mt-2">
              <span style={{width:14,height:14,background:'var(--primary)',borderRadius:2,display:'inline-block'}}></span> Answered
            </div>
            <div className="flex gap-2 items-center mt-1">
              <span style={{width:14,height:14,background:'var(--border)',borderRadius:2,display:'inline-block'}}></span> Not answered
            </div>
          </div>
        </div>
      </div>

      {/* Confirm Modal */}
      {confirmModal && (
        <div className="modal-overlay">
          <div className="modal" style={{maxWidth:'380px'}}>
            <div className="modal-header"><span className="modal-title">Submit Test</span></div>
            <div className="modal-body">
              <p>You are about to submit the test.</p>
              <p className="mt-2"><strong>Answered:</strong> {answeredCount} of {data.questions.length}</p>
              {answeredCount < data.questions.length && (
                <div className="alert alert-error mt-2" style={{fontSize:'0.85rem'}}>
                  ⚠ {data.questions.length - answeredCount} question(s) unanswered.
                </div>
              )}
              <p className="mt-2 text-muted" style={{fontSize:'0.85rem'}}>This action cannot be undone.</p>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setConfirm(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={() => { setConfirm(false); doSubmit() }} disabled={submitting}>
                {submitting ? 'Submitting…' : 'Confirm Submit'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

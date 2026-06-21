import { useState, useEffect, useCallback } from 'react'
import AdminLayout from '../../components/admin/AdminLayout'
import Modal from '../../components/common/Modal'
import {
  getTests, createTest, updateTest,
  activateTest, deactivateTest,
  getTestQuestions, addTestQuestion, removeTestQuestion,
  getQuestions, getCategories, getTestResults
} from '../../api/admin'

export default function TestsPage() {
  const [tests, setTests]       = useState([])
  const [loading, setLoading]   = useState(true)
  const [modal, setModal]       = useState(null)   // 'create'|'edit'|'questions'|'results'
  const [selected, setSelected] = useState(null)
  const [form, setForm]         = useState({ name: '', durationMinutes: 30 })
  const [error, setError]       = useState('')
  const [saving, setSaving]     = useState(false)

  // question linking state
  const [tqList, setTqList]         = useState([])
  const [availableQ, setAvailableQ] = useState([])
  const [categories, setCategories] = useState([])
  const [filterCat, setFilterCat]   = useState('')
  const [addForm, setAddForm]        = useState({ questionUuid: '', marks: 1 })
  const [addError, setAddError]      = useState('')

  // results state
  const [results, setResults] = useState([])

  const loadTests = useCallback(() => {
    setLoading(true)
    getTests().then(r => setTests(r.data.data?.content || [])).finally(() => setLoading(false))
  }, [])
  useEffect(loadTests, [loadTests])

  const openCreate = () => { setForm({ name: '', durationMinutes: 30 }); setSelected(null); setError(''); setModal('create') }
  const openEdit   = t => { setForm({ name: t.name, durationMinutes: t.durationMinutes }); setSelected(t); setError(''); setModal('edit') }
  const closeModal = () => { setModal(null); setSelected(null); setError('') }

  const handleSave = async () => {
    if (!form.name) { setError('Test name required'); return }
    setSaving(true); setError('')
    try {
      selected ? await updateTest(selected.uuid, form) : await createTest(form)
      loadTests(); closeModal()
    } catch(e) { setError(e.response?.data?.message || 'Error') }
    finally { setSaving(false) }
  }

  const handleToggle = async t => {
    try {
      t.active ? await deactivateTest(t.uuid) : await activateTest(t.uuid)
      loadTests()
    } catch(e) { alert(e.response?.data?.message || 'Error') }
  }

  const openQuestions = async t => {
    setSelected(t); setAddError(''); setAddForm({ questionUuid: '', marks: 1 })
    setModal('questions')
    const [tqRes, catRes] = await Promise.all([
      getTestQuestions(t.uuid),
      getCategories({ activeOnly: true })
    ])
    setTqList(tqRes.data.data || [])
    const activeCats = catRes.data.data?.content || []
    setCategories(activeCats)
    const qRes = await getQuestions('', 0, 100, { activeOnly: true })
    const activeCatUuids = new Set(activeCats.map(c => c.uuid))
    setAvailableQ((qRes.data.data?.content || []).filter(q => activeCatUuids.has(q.categoryUuid)))
  }

  const handleAddQ = async () => {
    if (!addForm.questionUuid) { setAddError('Select a question'); return }
    setAddError('')
    try {
      await addTestQuestion(selected.uuid, addForm)
      const r = await getTestQuestions(selected.uuid)
      setTqList(r.data.data || [])
      setAddForm({ questionUuid: '', marks: 1 })
      loadTests()
    } catch(e) { setAddError(e.response?.data?.message || 'Error') }
  }

  const handleRemoveQ = async qUuid => {
    if (!confirm('Remove question from test?')) return
    await removeTestQuestion(selected.uuid, qUuid)
    const r = await getTestQuestions(selected.uuid)
    setTqList(r.data.data || [])
    loadTests()
  }

  const openResults = async t => {
    setSelected(t); setModal('results')
    const r = await getTestResults(t.uuid)
    setResults(r.data.data || [])
  }

  const filteredQ = filterCat ? availableQ.filter(q => q.categoryUuid === filterCat) : availableQ

  return (
    <AdminLayout title="Tests">
      <div className="page-header">
        <h1 className="page-title">Tests</h1>
        <button className="btn btn-primary" onClick={openCreate}>+ New Test</button>
      </div>
      <div className="card">
        {loading ? <div className="loading-center"><div className="spinner"></div></div> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Duration</th><th>Marks</th><th>Questions</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {tests.length === 0 && <tr><td colSpan={6} className="empty-state">No tests yet</td></tr>}
                {tests.map(t => (
                  <tr key={t.uuid}>
                    <td><strong>{t.name}</strong></td>
                    <td>{t.durationMinutes} min</td>
                    <td>{t.totalMarks}</td>
                    <td>{t.questionCount}</td>
                    <td>
                      <span className={`badge ${t.active ? 'badge-success' : 'badge-warning'}`}>
                        {t.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                    <td>
                      <div className="flex gap-2" style={{flexWrap:'wrap'}}>
                        <button className="btn btn-outline btn-sm" onClick={() => openEdit(t)}>Edit</button>
                        <button className="btn btn-outline btn-sm" onClick={() => openQuestions(t)}>Questions</button>
                        <button className="btn btn-outline btn-sm" onClick={() => openResults(t)}>Results</button>
                        <button className={`btn btn-sm ${t.active ? 'btn-danger' : 'btn-success'}`} onClick={() => handleToggle(t)}>
                          {t.active ? 'Deactivate' : 'Activate'}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Create/Edit Modal */}
      {(modal === 'create' || modal === 'edit') && (
        <Modal title={modal === 'create' ? 'New Test' : 'Edit Test'} onClose={closeModal}
          footer={<>
            <button className="btn btn-outline" onClick={closeModal}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSave} disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
          </>}>
          {error && <div className="alert alert-error">{error}</div>}
          <div className="form-group">
            <label className="form-label">Test Name *</label>
            <input className="form-input" value={form.name} onChange={e => setForm(p => ({ ...p, name: e.target.value }))} placeholder="e.g. Java Fundamentals Quiz" />
          </div>
          <div className="form-group">
            <label className="form-label">Duration (minutes)</label>
            <input className="form-input" type="number" min={1} value={form.durationMinutes}
              onChange={e => setForm(p => ({ ...p, durationMinutes: +e.target.value }))} />
          </div>
        </Modal>
      )}

      {/* Questions Modal */}
      {modal === 'questions' && selected && (
        <Modal title={`Questions — ${selected.name}`} onClose={closeModal}>
          {addError && <div className="alert alert-error">{addError}</div>}
          <div className="card mb-3" style={{background:'#f8fafc'}}>
            <p className="form-label mb-3" style={{fontWeight:600}}>Add Question</p>
            <div className="flex gap-2 mb-3">
              <select className="form-select" style={{width:'160px'}} value={filterCat} onChange={e => setFilterCat(e.target.value)}>
                <option value="">All categories</option>
                {categories.map(c => <option key={c.uuid} value={c.uuid}>{c.name}</option>)}
              </select>
            </div>
            <select className="form-select mb-3" value={addForm.questionUuid} onChange={e => setAddForm(p => ({ ...p, questionUuid: e.target.value }))}>
              <option value="">Select question…</option>
              {filteredQ.map(q => <option key={q.uuid} value={q.uuid}>{q.questionText.slice(0, 60)}{q.questionText.length > 60 ? '…' : ''}</option>)}
            </select>
            <div className="flex gap-2 items-center">
              <label className="form-label" style={{marginBottom:0}}>Marks:</label>
              <input className="form-input" type="number" min={1} style={{width:'80px'}} value={addForm.marks}
                onChange={e => setAddForm(p => ({ ...p, marks: +e.target.value }))} />
              <button className="btn btn-primary" onClick={handleAddQ}>Add</button>
            </div>
          </div>
          <p className="form-label" style={{fontWeight:600}}>Linked Questions ({tqList.length})</p>
          {tqList.length === 0 && <p className="text-muted mt-2">No questions linked yet</p>}
          {tqList.map((tq, i) => (
            <div key={tq.uuid} className="flex items-center justify-between mt-2" style={{padding:'0.5rem', border:'1px solid var(--border)', borderRadius:'var(--radius)'}}>
              <span style={{fontSize:'0.85rem'}}><strong>{i+1}.</strong> {tq.questionText.slice(0, 55)}… <span className="badge badge-info">{tq.marks}pt</span></span>
              <button className="btn btn-danger btn-sm" onClick={() => handleRemoveQ(tq.uuid)}>✕</button>
            </div>
          ))}
        </Modal>
      )}

      {/* Results Modal */}
      {modal === 'results' && selected && (
        <Modal title={`Results — ${selected.name}`} onClose={closeModal}>
          {results.length === 0
            ? <p className="text-muted">No attempts yet.</p>
            : (
              <div className="table-wrap">
                <table>
                  <thead><tr><th>Student</th><th>Score</th><th>Status</th><th>Submitted</th></tr></thead>
                  <tbody>
                    {results.map((r, i) => (
                      <tr key={i}>
                        <td><div>{r.studentName}</div><div className="text-muted" style={{fontSize:'0.75rem'}}>{r.studentEmail}</div></td>
                        <td><strong>{r.score}</strong> / {selected?.totalMarks ?? r.totalMarks}</td>
                        <td><span className={`badge ${r.completed ? 'badge-success' : 'badge-warning'}`}>{r.completed ? 'Done' : 'In Progress'}</span></td>
                        <td className="text-muted" style={{fontSize:'0.8rem'}}>{r.endTime ? new Date(r.endTime).toLocaleString() : '—'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          }
        </Modal>
      )}
    </AdminLayout>
  )
}

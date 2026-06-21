import { useState, useEffect, useCallback } from 'react'
import AdminLayout from '../../components/admin/AdminLayout'
import Modal from '../../components/common/Modal'
import {
  getQuestions,
  createQuestion,
  updateQuestion,
  activateQuestion,
  deactivateQuestion,
  getCategories
} from '../../api/admin'

const OPTS = ['OPTION_A', 'OPTION_B', 'OPTION_C', 'OPTION_D']
const blank = { categoryUuid: '', questionText: '', optionA: '', optionB: '', optionC: '', optionD: '', correctAnswer: 'OPTION_A' }

export default function QuestionsPage() {
  const [questions, setQuestions] = useState([])
  const [categories, setCategories] = useState([])
  const [activeCategories, setActiveCategories] = useState([])
  const [filterCat, setFilterCat]   = useState('')
  const [loading, setLoading]       = useState(true)
  const [modal, setModal]           = useState(false)
  const [editing, setEditing]       = useState(null)
  const [form, setForm]             = useState(blank)
  const [error, setError]           = useState('')
  const [saving, setSaving]         = useState(false)
  const [page, setPage]             = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  const loadCategories = useCallback(() => {
    Promise.all([
      getCategories(),
      getCategories({ activeOnly: true })
    ]).then(([allRes, activeRes]) => {
      setCategories(allRes.data.data?.content || [])
      setActiveCategories(activeRes.data.data?.content || [])
    })
  }, [])

  useEffect(() => { loadCategories() }, [loadCategories])

  const load = useCallback(() => {
    setLoading(true)
    getQuestions(filterCat, page).then(r => {
      const d = r.data.data
      setQuestions(d?.content || [])
      setTotalPages(d?.totalPages || 0)
    }).finally(() => setLoading(false))
  }, [filterCat, page])

  useEffect(load, [load])

  const f = k => e => setForm(p => ({ ...p, [k]: e.target.value }))
  const openCreate = () => { setForm(blank); setEditing(null); setError(''); setModal(true) }
  const openEdit   = q => { setForm({ categoryUuid: q.categoryUuid, questionText: q.questionText, optionA: q.optionA, optionB: q.optionB, optionC: q.optionC, optionD: q.optionD, correctAnswer: q.correctAnswer }); setEditing(q); setError(''); setModal(true) }
  const closeModal = () => { setModal(false); setEditing(null) }

  const handleSave = async () => {
    if (!form.questionText || !form.categoryUuid) { setError('Category and question text are required'); return }
    setSaving(true); setError('')
    try {
      editing ? await updateQuestion(editing.uuid, form) : await createQuestion(form)
      load(); closeModal()
    } catch (e) { setError(e.response?.data?.message || 'Error') }
    finally { setSaving(false) }
  }

  const handleToggle = async question => {
    try {
      question.active
        ? await deactivateQuestion(question.uuid)
        : await activateQuestion(question.uuid)
      load()
    } catch (e) {
      alert(e.response?.data?.message || 'Cannot update question status')
    }
  }

  const modalCategories = editing && form.categoryUuid && !activeCategories.some(c => c.uuid === form.categoryUuid)
    ? [...activeCategories, categories.find(c => c.uuid === form.categoryUuid)].filter(Boolean)
    : activeCategories

  return (
    <AdminLayout title="Questions">
      <div className="page-header">
        <h1 className="page-title">Question Bank</h1>
        <button className="btn btn-primary" onClick={openCreate}>+ New Question</button>
      </div>

      <div className="card mb-3">
        <div className="flex gap-3 items-center">
          <select className="form-select" style={{width:'220px'}} value={filterCat} onChange={e => { setFilterCat(e.target.value); setPage(0) }}>
            <option value="">All Categories</option>
            {categories.map(c => <option key={c.uuid} value={c.uuid}>{c.name}{c.active ? '' : ' (Inactive)'}</option>)}
          </select>
          <span className="text-muted">{questions.length} questions shown</span>
        </div>
      </div>

      <div className="card">
        {loading ? <div className="loading-center"><div className="spinner"></div></div> : (
          <>
            <div className="table-wrap">
              <table>
                <thead><tr><th>#</th><th>Question</th><th>Category</th><th>Correct</th><th>Status</th><th>Actions</th></tr></thead>
                <tbody>
                  {questions.length === 0 && <tr><td colSpan={6} className="empty-state">No questions found</td></tr>}
                  {questions.map((q, i) => (
                    <tr key={q.uuid}>
                      <td>{page * 20 + i + 1}</td>
                      <td style={{maxWidth:'340px', overflow:'hidden', textOverflow:'ellipsis', whiteSpace:'nowrap'}}>{q.questionText}</td>
                      <td><span className="badge badge-info">{q.categoryName}</span></td>
                      <td><span className="badge badge-success">{q.correctAnswer}</span></td>
                      <td><span className={`badge ${q.active ? 'badge-success' : 'badge-danger'}`}>{q.active ? 'Active' : 'Inactive'}</span></td>
                      <td>
                        <div className="flex gap-2" style={{flexWrap:'wrap'}}>
                          <button className="btn btn-outline btn-sm" onClick={() => openEdit(q)}>Edit</button>
                          <button
                            className={`btn btn-sm ${q.active ? 'btn-danger' : 'btn-success'}`}
                            onClick={() => handleToggle(q)}>
                            {q.active ? 'Deactivate' : 'Activate'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {totalPages > 1 && (
              <div className="flex gap-2 mt-3 items-center">
                <button className="btn btn-outline btn-sm" disabled={page === 0} onClick={() => setPage(p => p-1)}>← Prev</button>
                <span className="text-muted">Page {page+1} / {totalPages}</span>
                <button className="btn btn-outline btn-sm" disabled={page >= totalPages-1} onClick={() => setPage(p => p+1)}>Next →</button>
              </div>
            )}
          </>
        )}
      </div>

      {modal && (
        <Modal title={editing ? 'Edit Question' : 'New Question'} onClose={closeModal}
          footer={<>
            <button className="btn btn-outline" onClick={closeModal}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSave} disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
          </>}>
          {error && <div className="alert alert-error">{error}</div>}
          <div className="form-group">
            <label className="form-label">Category *</label>
            <select className="form-select" value={form.categoryUuid} onChange={f('categoryUuid')}>
              <option value="">Select category</option>
              {modalCategories.map(c => <option key={c.uuid} value={c.uuid}>{c.name}{c.active ? '' : ' (Inactive)'}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Question Text *</label>
            <textarea className="form-textarea" value={form.questionText} onChange={f('questionText')} placeholder="Enter the question..." />
          </div>
          <div className="form-grid">
            {['A','B','C','D'].map(l => (
              <div key={l} className="form-group">
                <label className="form-label">Option {l}</label>
                <input className="form-input" value={form[`option${l}`]} onChange={f(`option${l}`)} placeholder={`Option ${l}`} />
              </div>
            ))}
          </div>
          <div className="form-group">
            <label className="form-label">Correct Answer</label>
            <select className="form-select" value={form.correctAnswer} onChange={f('correctAnswer')}>
              {OPTS.map(o => <option key={o} value={o}>{o}</option>)}
            </select>
          </div>
        </Modal>
      )}
    </AdminLayout>
  )
}

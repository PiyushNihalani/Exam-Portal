import { useState, useEffect, useCallback } from 'react'
import AdminLayout from '../../components/admin/AdminLayout'
import Modal from '../../components/common/Modal'
import {
  getStudents,
  createStudent,
  updateStudent,
  activateStudent,
  deactivateStudent
} from '../../api/admin'

const blankForm = { name: '', email: '', password: '' }

export default function StudentsPage() {
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null) // 'create' | 'edit' | null
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(blankForm)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [saving, setSaving] = useState(false)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  const loadStudents = useCallback(() => {
    setLoading(true)
    getStudents(page).then(r => {
      const data = r.data.data
      setStudents(data?.content || [])
      setTotalPages(data?.totalPages || 0)
    }).finally(() => setLoading(false))
  }, [page])

  useEffect(loadStudents, [loadStudents])

  const openCreate = () => {
    setModal('create')
    setEditing(null)
    setForm(blankForm)
    setError('')
    setSuccess('')
  }

  const openEdit = student => {
    setModal('edit')
    setEditing(student)
    setForm({ name: student.name, email: student.email, password: '' })
    setError('')
    setSuccess('')
  }

  const closeModal = () => {
    setModal(null)
    setEditing(null)
    setForm(blankForm)
    setError('')
  }

  const f = key => e => setForm(prev => ({ ...prev, [key]: e.target.value }))

  const handleSave = async () => {
    if (!form.name || !form.email || (modal === 'create' && !form.password)) {
      setError('Name, email, and password are required for new students')
      return
    }

    setSaving(true)
    setError('')
    setSuccess('')
    try {
      if (modal === 'create') {
        await createStudent(form)
        setSuccess(`Student ${form.name} created successfully`)
      } else {
        const payload = form.password
          ? form
          : { name: form.name, email: form.email }
        await updateStudent(editing.uuid, payload)
        setSuccess(`Student ${form.name} updated successfully`)
      }
      closeModal()
      loadStudents()
    } catch (e) {
      setError(e.response?.data?.message || 'Error saving student')
    } finally {
      setSaving(false)
    }
  }

  const handleToggle = async student => {
    setError('')
    try {
      student.active
        ? await deactivateStudent(student.uuid)
        : await activateStudent(student.uuid)
      setSuccess(`Student ${student.active ? 'deactivated' : 'activated'} successfully`)
      loadStudents()
    } catch (e) {
      setError(e.response?.data?.message || 'Error updating student status')
    }
  }

  return (
    <AdminLayout title="Students">
      <div className="page-header">
        <h1 className="page-title">Students</h1>
        <button className="btn btn-primary" onClick={openCreate}>+ Add Student</button>
      </div>

      {success && <div className="alert alert-success">{success}</div>}
      {error && !modal && <div className="alert alert-error">{error}</div>}

      <div className="card mb-3">
        <p className="text-muted">
          Manage all student accounts here. Students can still self-register at <strong>/register</strong>,
          and inactive students will no longer be able to log in.
        </p>
      </div>

      <div className="card">
        {loading ? (
          <div className="loading-center"><div className="spinner"></div></div>
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Status</th>
                    <th>Created</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {students.length === 0 && <tr><td colSpan={5} className="empty-state">No students found</td></tr>}
                  {students.map(student => (
                    <tr key={student.uuid}>
                      <td><strong>{student.name}</strong></td>
                      <td>{student.email}</td>
                      <td>
                        <span className={`badge ${student.active ? 'badge-success' : 'badge-danger'}`}>
                          {student.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td className="text-muted" style={{fontSize:'0.82rem'}}>
                        {student.createdAt ? new Date(student.createdAt).toLocaleString() : '-'}
                      </td>
                      <td>
                        <div className="flex gap-2" style={{flexWrap:'wrap'}}>
                          <button className="btn btn-outline btn-sm" onClick={() => openEdit(student)}>Edit</button>
                          <button
                            className={`btn btn-sm ${student.active ? 'btn-danger' : 'btn-success'}`}
                            onClick={() => handleToggle(student)}>
                            {student.active ? 'Deactivate' : 'Activate'}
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
                <button className="btn btn-outline btn-sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>← Prev</button>
                <span className="text-muted">Page {page + 1} / {totalPages}</span>
                <button className="btn btn-outline btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage(p => p + 1)}>Next →</button>
              </div>
            )}
          </>
        )}
      </div>

      {modal && (
        <Modal
          title={modal === 'create' ? 'Add Student' : 'Edit Student'}
          onClose={closeModal}
          footer={
            <>
              <button className="btn btn-outline" onClick={closeModal}>Cancel</button>
              <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                {saving ? (modal === 'create' ? 'Creating…' : 'Saving…') : (modal === 'create' ? 'Create' : 'Save')}
              </button>
            </>
          }>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input className="form-input" value={form.name} onChange={f('name')} placeholder="Jane Doe" />
          </div>

          <div className="form-group">
            <label className="form-label">Email</label>
            <input className="form-input" type="email" value={form.email} onChange={f('email')} placeholder="jane@example.com" />
          </div>

          <div className="form-group">
            <label className="form-label">
              Password {modal === 'edit' && <span className="text-muted">(leave blank to keep current password)</span>}
            </label>
            <input className="form-input" type="password" value={form.password} onChange={f('password')} placeholder="min 6 characters" />
          </div>
        </Modal>
      )}
    </AdminLayout>
  )
}

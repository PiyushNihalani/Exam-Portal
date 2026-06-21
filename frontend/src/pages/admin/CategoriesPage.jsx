import { useState, useEffect, useCallback } from 'react'
import AdminLayout from '../../components/admin/AdminLayout'
import Modal from '../../components/common/Modal'
import {
  getCategories,
  createCategory,
  updateCategory,
  activateCategory,
  deactivateCategory
} from '../../api/admin'

export default function CategoriesPage() {
  const [cats, setCats]       = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal]     = useState(null)   // null | 'create' | 'edit'
  const [editing, setEditing] = useState(null)
  const [name, setName]       = useState('')
  const [error, setError]     = useState('')
  const [saving, setSaving]   = useState(false)

  const load = useCallback(() => {
    setLoading(true)
    getCategories().then(r => setCats(r.data.data?.content || [])).finally(() => setLoading(false))
  }, [])

  useEffect(load, [load])

  const openCreate = () => { setName(''); setError(''); setEditing(null); setModal('create') }
  const openEdit   = c  => { setName(c.name); setError(''); setEditing(c); setModal('edit') }
  const closeModal = () => { setModal(null); setEditing(null); setName('') }

  const handleSave = async () => {
    if (!name.trim()) { setError('Name is required'); return }
    setSaving(true); setError('')
    try {
      editing ? await updateCategory(editing.uuid, { name }) : await createCategory({ name })
      load(); closeModal()
    } catch (e) { setError(e.response?.data?.message || 'Error saving category') }
    finally { setSaving(false) }
  }

  const handleToggle = async category => {
    try {
      category.active
        ? await deactivateCategory(category.uuid)
        : await activateCategory(category.uuid)
      load()
    } catch (e) {
      alert(e.response?.data?.message || 'Cannot update category status')
    }
  }

  return (
    <AdminLayout title="Categories">
      <div className="page-header">
        <h1 className="page-title">Categories</h1>
        <button className="btn btn-primary" onClick={openCreate}>+ New Category</button>
      </div>
      <div className="card">
        {loading ? <div className="loading-center"><div className="spinner"></div></div> : (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Questions</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {cats.length === 0 && <tr><td colSpan={4} className="empty-state">No categories yet</td></tr>}
                {cats.map(c => (
                  <tr key={c.uuid}>
                    <td><strong>{c.name}</strong></td>
                    <td>{c.questionCount}</td>
                    <td><span className={`badge ${c.active ? 'badge-success' : 'badge-danger'}`}>{c.active ? 'Active' : 'Inactive'}</span></td>
                    <td>
                      <div className="flex gap-2" style={{flexWrap:'wrap'}}>
                        <button className="btn btn-outline btn-sm" onClick={() => openEdit(c)}>Edit</button>
                        <button
                          className={`btn btn-sm ${c.active ? 'btn-danger' : 'btn-success'}`}
                          onClick={() => handleToggle(c)}>
                          {c.active ? 'Deactivate' : 'Activate'}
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

      {modal && (
        <Modal title={modal === 'create' ? 'New Category' : 'Edit Category'} onClose={closeModal}
          footer={<>
            <button className="btn btn-outline" onClick={closeModal}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
              {saving ? 'Saving…' : 'Save'}
            </button>
          </>}>
          {error && <div className="alert alert-error">{error}</div>}
          <div className="form-group">
            <label className="form-label">Category Name</label>
            <input className="form-input" value={name} onChange={e => setName(e.target.value)}
              placeholder="e.g. Data Structures" autoFocus />
          </div>
        </Modal>
      )}
    </AdminLayout>
  )
}

import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { login as loginApi } from '../../api/auth'
import { useAuth } from '../../context/AuthContext'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate  = useNavigate()
  const [form, setForm]   = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async e => {
    e.preventDefault()
    setError(''); setLoading(true)
    try {
      const res = await loginApi(form)
      const { token, ...userData } = res.data.data
      login(userData, token)
      navigate(userData.role === 'ADMIN' ? '/admin/dashboard' : '/student/tests')
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Check your credentials.')
    } finally { setLoading(false) }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-title">🎓 Exam Portal</div>
        <div className="login-subtitle">Sign in to continue</div>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Email</label>
            <input className="form-input" type="email" required value={form.email}
              onChange={e => setForm(f => ({ ...f, email: e.target.value }))} placeholder="you@example.com" />
          </div>
          <div className="form-group">
            <label className="form-label">Password</label>
            <input className="form-input" type="password" required value={form.password}
              onChange={e => setForm(f => ({ ...f, password: e.target.value }))} placeholder="••••••••" />
          </div>
          <button className="btn btn-primary w-full mt-3" disabled={loading} style={{justifyContent:'center'}}>
            {loading ? <><span className="spinner"></span> Signing in…</> : 'Sign In'}
          </button>
        </form>
        <p className="text-muted mt-3" style={{textAlign:'center'}}>
          New student? <Link to="/register">Register here</Link>
        </p>
        <div className="alert alert-info mt-3" style={{fontSize:'0.78rem'}}>
          <strong>Demo admin:</strong> admin@examportal.com / password
        </div>
      </div>
    </div>
  )
}

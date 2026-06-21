import { NavLink } from 'react-router-dom'

const links = [
  { to: '/admin/dashboard',  label: '📊 Dashboard'   },
  { to: '/admin/categories', label: '🗂 Categories'   },
  { to: '/admin/questions',  label: '❓ Questions'    },
  { to: '/admin/tests',      label: '📝 Tests'        },
  { to: '/admin/students',   label: '👥 Students'     },
]

export default function AdminSidebar() {
  return (
    <div className="sidebar">
      <div className="sidebar-brand">🎓 Exam Portal</div>
      <nav className="sidebar-nav">
        {links.map(l => (
          <NavLink key={l.to} to={l.to} className={({ isActive }) => 'sidebar-link' + (isActive ? ' active' : '')}>
            {l.label}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}

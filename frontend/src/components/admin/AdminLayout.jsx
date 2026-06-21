import AdminSidebar from './AdminSidebar'
import Topbar from '../common/Topbar'

export default function AdminLayout({ title, children }) {
  return (
    <div className="page-wrapper">
      <Topbar title={title || 'Admin Portal'} />
      <div className="main-layout">
        <AdminSidebar />
        <main className="content-area">{children}</main>
      </div>
    </div>
  )
}

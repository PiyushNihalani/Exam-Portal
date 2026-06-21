import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/common/ProtectedRoute'

import LoginPage        from './pages/auth/LoginPage'
import RegisterPage     from './pages/auth/RegisterPage'
import DashboardPage    from './pages/admin/DashboardPage'
import CategoriesPage   from './pages/admin/CategoriesPage'
import QuestionsPage    from './pages/admin/QuestionsPage'
import TestsPage        from './pages/admin/TestsPage'
import StudentsPage     from './pages/admin/StudentsPage'
import StudentTestsPage from './pages/student/StudentTestsPage'
import ExamPage         from './pages/student/ExamPage'
import ResultPage       from './pages/student/ResultPage'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Public */}
          <Route path="/login"    element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/"         element={<Navigate to="/login" replace />} />

          {/* Admin */}
          <Route path="/admin/dashboard"  element={<ProtectedRoute role="ADMIN"><DashboardPage /></ProtectedRoute>} />
          <Route path="/admin/categories" element={<ProtectedRoute role="ADMIN"><CategoriesPage /></ProtectedRoute>} />
          <Route path="/admin/questions"  element={<ProtectedRoute role="ADMIN"><QuestionsPage /></ProtectedRoute>} />
          <Route path="/admin/tests"      element={<ProtectedRoute role="ADMIN"><TestsPage /></ProtectedRoute>} />
          <Route path="/admin/students"   element={<ProtectedRoute role="ADMIN"><StudentsPage /></ProtectedRoute>} />

          {/* Student */}
          <Route path="/student/tests"          element={<ProtectedRoute role="STUDENT"><StudentTestsPage /></ProtectedRoute>} />
          <Route path="/student/exam/:testUuid" element={<ProtectedRoute role="STUDENT"><ExamPage /></ProtectedRoute>} />
          <Route path="/student/result/:studentTestUuid" element={<ProtectedRoute role="STUDENT"><ResultPage /></ProtectedRoute>} />

          {/* Fallback */}
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

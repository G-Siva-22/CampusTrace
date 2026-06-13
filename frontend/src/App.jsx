import { Navigate, Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import AdminPage from './pages/AdminPage.jsx'
import CreateReportPage from './pages/CreateReportPage.jsx'
import DashboardPage from './pages/DashboardPage.jsx'
import HandoffPage from './pages/HandoffPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import MatchesPage from './pages/MatchesPage.jsx'
import MyReportsPage from './pages/MyReportsPage.jsx'
import ProfilePage from './pages/ProfilePage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import ReportDetailPage from './pages/ReportDetailPage.jsx'
import ReportsPage from './pages/ReportsPage.jsx'

function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/*"
        element={
          <ProtectedRoute>
            <Navbar />
            <main className="mx-auto w-full max-w-6xl px-4 py-6">
              <Routes>
                <Route path="/" element={<DashboardPage />} />
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/reports" element={<ReportsPage />} />
                <Route path="/reports/create" element={<CreateReportPage />} />
                <Route path="/reports/:id" element={<ReportDetailPage />} />
                <Route path="/my-reports" element={<MyReportsPage />} />
                <Route path="/matches" element={<MatchesPage />} />
                <Route path="/handoffs/:id" element={<HandoffPage />} />
                <Route path="/profile" element={<ProfilePage />} />
                <Route path="/admin" element={<ProtectedRoute adminOnly><AdminPage /></ProtectedRoute>} />
                <Route path="*" element={<Navigate to="/dashboard" replace />} />
              </Routes>
            </main>
          </ProtectedRoute>
        }
      />
    </Routes>
  )
}

export default App

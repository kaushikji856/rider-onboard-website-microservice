import { BrowserRouter, Outlet, Route, Routes } from 'react-router-dom'
import { SiteLayout } from './components/layout/SiteLayout.tsx'
import { ProtectedRoute } from './components/auth/ProtectedRoute.tsx'
import { AdminLayout } from './components/admin/AdminLayout.tsx'
import { AdminAuthProvider } from './features/admin/AdminAuthContext.tsx'
import { AdminLoginPage } from './routes/AdminLoginPage.tsx'
import { ApplyPage } from './routes/ApplyPage.tsx'
import { HomePage } from './routes/HomePage.tsx'
import { AdminApplicationDetailsPage } from './routes/admin/AdminApplicationDetailsPage.tsx'
import { AdminApplicationsPage } from './routes/admin/AdminApplicationsPage.tsx'
import { AdminDashboardPage } from './routes/admin/AdminDashboardPage.tsx'
import { AdminNotificationsPage } from './routes/admin/AdminNotificationsPage.tsx'
import { AdminAnalyticsPage } from './routes/admin/AdminAnalyticsPage.tsx'
import { AdminSettingsPage } from './routes/admin/AdminSettingsPage.tsx'

function PublicLayout() {
  return (
    <SiteLayout>
      <Outlet />
    </SiteLayout>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AdminAuthProvider>
        <Routes>
          <Route element={<PublicLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/apply" element={<ApplyPage />} />
            <Route path="/admin/login" element={<AdminLoginPage />} />
          </Route>
          <Route
            path="/admin"
            element={
              <ProtectedRoute>
                <AdminLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<AdminDashboardPage />} />
            <Route path="applications" element={<AdminApplicationsPage />} />
            <Route path="applications/:id" element={<AdminApplicationDetailsPage />} />
            <Route path="notifications" element={<AdminNotificationsPage />} />
            <Route path="analytics" element={<AdminAnalyticsPage />} />
            <Route path="settings" element={<AdminSettingsPage />} />
          </Route>
        </Routes>
      </AdminAuthProvider>
    </BrowserRouter>
  )
}

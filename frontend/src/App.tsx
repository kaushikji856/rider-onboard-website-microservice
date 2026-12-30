import { BrowserRouter, Outlet, Route, Routes } from 'react-router-dom'
import { ScrollToTop } from './components/layout/ScrollToTop.tsx'
import { SiteLayout } from './components/layout/SiteLayout.tsx'
import { ProtectedRoute } from './components/auth/ProtectedRoute.tsx'
import { AdminLayout } from './components/admin/AdminLayout.tsx'
import { AdminAuthProvider } from './features/admin/AdminAuthContext.tsx'
import { AdminLoginPage } from './routes/AdminLoginPage.tsx'
import { AboutPage } from './routes/AboutPage.tsx'
import { ApplyPage } from './routes/ApplyPage.tsx'
import { CareersPage } from './routes/CareersPage.tsx'
import { ContactPage } from './routes/ContactPage.tsx'
import { DeliveryJobsPage } from './routes/DeliveryJobsPage.tsx'
import { HomePage } from './routes/HomePage.tsx'
import { JobRequirementsPage } from './routes/JobRequirementsPage.tsx'
import { NotFoundPage } from './routes/NotFoundPage.tsx'
import { PartnersPage } from './routes/PartnersPage.tsx'
import { ServiceCategoryPage } from './routes/ServiceCategoryPage.tsx'
import { ServiceEnquiryPage } from './routes/ServiceEnquiryPage.tsx'
import { ServicesPage } from './routes/ServicesPage.tsx'
import { UploadCvPage } from './routes/UploadCvPage.tsx'
import { VacanciesPage } from './routes/VacanciesPage.tsx'
import { AdminApplicationDetailsPage } from './routes/admin/AdminApplicationDetailsPage.tsx'
import { AdminApplicationsPage } from './routes/admin/AdminApplicationsPage.tsx'
import { AdminDashboardPage } from './routes/admin/AdminDashboardPage.tsx'
import { AdminEnquiriesPage } from './routes/admin/AdminEnquiriesPage.tsx'
import { AdminEnquiryDetailsPage } from './routes/admin/AdminEnquiryDetailsPage.tsx'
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
      <ScrollToTop />
      <AdminAuthProvider>
        <Routes>
          <Route element={<PublicLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/about" element={<AboutPage />} />
            <Route path="/services" element={<ServicesPage />} />
            <Route path="/services/:category" element={<ServiceCategoryPage />} />
            <Route path="/services/:category/enquire/:item" element={<ServiceEnquiryPage />} />
            <Route path="/careers" element={<CareersPage />} />
            <Route path="/careers/vacancies" element={<VacanciesPage />} />
            <Route path="/careers/delivery-driver-jobs" element={<DeliveryJobsPage />} />
            <Route path="/careers/requirements" element={<JobRequirementsPage />} />
            <Route path="/careers/upload-cv" element={<UploadCvPage />} />
            <Route path="/partners" element={<PartnersPage />} />
            <Route path="/contact" element={<ContactPage />} />
            <Route path="/apply" element={<ApplyPage />} />
            <Route path="/admin/login" element={<AdminLoginPage />} />
            <Route path="*" element={<NotFoundPage />} />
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
            <Route path="enquiries" element={<AdminEnquiriesPage />} />
            <Route path="enquiries/:id" element={<AdminEnquiryDetailsPage />} />
            <Route path="notifications" element={<AdminNotificationsPage />} />
            <Route path="analytics" element={<AdminAnalyticsPage />} />
            <Route path="settings" element={<AdminSettingsPage />} />
          </Route>
        </Routes>
      </AdminAuthProvider>
    </BrowserRouter>
  )
}

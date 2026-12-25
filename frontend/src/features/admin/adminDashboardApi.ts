import { apiClient } from '../../shared/api/client.ts'

export type ApplicationStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'SHORTLISTED'
  | 'APPROVED'
  | 'REJECTED'

export type DashboardSummary = {
  totalApplications: number
  newApplications: number
  underReview: number
  shortlisted: number
  approved: number
  rejected: number
}

export type AdminApplicationListItem = {
  id: string
  applicationReference: string
  applicantName: string
  mobileNumber: string
  nationality: string
  city: string
  submittedAt: string
  applicationStatus: ApplicationStatus
}

export type AdminApplicationPage = {
  content: AdminApplicationListItem[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type AdminApplicationDetails = {
  id: string
  applicationReference: string
  applicationStatus: ApplicationStatus
  deliveryExperience: boolean
  yearsOfExperience: number | null
  workArrangement: string
  vehicleType: string
  drivingLicenceAvailable: string
  submittedAt: string
  updatedAt: string
  version: number
  allowedTransitions: ApplicationStatus[]
  applicant: {
    fullName: string
    dateOfBirth: string
    nationality: string
    mobileNumber: string
    email: string
    country: string
    city: string
    residentialAddress: string
  }
  documents: Array<{
    id: string
    originalFilename: string
    fileExtension: string
    contentType: string
    fileSize: number
    uploadedAt: string
  }>
}

export type AdminStatusHistoryItem = {
  id: string
  previousStatus: ApplicationStatus | null
  newStatus: ApplicationStatus
  changedByName: string | null
  changedByEmail: string | null
  changedAt: string
}

export type AdminNote = {
  id: string
  note: string
  adminUserId: string
  adminName: string
  createdAt: string
  updatedAt: string
  ownedByCurrentAdmin: boolean
}

export type ApplicationListQuery = {
  search?: string
  status?: string
  from?: string
  to?: string
  page?: number
  size?: number
  sort?: string
}

export async function fetchDashboardSummary(): Promise<DashboardSummary> {
  const response = await apiClient.get<DashboardSummary>('/api/v1/admin/dashboard/summary')
  return response.data
}

export async function fetchAdminApplications(query: ApplicationListQuery): Promise<AdminApplicationPage> {
  const response = await apiClient.get<AdminApplicationPage>('/api/v1/admin/applications', {
    params: query,
  })
  return response.data
}

export async function fetchAdminApplication(id: string): Promise<AdminApplicationDetails> {
  const response = await apiClient.get<AdminApplicationDetails>(`/api/v1/admin/applications/${id}`)
  return response.data
}

export async function changeAdminApplicationStatus(
  id: string,
  status: ApplicationStatus,
  version: number,
): Promise<AdminApplicationDetails> {
  const response = await apiClient.patch<AdminApplicationDetails>(
    `/api/v1/admin/applications/${id}/status`,
    { status, version },
  )
  return response.data
}

export async function fetchAdminApplicationHistory(id: string): Promise<AdminStatusHistoryItem[]> {
  const response = await apiClient.get<AdminStatusHistoryItem[]>(
    `/api/v1/admin/applications/${id}/history`,
  )
  return response.data
}

export async function fetchAdminApplicationNotes(id: string): Promise<AdminNote[]> {
  const response = await apiClient.get<AdminNote[]>(`/api/v1/admin/applications/${id}/notes`)
  return response.data
}

export async function createAdminApplicationNote(id: string, note: string): Promise<AdminNote> {
  const response = await apiClient.post<AdminNote>(`/api/v1/admin/applications/${id}/notes`, { note })
  return response.data
}

export async function updateAdminApplicationNote(
  id: string,
  noteId: string,
  note: string,
): Promise<AdminNote> {
  const response = await apiClient.patch<AdminNote>(
    `/api/v1/admin/applications/${id}/notes/${noteId}`,
    { note },
  )
  return response.data
}

export async function deleteAdminApplicationNote(id: string, noteId: string): Promise<void> {
  await apiClient.delete(`/api/v1/admin/applications/${id}/notes/${noteId}`)
}

export type NotificationStatus = 'PENDING' | 'PROCESSING' | 'SENT' | 'FAILED'

export type NotificationEventType =
  | 'APPLICATION_RECEIVED_APPLICANT'
  | 'APPLICATION_RECEIVED_ADMIN'
  | 'APPLICATION_STATUS_CHANGED'
  | 'APPLICATION_APPROVED'
  | 'APPLICATION_REJECTED'

export type AdminNotification = {
  id: string
  applicationReference: string
  eventType: NotificationEventType
  recipientEmail: string
  status: NotificationStatus
  attemptCount: number
  lastAttemptAt: string | null
  createdAt: string
  sentAt: string | null
  lastError: string | null
}

export type AdminNotificationPage = {
  content: AdminNotification[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export async function fetchAdminNotifications(query: {
  status?: string
  page?: number
  size?: number
}): Promise<AdminNotificationPage> {
  const response = await apiClient.get<AdminNotificationPage>('/api/v1/admin/notifications', {
    params: query,
  })
  return response.data
}

export async function downloadAdminApplicationDocument(
  applicationId: string,
  documentId: string,
  filename: string,
): Promise<void> {
  const response = await apiClient.get<Blob>(
    `/api/v1/admin/applications/${applicationId}/documents/${documentId}/download`,
    { responseType: 'blob' },
  )
  const objectUrl = URL.createObjectURL(response.data)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = filename
  document.body.append(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(objectUrl)
}

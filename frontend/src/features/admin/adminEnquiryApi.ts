import { apiClient } from '../../shared/api/client.ts'

export type EnquiryStatus = 'NEW' | 'REPLIED'
export type EnquiryEmailStatus = 'SENT' | 'FAILED' | 'SKIPPED'

export type AdminEnquirySummary = {
  totalEnquiries: number
  newEnquiries: number
  repliedEnquiries: number
}

export type AdminEnquiryListItem = {
  id: string
  enquiryReference: string
  fullName: string
  company: string | null
  email: string
  countryCode: string
  mobileNumber: string
  serviceCategory: string
  serviceItem: string
  status: EnquiryStatus
  submittedAt: string
}

export type AdminEnquiryPage = {
  content: AdminEnquiryListItem[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type AdminEnquiryReply = {
  id: string
  replyBody: string
  repliedByName: string
  repliedByEmail: string
  emailStatus: EnquiryEmailStatus
  repliedAt: string
}

export type AdminEnquiryDetails = {
  id: string
  enquiryReference: string
  serviceCategory: string
  serviceItem: string
  fullName: string
  company: string | null
  email: string
  countryCode: string
  mobileNumber: string
  message: string
  preferredLanguage: string | null
  status: EnquiryStatus
  submittedAt: string
  updatedAt: string
  replies: AdminEnquiryReply[]
}

export async function fetchAdminEnquirySummary(): Promise<AdminEnquirySummary> {
  const response = await apiClient.get<AdminEnquirySummary>('/api/v1/admin/enquiries/summary')
  return response.data
}

export async function fetchAdminEnquiries(params: {
  search?: string
  status?: string
  serviceCategory?: string
  from?: string
  to?: string
  page?: number
  size?: number
  sort?: string
}): Promise<AdminEnquiryPage> {
  const response = await apiClient.get<AdminEnquiryPage>('/api/v1/admin/enquiries', { params })
  return response.data
}

export async function fetchAdminEnquiry(id: string): Promise<AdminEnquiryDetails> {
  const response = await apiClient.get<AdminEnquiryDetails>(`/api/v1/admin/enquiries/${id}`)
  return response.data
}

export async function replyToAdminEnquiry(id: string, reply: string): Promise<AdminEnquiryDetails> {
  const response = await apiClient.post<AdminEnquiryDetails>(`/api/v1/admin/enquiries/${id}/replies`, {
    reply,
  })
  return response.data
}

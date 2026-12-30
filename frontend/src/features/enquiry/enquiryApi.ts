import axios from 'axios'
import { apiClient } from '../../shared/api/client.ts'

export type EnquiryFormPayload = {
  serviceCategory: string
  serviceItem: string
  fullName: string
  company: string
  email: string
  countryCode: string
  mobileNumber: string
  message: string
  preferredLanguage: string
  mobileVerificationToken: string
}

export type SubmittedEnquiry = {
  enquiryReference: string
  submittedAt: string
}

export type EnquiryField =
  | 'fullName'
  | 'company'
  | 'email'
  | 'countryCode'
  | 'mobileNumber'
  | 'mobileOtp'
  | 'message'
  | 'serviceItem'

export type EnquiryErrors = Partial<Record<EnquiryField, string>>

export async function submitServiceEnquiry(payload: EnquiryFormPayload): Promise<SubmittedEnquiry> {
  const response = await apiClient.post<SubmittedEnquiry>('/api/v1/enquiries', payload)
  return response.data
}

export function readEnquiryFailure(error: unknown): { message: string; errors: EnquiryErrors } {
  if (axios.isAxiosError(error)) {
    const body = error.response?.data
    if (body && typeof body === 'object') {
      const message =
        'message' in body && typeof body.message === 'string' && body.message.trim()
          ? body.message
          : 'services.enquiry.failed'
      const rawErrors =
        'errors' in body && body.errors && typeof body.errors === 'object' ? body.errors : {}
      const errors: EnquiryErrors = {}
      for (const [field, value] of Object.entries(rawErrors)) {
        if (typeof value === 'string' && value.trim() && isEnquiryField(field)) {
          errors[field] = value
        }
      }
      return { message, errors }
    }
    if (!error.response) {
      return { message: 'services.enquiry.unreachable', errors: {} }
    }
  }
  return { message: 'services.enquiry.failed', errors: {} }
}

function isEnquiryField(field: string): field is EnquiryField {
  return [
    'fullName',
    'company',
    'email',
    'countryCode',
    'mobileNumber',
    'mobileOtp',
    'message',
    'serviceItem',
  ].includes(field)
}

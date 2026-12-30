import axios from 'axios'
import { apiClient } from '../../shared/api/client.ts'
import type { ApplicationErrors, ApplicationField, ApplicationFormData } from './types.ts'

export type SubmittedApplication = {
  applicationReference: string
  applicationStatus: string
  submittedAt: string
}

export type SubmissionFailure = {
  message: string
  errors: ApplicationErrors
}

const APPLICATION_FIELDS = new Set<ApplicationField | 'mobileOtp'>([
  'fullLegalName',
  'dateOfBirth',
  'nationality',
  'countryCode',
  'mobileNumber',
  'email',
  'country',
  'city',
  'residentialAddress',
  'previousDeliveryExperience',
  'yearsOfExperience',
  'preferredWorkArrangement',
  'vehicleType',
  'drivingLicenceAvailability',
  'mobileOtp',
  'resume',
  'profilePhoto',
  'drivingLicenceDocument',
  'consent',
])

export async function submitApplication(
  data: ApplicationFormData,
  preferredLanguage: string,
  mobileVerificationToken: string,
): Promise<SubmittedApplication> {
  const formData = new FormData()
  formData.append('fullLegalName', data.fullLegalName.trim())
  formData.append('dateOfBirth', data.dateOfBirth)
  formData.append('nationality', data.nationality)
  formData.append('countryCode', data.countryCode)
  formData.append('mobileNumber', data.mobileNumber.trim())
  formData.append('email', data.email.trim())
  formData.append('country', data.country)
  formData.append('city', data.city.trim())
  formData.append('residentialAddress', data.residentialAddress.trim())
  formData.append('previousDeliveryExperience', data.previousDeliveryExperience)
  if (data.previousDeliveryExperience === 'yes') {
    formData.append('yearsOfExperience', data.yearsOfExperience.trim())
  }
  formData.append('preferredWorkArrangement', data.preferredWorkArrangement)
  formData.append('vehicleType', data.vehicleType)
  formData.append('drivingLicenceAvailability', data.drivingLicenceAvailability)
  formData.append('consent', String(data.consent))
  if (preferredLanguage === 'en' || preferredLanguage === 'ar') {
    formData.append('preferredLanguage', preferredLanguage)
  }
  formData.append('mobileVerificationToken', mobileVerificationToken)
  if (data.resume) {
    formData.append('resume', data.resume)
  }
  if (data.profilePhoto) {
    formData.append('profilePhoto', data.profilePhoto)
  }
  if (data.drivingLicenceDocument) {
    formData.append('drivingLicenceDocument', data.drivingLicenceDocument)
  }

  const response = await apiClient.post<SubmittedApplication>('/api/v1/applications', formData)
  return response.data
}

export function readSubmissionFailure(error: unknown): SubmissionFailure {
  if (axios.isAxiosError(error)) {
    const body = error.response?.data
    if (body && typeof body === 'object') {
      const message =
        'message' in body && typeof body.message === 'string' && body.message.trim()
          ? body.message
          : 'submission.failedGeneric'
      const rawErrors =
        'errors' in body && body.errors && typeof body.errors === 'object' ? body.errors : {}
      const errors: ApplicationErrors = {}
      const extraMessages: string[] = []
      for (const [field, value] of Object.entries(rawErrors)) {
        if (typeof value !== 'string' || !value.trim()) {
          continue
        }
        if (isApplicationField(field)) {
          errors[field] = value
        } else {
          extraMessages.push(value)
        }
      }
      return {
        message: extraMessages.length > 0 ? `${message} ${extraMessages.join(' ')}` : message,
        errors,
      }
    }
    if (!error.response) {
      return {
        message: 'submission.unreachable',
        errors: {},
      }
    }
  }
  return {
    message: 'submission.failed',
    errors: {},
  }
}

function isApplicationField(field: string): field is ApplicationField | 'mobileOtp' {
  return field === 'mobileOtp' || APPLICATION_FIELDS.has(field as ApplicationField)
}

import { isValidMobileNumber, mobileHintKey, normaliseMobileNumber } from './mobileRules.ts'
import type {
  ApplicationErrors,
  ApplicationFormData,
  ApplicationStepId,
} from './types.ts'

export const MAX_FILE_BYTES = 5 * 1024 * 1024

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function required(value: string, message: string): string | undefined {
  return value.trim() ? undefined : message
}

function ageOnDate(dateOfBirth: string, today = new Date()): number | null {
  const birth = new Date(`${dateOfBirth}T00:00:00`)
  if (Number.isNaN(birth.getTime())) {
    return null
  }

  let age = today.getFullYear() - birth.getFullYear()
  const monthDelta = today.getMonth() - birth.getMonth()
  if (monthDelta < 0 || (monthDelta === 0 && today.getDate() < birth.getDate())) {
    age -= 1
  }
  return age
}

const ALLOWED_UPLOAD_EXTENSIONS = new Set(['pdf', 'xls', 'xlsx'])
const ALLOWED_UPLOAD_TYPES = new Set([
  'application/pdf',
  'application/vnd.ms-excel',
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
])
const ALLOWED_PHOTO_EXTENSIONS = new Set(['jpg', 'jpeg', 'png'])
const ALLOWED_PHOTO_TYPES = new Set(['image/jpeg', 'image/png'])

export const UPLOAD_ACCEPT =
  '.pdf,.xls,.xlsx,application/pdf,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'

export const PHOTO_ACCEPT = '.jpg,.jpeg,.png,image/jpeg,image/png'

function fileExtension(file: File): string {
  const parts = file.name.toLowerCase().split('.')
  return parts.length > 1 ? parts[parts.length - 1] : ''
}

function isAllowedByType(
  file: File,
  extensions: Set<string>,
  mimeTypes: Set<string>,
): boolean {
  const extension = fileExtension(file)
  if (extension) {
    return extensions.has(extension)
  }
  return mimeTypes.has(file.type)
}

export function isAllowedUpload(file: File): boolean {
  return isAllowedByType(file, ALLOWED_UPLOAD_EXTENSIONS, ALLOWED_UPLOAD_TYPES)
}

export function isAllowedPhoto(file: File): boolean {
  return isAllowedByType(file, ALLOWED_PHOTO_EXTENSIONS, ALLOWED_PHOTO_TYPES)
}

function validateUpload(
  file: File | null,
  isAllowed: (file: File) => boolean,
  typeMessage: string,
  sizeMessage: string,
  requiredMessage?: string,
): string | undefined {
  if (!file) {
    return requiredMessage
  }
  if (!isAllowed(file)) {
    return typeMessage
  }
  if (file.size > MAX_FILE_BYTES) {
    return sizeMessage
  }
  return undefined
}

export function validateResume(file: File | null): string | undefined {
  return validateUpload(
    file,
    isAllowedUpload,
    'validation.resumeType',
    'validation.resumeSize',
    'validation.resumeRequired',
  )
}

export function validateOptionalUpload(
  file: File | null,
  typeMessage: string,
  sizeMessage: string,
): string | undefined {
  return validateUpload(file, isAllowedUpload, typeMessage, sizeMessage)
}

export function validateOptionalPhoto(file: File | null): string | undefined {
  return validateUpload(file, isAllowedPhoto, 'validation.photoType', 'validation.photoSize')
}

export function validateStep(step: ApplicationStepId, data: ApplicationFormData): ApplicationErrors {
  const errors: ApplicationErrors = {}

  if (step === 'personal') {
    errors.fullLegalName = required(data.fullLegalName, 'validation.fullLegalNameRequired')
    if (!data.dateOfBirth) {
      errors.dateOfBirth = 'validation.dateOfBirthRequired'
    } else {
      const age = ageOnDate(data.dateOfBirth)
      if (age === null) {
        errors.dateOfBirth = 'validation.dateOfBirthInvalid'
      } else if (age < 18) {
        errors.dateOfBirth = 'validation.dateOfBirthAge'
      }
    }
    errors.nationality = required(data.nationality, 'validation.nationalityRequired')
    if (!normaliseMobileNumber(data.mobileNumber)) {
      errors.mobileNumber = 'validation.mobileRequired'
    } else if (!isValidMobileNumber(data.countryCode, data.mobileNumber)) {
      errors.mobileNumber = mobileHintKey(data.countryCode)
    }
    if (!data.email.trim()) {
      errors.email = 'validation.emailRequired'
    } else if (!EMAIL_PATTERN.test(data.email.trim())) {
      errors.email = 'validation.emailInvalid'
    }
  }

  if (step === 'address') {
    errors.country = required(data.country, 'validation.countryRequired')
    errors.city = required(data.city, 'validation.cityRequired')
    errors.residentialAddress = required(data.residentialAddress, 'validation.addressRequired')
  }

  if (step === 'professional') {
    if (!data.previousDeliveryExperience) {
      errors.previousDeliveryExperience = 'validation.experienceRequired'
    }
    if (data.previousDeliveryExperience === 'yes') {
      if (!data.yearsOfExperience.trim()) {
        errors.yearsOfExperience = 'validation.yearsRequired'
      } else if (!/^\d+(\.\d+)?$/.test(data.yearsOfExperience.trim())) {
        errors.yearsOfExperience = 'validation.yearsInvalid'
      } else if (Number(data.yearsOfExperience) < 0.5 || Number(data.yearsOfExperience) > 50) {
        errors.yearsOfExperience = 'validation.yearsRange'
      }
    }
    if (!data.preferredWorkArrangement) {
      errors.preferredWorkArrangement = 'validation.arrangementRequired'
    }
    if (!data.vehicleType) {
      errors.vehicleType = 'validation.vehicleRequired'
    }
    if (!data.drivingLicenceAvailability) {
      errors.drivingLicenceAvailability = 'validation.licenceRequired'
    } else if (data.vehicleType !== 'bicycle' && data.drivingLicenceAvailability === 'not-applicable') {
      errors.drivingLicenceAvailability = 'validation.licenceNotApplicable'
    } else if (data.vehicleType !== 'bicycle' && data.drivingLicenceAvailability === 'no') {
      errors.drivingLicenceAvailability = 'validation.licenceRequiredForMotor'
    }
  }

  if (step === 'documents' || step === 'review') {
    errors.resume = validateResume(data.resume)
    errors.profilePhoto = validateOptionalPhoto(data.profilePhoto)
    errors.drivingLicenceDocument = validateOptionalUpload(
      data.drivingLicenceDocument,
      'validation.licenceDocumentType',
      'validation.licenceDocumentSize',
    )
    if (!data.consent) {
      errors.consent = 'validation.consentRequired'
    }
  }

  return Object.fromEntries(
    Object.entries(errors).filter(([, message]) => Boolean(message)),
  ) as ApplicationErrors
}

export function validateApplication(data: ApplicationFormData): ApplicationErrors {
  return {
    ...validateStep('personal', data),
    ...validateStep('address', data),
    ...validateStep('professional', data),
    ...validateStep('documents', data),
  }
}

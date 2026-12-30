export type YesNo = '' | 'yes' | 'no'
export type LicenceAvailability = '' | 'yes' | 'no' | 'not-applicable'
export type WorkArrangement = '' | 'full-time' | 'part-time'
export type VehicleType = '' | 'bicycle' | 'scooter' | 'motorcycle'

export type ApplicationStepId =
  | 'personal'
  | 'address'
  | 'professional'
  | 'documents'
  | 'review'

export interface ApplicationFormData {
  fullLegalName: string
  dateOfBirth: string
  nationality: string
  countryCode: string
  mobileNumber: string
  email: string
  country: string
  city: string
  residentialAddress: string
  previousDeliveryExperience: YesNo
  yearsOfExperience: string
  preferredWorkArrangement: WorkArrangement
  vehicleType: VehicleType
  drivingLicenceAvailability: LicenceAvailability
  resume: File | null
  profilePhoto: File | null
  drivingLicenceDocument: File | null
  consent: boolean
}

export type ApplicationField = keyof ApplicationFormData

export type ApplicationErrors = Partial<Record<ApplicationField | 'mobileOtp', string>>

export const APPLICATION_STEPS: { id: ApplicationStepId }[] = [
  { id: 'personal' },
  { id: 'address' },
  { id: 'professional' },
  { id: 'documents' },
  { id: 'review' },
]

export const EMPTY_APPLICATION: ApplicationFormData = {
  fullLegalName: '',
  dateOfBirth: '',
  nationality: '',
  countryCode: '+974',
  mobileNumber: '',
  email: '',
  country: '',
  city: '',
  residentialAddress: '',
  previousDeliveryExperience: '',
  yearsOfExperience: '',
  preferredWorkArrangement: '',
  vehicleType: '',
  drivingLicenceAvailability: '',
  resume: null,
  profilePhoto: null,
  drivingLicenceDocument: null,
  consent: false,
}

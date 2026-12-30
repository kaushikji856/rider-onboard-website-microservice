import { apiClient } from '../../shared/api/client.ts'

export type VerifiedMobile = {
  verificationToken: string
  expiresAt: string
}

export async function sendMobileOtp(
  countryCode: string,
  mobileNumber: string,
  preferredLanguage: string,
): Promise<void> {
  await apiClient.post('/api/v1/applications/mobile-otp', {
    countryCode,
    mobileNumber,
    preferredLanguage,
  })
}

export async function verifyMobileOtp(
  countryCode: string,
  mobileNumber: string,
  otp: string,
): Promise<VerifiedMobile> {
  const response = await apiClient.post<VerifiedMobile>('/api/v1/applications/mobile-otp/verify', {
    countryCode,
    mobileNumber,
    otp,
  })
  return response.data
}

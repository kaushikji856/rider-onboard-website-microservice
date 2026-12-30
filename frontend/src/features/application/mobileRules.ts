export const DEFAULT_COUNTRY_CODE = '+974'

export const MOBILE_RULES: Record<
  string,
  { pattern: RegExp; maxLength: number; messageKey: string }
> = {
  '+974': { pattern: /^[3567]\d{7}$/, maxLength: 8, messageKey: 'validation.mobileInvalidQa' },
  '+971': { pattern: /^5\d{8}$/, maxLength: 9, messageKey: 'validation.mobileInvalidAe' },
  '+91': { pattern: /^[6-9]\d{9}$/, maxLength: 10, messageKey: 'validation.mobileInvalidIn' },
  '+1': { pattern: /^[2-9]\d{9}$/, maxLength: 10, messageKey: 'validation.mobileInvalidNanp' },
  '+44': { pattern: /^7\d{9}$/, maxLength: 10, messageKey: 'validation.mobileInvalidGb' },
  '+61': { pattern: /^4\d{8}$/, maxLength: 9, messageKey: 'validation.mobileInvalidAu' },
  '+49': { pattern: /^1[5-7]\d{8,9}$/, maxLength: 11, messageKey: 'validation.mobileInvalidDe' },
  '+33': { pattern: /^[67]\d{8}$/, maxLength: 9, messageKey: 'validation.mobileInvalidFr' },
  '+27': { pattern: /^[6-8]\d{8}$/, maxLength: 9, messageKey: 'validation.mobileInvalidZa' },
}

export function normaliseMobileNumber(value: string): string {
  return value.replace(/\D+/g, '')
}

export function mobileMaxLength(countryCode: string): number {
  return MOBILE_RULES[countryCode]?.maxLength ?? 14
}

export function mobileHintKey(countryCode: string): string {
  return MOBILE_RULES[countryCode]?.messageKey ?? 'validation.mobileInvalid'
}

export function isValidMobileNumber(countryCode: string, mobileNumber: string): boolean {
  const rule = MOBILE_RULES[countryCode]
  return Boolean(rule?.pattern.test(normaliseMobileNumber(mobileNumber)))
}

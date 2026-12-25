import { useTranslation } from 'react-i18next'
import type { ApplicationErrors, ApplicationFormData } from '../types.ts'
import { PHOTO_ACCEPT, UPLOAD_ACCEPT, isAllowedPhoto, isAllowedUpload } from '../validation.ts'
import { FileUploadField } from './FileUploadField.tsx'

type StepDocumentsProps = {
  data: ApplicationFormData
  errors: ApplicationErrors
  onChange: <K extends keyof ApplicationFormData>(field: K, value: ApplicationFormData[K]) => void
}

export function StepDocuments({ data, errors, onChange }: StepDocumentsProps) {
  const { t } = useTranslation()

  return (
    <div className="application-grid">
      <FileUploadField
        label={t('form.resume')}
        accept={UPLOAD_ACCEPT}
        hint={t('form.resumeHint')}
        file={data.resume}
        error={errors.resume}
        required
        isAllowed={isAllowedUpload}
        typeErrorMessage={t('validation.resumeType')}
        onChange={(file) => onChange('resume', file)}
      />
      <FileUploadField
        label={t('form.profilePhoto')}
        accept={PHOTO_ACCEPT}
        hint={t('form.photoHint')}
        file={data.profilePhoto}
        error={errors.profilePhoto}
        isAllowed={isAllowedPhoto}
        typeErrorMessage={t('validation.photoType')}
        onChange={(file) => onChange('profilePhoto', file)}
      />
      <FileUploadField
        label={t('form.drivingLicenceDocument')}
        accept={UPLOAD_ACCEPT}
        hint={t('form.licenceDocumentHint')}
        file={data.drivingLicenceDocument}
        error={errors.drivingLicenceDocument}
        isAllowed={isAllowedUpload}
        typeErrorMessage={t('validation.licenceDocumentType')}
        onChange={(file) => onChange('drivingLicenceDocument', file)}
      />
      <div className="application-consent">
        <input
          id="consent"
          className="form-check-input"
          type="checkbox"
          checked={data.consent}
          aria-invalid={Boolean(errors.consent)}
          aria-describedby={errors.consent ? 'consent-error' : undefined}
          aria-required="true"
          onChange={(event) => onChange('consent', event.target.checked)}
        />
        <label className="form-check-label" htmlFor="consent">
          {t('form.consent')} *
        </label>
        {errors.consent ? (
          <p className="application-error" id="consent-error" role="alert">
            {errors.consent}
          </p>
        ) : null}
      </div>
    </div>
  )
}

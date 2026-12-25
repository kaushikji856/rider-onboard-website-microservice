import { useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { FormField, fieldDescribedBy } from './FormField.tsx'

type FileUploadFieldProps = {
  label: string
  accept: string
  hint: string
  file: File | null
  error?: string
  required?: boolean
  isAllowed: (file: File) => boolean
  typeErrorMessage: string
  onChange: (file: File | null) => void
}

export function FileUploadField({
  label,
  accept,
  hint,
  file,
  error,
  required = false,
  isAllowed,
  typeErrorMessage,
  onChange,
}: FileUploadFieldProps) {
  const { t } = useTranslation()
  const id = useId()
  const inputRef = useRef<HTMLInputElement>(null)
  const [hasTypeError, setHasTypeError] = useState(false)
  const visibleError = hasTypeError ? typeErrorMessage : error

  function clearFile() {
    setHasTypeError(false)
    onChange(null)
    if (inputRef.current) {
      inputRef.current.value = ''
    }
  }

  return (
    <FormField id={id} label={label} error={visibleError} hint={hint} required={required}>
      <input
        ref={inputRef}
        id={id}
        className={`form-control ${visibleError ? 'is-invalid' : ''}`}
        type="file"
        accept={accept}
        aria-invalid={Boolean(visibleError)}
        aria-describedby={fieldDescribedBy(id, visibleError, hint)}
        aria-required={required}
        onChange={(event) => {
          const nextFile = event.target.files?.[0] ?? null
          if (nextFile && !isAllowed(nextFile)) {
            setHasTypeError(true)
            onChange(null)
            event.target.value = ''
            return
          }
          setHasTypeError(false)
          onChange(nextFile)
        }}
      />
      {file ? (
        <div className="application-file">
          <p>
            {t('form.selectedFileLabel')} <strong>{file.name}</strong>
          </p>
          <button className="btn btn-ghost-dark" type="button" onClick={clearFile}>
            {t('form.removeFile')}
          </button>
        </div>
      ) : null}
    </FormField>
  )
}

import { useEffect, useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { isAxiosError } from 'axios'
import {
  changeAdminApplicationStatus,
  createAdminApplicationNote,
  deleteAdminApplicationNote,
  downloadAdminApplicationDocument,
  fetchAdminApplication,
  fetchAdminApplicationHistory,
  fetchAdminApplicationNotes,
  updateAdminApplicationNote,
  type AdminApplicationDetails,
  type AdminNote,
  type AdminStatusHistoryItem,
  type ApplicationStatus,
} from '../../features/admin/adminDashboardApi.ts'

export function AdminApplicationDetailsPage() {
  const { t, i18n } = useTranslation()
  const { id } = useParams()
  const [application, setApplication] = useState<AdminApplicationDetails | null>(null)
  const [history, setHistory] = useState<AdminStatusHistoryItem[]>([])
  const [notes, setNotes] = useState<AdminNote[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [pendingStatus, setPendingStatus] = useState<ApplicationStatus | null>(null)
  const [statusBusy, setStatusBusy] = useState(false)
  const [statusUpdated, setStatusUpdated] = useState<ApplicationStatus | null>(null)
  const [statusError, setStatusError] = useState<string | null>(null)
  const [noteDraft, setNoteDraft] = useState('')
  const [editingNoteId, setEditingNoteId] = useState<string | null>(null)
  const [editingNote, setEditingNote] = useState('')
  const [noteError, setNoteError] = useState<string | null>(null)
  const [noteBusy, setNoteBusy] = useState(false)
  const [downloadError, setDownloadError] = useState<string | null>(null)

  useEffect(() => {
    if (!id) {
      setError(true)
      setLoading(false)
      return
    }
    let cancelled = false
    setLoading(true)
    void Promise.all([
      fetchAdminApplication(id),
      fetchAdminApplicationHistory(id),
      fetchAdminApplicationNotes(id),
    ])
      .then(([details, historyItems, noteItems]) => {
        if (!cancelled) {
          setApplication(details)
          setHistory(historyItems)
          setNotes(noteItems)
          setError(false)
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError(true)
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })
    return () => {
      cancelled = true
    }
  }, [id])

  async function confirmStatusChange() {
    if (!id || !application || !pendingStatus) {
      return
    }
    setStatusBusy(true)
    setStatusError(null)
    try {
      const updated = await changeAdminApplicationStatus(id, pendingStatus, application.version)
      const historyItems = await fetchAdminApplicationHistory(id)
      setApplication(updated)
      setHistory(historyItems)
      setStatusUpdated(updated.applicationStatus)
      setPendingStatus(null)
    } catch (caught) {
      setStatusError(reviewError(caught, t, 'review.statusError', 'status'))
    } finally {
      setStatusBusy(false)
    }
  }

  async function submitNote(event: FormEvent) {
    event.preventDefault()
    if (!id) {
      return
    }
    const note = noteDraft.trim()
    if (!note) {
      setNoteError(t('review.noteRequired'))
      return
    }
    if (note.length > 2000) {
      setNoteError(t('review.noteTooLong'))
      return
    }
    setNoteBusy(true)
    setNoteError(null)
    try {
      const created = await createAdminApplicationNote(id, note)
      setNotes((current) => [...current, created])
      setNoteDraft('')
    } catch (caught) {
      setNoteError(reviewError(caught, t, 'review.noteError', 'note'))
    } finally {
      setNoteBusy(false)
    }
  }

  async function saveEditedNote(noteId: string) {
    if (!id) {
      return
    }
    const note = editingNote.trim()
    if (!note) {
      setNoteError(t('review.noteRequired'))
      return
    }
    if (note.length > 2000) {
      setNoteError(t('review.noteTooLong'))
      return
    }
    setNoteBusy(true)
    setNoteError(null)
    try {
      const updated = await updateAdminApplicationNote(id, noteId, note)
      setNotes((current) => current.map((item) => (item.id === noteId ? updated : item)))
      setEditingNoteId(null)
      setEditingNote('')
    } catch (caught) {
      setNoteError(reviewError(caught, t, 'review.noteError', 'note'))
    } finally {
      setNoteBusy(false)
    }
  }

  async function removeNote(noteId: string) {
    if (!id) {
      return
    }
    setNoteBusy(true)
    setNoteError(null)
    try {
      await deleteAdminApplicationNote(id, noteId)
      setNotes((current) => current.filter((item) => item.id !== noteId))
    } catch (caught) {
      setNoteError(reviewError(caught, t, 'review.noteError', 'note'))
    } finally {
      setNoteBusy(false)
    }
  }

  async function downloadDocument(documentId: string, filename: string) {
    if (!id) {
      return
    }
    setDownloadError(null)
    try {
      await downloadAdminApplicationDocument(id, documentId, filename)
    } catch {
      setDownloadError(t('review.downloadError'))
    }
  }

  return (
    <section>
      <div className="admin-page-heading">
        <p className="section-eyebrow">{t('dashboard.eyebrow')}</p>
        <h1>{t('dashboard.detailsTitle')}</h1>
        <Link to="/admin/applications">{t('dashboard.backToList')}</Link>
      </div>

      {loading ? <p role="status">{t('dashboard.loading')}</p> : null}
      {error ? (
        <p className="form-notice" role="alert">
          {t('dashboard.detailsError')}
        </p>
      ) : null}

      {application ? (
        <>
          <div className="admin-review-banner">
            <div>
              <p className="section-eyebrow">{t('dashboard.columns.reference')}</p>
              <p className="admin-reference">{application.applicationReference}</p>
            </div>
            <span className={`status-pill status-${application.applicationStatus.toLowerCase()}`}>
              {t(`status.${application.applicationStatus}`)}
            </span>
          </div>

          <div className="admin-details-grid">
            <article className="admin-panel">
              <h2>{t('dashboard.applicationSection')}</h2>
              <dl>
                <div>
                  <dt>{t('dashboard.columns.reference')}</dt>
                  <dd>{application.applicationReference}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.columns.status')}</dt>
                  <dd>{t(`status.${application.applicationStatus}`)}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.columns.date')}</dt>
                  <dd>{formatDate(application.submittedAt, i18n.language)}</dd>
                </div>
                <div>
                  <dt>{t('review.updatedAt')}</dt>
                  <dd>{formatDate(application.updatedAt, i18n.language)}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.vehicle')}</dt>
                  <dd>{t(`dashboard.vehicleType.${application.vehicleType}`)}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.arrangement')}</dt>
                  <dd>{t(`dashboard.workArrangement.${application.workArrangement}`)}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.licence')}</dt>
                  <dd>{t(`dashboard.licenceStatus.${application.drivingLicenceAvailable}`)}</dd>
                </div>
              </dl>
            </article>

            <article className="admin-panel">
              <h2>{t('review.statusSection')}</h2>
              <p>
                {t('review.currentStatus')}:{' '}
                <strong>{t(`status.${application.applicationStatus}`)}</strong>
              </p>
              {application.allowedTransitions.length === 0 ? (
                <p className="admin-private-note">{t('review.terminalStatus')}</p>
              ) : (
                <div className="admin-status-actions">
                  {application.allowedTransitions.map((status) => (
                    <button
                      key={status}
                      type="button"
                      className="btn btn-outline-primary"
                      onClick={() => {
                        setPendingStatus(status)
                        setStatusError(null)
                        setStatusUpdated(null)
                      }}
                    >
                      {t('review.changeTo', { status: t(`status.${status}`) })}
                    </button>
                  ))}
                </div>
              )}
              {statusUpdated ? (
                <p className="form-notice" role="status">
                  {t('review.statusUpdated', { status: t(`status.${statusUpdated}`) })}
                </p>
              ) : null}
              {statusError ? (
                <p className="form-notice" role="alert">
                  {statusError}
                </p>
              ) : null}
            </article>

            <article className="admin-panel">
              <h2>{t('dashboard.applicantSection')}</h2>
              <dl>
                <div>
                  <dt>{t('dashboard.columns.name')}</dt>
                  <dd>{application.applicant.fullName}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.columns.mobile')}</dt>
                  <dd>{application.applicant.mobileNumber}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.email')}</dt>
                  <dd>{application.applicant.email}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.columns.nationality')}</dt>
                  <dd>{application.applicant.nationality}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.columns.city')}</dt>
                  <dd>{application.applicant.city}</dd>
                </div>
                <div>
                  <dt>{t('dashboard.address')}</dt>
                  <dd>{application.applicant.residentialAddress}</dd>
                </div>
              </dl>
            </article>

            <article className="admin-panel">
              <h2>{t('dashboard.documentsSection')}</h2>
              {application.documents.length === 0 ? (
                <p>{t('dashboard.noDocuments')}</p>
              ) : (
                <ul className="admin-document-list">
                  {application.documents.map((document) => (
                    <li key={document.id}>
                      <strong>{document.originalFilename}</strong>
                      <span>
                        {document.fileExtension.toUpperCase()} · {formatSize(document.fileSize)} ·{' '}
                        {formatDate(document.uploadedAt, i18n.language)}
                      </span>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-secondary"
                        onClick={() => void downloadDocument(document.id, document.originalFilename)}
                      >
                        {t('review.download')}
                      </button>
                    </li>
                  ))}
                </ul>
              )}
              {downloadError ? (
                <p className="form-notice" role="alert">
                  {downloadError}
                </p>
              ) : null}
              <p className="admin-private-note">{t('dashboard.documentsPrivate')}</p>
            </article>

            <article className="admin-panel admin-panel-wide">
              <h2>{t('review.historySection')}</h2>
              {history.length === 0 ? (
                <p>{t('review.historyEmpty')}</p>
              ) : (
                <ol className="admin-timeline">
                  {history.map((item) => (
                    <li key={item.id}>
                      <strong>
                        {item.previousStatus
                          ? t('review.historyChange', {
                              from: t(`status.${item.previousStatus}`),
                              to: t(`status.${item.newStatus}`),
                            })
                          : t(`status.${item.newStatus}`)}
                      </strong>
                      <span>
                        {item.changedByName ?? t('review.systemActor')} ·{' '}
                        {formatDate(item.changedAt, i18n.language)}
                      </span>
                    </li>
                  ))}
                </ol>
              )}
            </article>

            <article className="admin-panel admin-panel-wide">
              <h2>{t('review.notesSection')}</h2>
              <p className="admin-private-note">{t('review.notesPrivate')}</p>
              <form className="admin-note-form" onSubmit={(event) => void submitNote(event)}>
                <label htmlFor="admin-note">{t('review.noteLabel')}</label>
                <textarea
                  id="admin-note"
                  rows={3}
                  maxLength={2000}
                  value={noteDraft}
                  onChange={(event) => setNoteDraft(event.target.value)}
                />
                <button type="submit" className="btn btn-primary" disabled={noteBusy}>
                  {t('review.addNote')}
                </button>
              </form>
              {noteError ? (
                <p className="form-notice" role="alert">
                  {noteError}
                </p>
              ) : null}
              {notes.length === 0 ? (
                <p>{t('review.notesEmpty')}</p>
              ) : (
                <ul className="admin-note-list">
                  {notes.map((note) => (
                    <li key={note.id}>
                      <div className="admin-note-meta">
                        <strong>{note.adminName}</strong>
                        <span>{formatDate(note.updatedAt, i18n.language)}</span>
                      </div>
                      {editingNoteId === note.id ? (
                        <div className="admin-note-edit">
                          <textarea
                            rows={3}
                            maxLength={2000}
                            value={editingNote}
                            onChange={(event) => setEditingNote(event.target.value)}
                          />
                          <div className="admin-status-actions">
                            <button
                              type="button"
                              className="btn btn-primary"
                              disabled={noteBusy}
                              onClick={() => void saveEditedNote(note.id)}
                            >
                              {t('review.saveNote')}
                            </button>
                            <button
                              type="button"
                              className="btn btn-outline-secondary"
                              onClick={() => {
                                setEditingNoteId(null)
                                setEditingNote('')
                              }}
                            >
                              {t('review.cancel')}
                            </button>
                          </div>
                        </div>
                      ) : (
                        <p>{note.note}</p>
                      )}
                      {note.ownedByCurrentAdmin && editingNoteId !== note.id ? (
                        <div className="admin-status-actions">
                          <button
                            type="button"
                            className="btn btn-sm btn-outline-secondary"
                            onClick={() => {
                              setEditingNoteId(note.id)
                              setEditingNote(note.note)
                            }}
                          >
                            {t('review.editNote')}
                          </button>
                          <button
                            type="button"
                            className="btn btn-sm btn-outline-danger"
                            disabled={noteBusy}
                            onClick={() => void removeNote(note.id)}
                          >
                            {t('review.deleteNote')}
                          </button>
                        </div>
                      ) : null}
                    </li>
                  ))}
                </ul>
              )}
            </article>
          </div>
        </>
      ) : null}

      {pendingStatus && application ? (
        <div className="admin-dialog-backdrop" role="presentation">
          <div
            className="admin-dialog"
            role="dialog"
            aria-modal="true"
            aria-labelledby="status-confirm-title"
          >
            <h2 id="status-confirm-title">{t('review.confirmTitle')}</h2>
            <p>
              {t('review.confirmMessage', {
                reference: application.applicationReference,
                from: t(`status.${application.applicationStatus}`),
                to: t(`status.${pendingStatus}`),
              })}
            </p>
            <div className="admin-status-actions">
              <button
                type="button"
                className="btn btn-primary"
                disabled={statusBusy}
                onClick={() => void confirmStatusChange()}
              >
                {t('review.confirmAction')}
              </button>
              <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={statusBusy}
                onClick={() => setPendingStatus(null)}
              >
                {t('review.cancel')}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  )
}

function reviewError(
  caught: unknown,
  t: (key: string) => string,
  fallbackKey: string,
  kind: 'status' | 'note',
) {
  if (isAxiosError(caught)) {
    if (caught.response?.status === 409) {
      return t('review.conflict')
    }
    if (caught.response?.status === 400 && kind === 'status') {
      return t('review.invalidTransition')
    }
    if (caught.response?.status === 403) {
      return t('review.noteForbidden')
    }
  }
  return t(fallbackKey)
}

function formatDate(value: string, language: string) {
  return new Intl.DateTimeFormat(language === 'ar' ? 'ar' : 'en', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value))
}

function formatSize(bytes: number) {
  if (bytes < 1024) {
    return `${bytes} B`
  }
  return `${(bytes / 1024).toFixed(1)} KB`
}

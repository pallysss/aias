import { useState, type FormEvent } from 'react'
import { createUser, updateUser } from '../api/users'
import { ApiError } from '../api/http'
import { Modal } from '../components/Modal'
import { useToast } from '../components/Toast'
import { ROLES, STATUSES, type Role, type Status, type User } from '../types'

interface UserFormModalProps {
  /** When set the dialog edits this user, otherwise it creates a new one. */
  user: User | null
  onClose: () => void
  onSaved: () => void
}

interface FormValues {
  username: string
  email: string
  fullName: string
  role: Role
  status: Status
}

type FormErrors = Partial<Record<keyof FormValues, string>>

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const USERNAME_PATTERN = /^[A-Za-z0-9._-]+$/

export const ROLE_LABELS: Record<Role, string> = {
  ROLE_ADMIN: 'Admin',
  ROLE_MANAGER: 'Manager',
  ROLE_USER: 'User',
}

export const STATUS_LABELS: Record<Status, string> = {
  ACTIVE: 'Active',
  INACTIVE: 'Inactive',
  SUSPENDED: 'Suspended',
}

function validate(values: FormValues, editing: boolean): FormErrors {
  const errors: FormErrors = {}
  const username = values.username.trim()
  if (!editing) {
    if (!username) errors.username = 'Username is required.'
    else if (username.length < 3 || username.length > 50) errors.username = 'Username must be 3 to 50 characters.'
    else if (!USERNAME_PATTERN.test(username)) errors.username = 'Use letters, digits, dot, underscore or hyphen only.'
  }
  const email = values.email.trim()
  if (!email) errors.email = 'Email is required.'
  else if (!EMAIL_PATTERN.test(email)) errors.email = 'Enter a valid email address.'
  else if (email.length > 150) errors.email = 'Email must be at most 150 characters.'
  const fullName = values.fullName.trim()
  if (!fullName) errors.fullName = 'Full name is required.'
  else if (fullName.length > 150) errors.fullName = 'Full name must be at most 150 characters.'
  return errors
}

export function UserFormModal({ user, onClose, onSaved }: UserFormModalProps) {
  const toast = useToast()
  const editing = user !== null
  const [values, setValues] = useState<FormValues>({
    username: user?.username ?? '',
    email: user?.email ?? '',
    fullName: user?.fullName ?? '',
    role: user?.role ?? 'ROLE_USER',
    status: user?.status ?? 'ACTIVE',
  })
  const [errors, setErrors] = useState<FormErrors>({})
  const [busy, setBusy] = useState(false)

  function setField<K extends keyof FormValues>(key: K, value: FormValues[K]) {
    setValues((current) => ({ ...current, [key]: value }))
    setErrors((current) => ({ ...current, [key]: undefined }))
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const found = validate(values, editing)
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setBusy(true)
    try {
      const payload = {
        email: values.email.trim(),
        fullName: values.fullName.trim(),
        role: values.role,
        status: values.status,
      }
      const response = editing
        ? await updateUser(user.id, payload)
        : await createUser({ username: values.username.trim(), ...payload })
      toast.success(response.message)
      onSaved()
    } catch (e) {
      if (e instanceof ApiError) {
        if (e.fieldErrors.length > 0) {
          const mapped: FormErrors = {}
          for (const fe of e.fieldErrors) {
            if (fe.field in values) mapped[fe.field as keyof FormValues] = fe.message
          }
          setErrors(mapped)
        }
        toast.error(e.message)
      } else {
        toast.error('Something went wrong while saving the user.')
      }
    } finally {
      setBusy(false)
    }
  }

  const formId = 'user-form'
  const inputClass = (field: keyof FormValues) =>
    'w-full rounded-md border px-3 py-2 text-sm disabled:bg-canvas disabled:text-muted ' +
    (errors[field] ? 'border-danger' : 'border-line')

  return (
    <Modal
      title={editing ? `Edit ${user.username}` : 'Create user'}
      onClose={onClose}
      locked={busy}
      footer={
        <>
          <button
            type="button"
            onClick={onClose}
            disabled={busy}
            className="rounded-md border border-line bg-panel px-4 py-2 text-sm font-medium hover:bg-canvas disabled:opacity-50"
          >
            Cancel
          </button>
          <button
            type="submit"
            form={formId}
            disabled={busy}
            className="rounded-md bg-accent px-4 py-2 text-sm font-medium text-white hover:bg-accent-strong disabled:opacity-60"
          >
            {busy ? 'Saving…' : editing ? 'Save changes' : 'Create user'}
          </button>
        </>
      }
    >
      <form id={formId} onSubmit={handleSubmit} noValidate className="space-y-4">
        <div>
          <label htmlFor="uf-username" className="mb-1 block text-sm font-medium">Username</label>
          <input
            id="uf-username"
            value={values.username}
            disabled={editing}
            autoFocus={!editing}
            onChange={(e) => setField('username', e.target.value)}
            aria-invalid={!!errors.username}
            aria-describedby={errors.username ? 'uf-username-error' : undefined}
            className={inputClass('username')}
          />
          {errors.username && <p id="uf-username-error" className="mt-1 text-xs text-danger">{errors.username}</p>}
          {editing && <p className="mt-1 text-xs text-muted">Usernames cannot be changed.</p>}
        </div>

        <div>
          <label htmlFor="uf-fullname" className="mb-1 block text-sm font-medium">Full name</label>
          <input
            id="uf-fullname"
            value={values.fullName}
            autoFocus={editing}
            onChange={(e) => setField('fullName', e.target.value)}
            aria-invalid={!!errors.fullName}
            aria-describedby={errors.fullName ? 'uf-fullname-error' : undefined}
            className={inputClass('fullName')}
          />
          {errors.fullName && <p id="uf-fullname-error" className="mt-1 text-xs text-danger">{errors.fullName}</p>}
        </div>

        <div>
          <label htmlFor="uf-email" className="mb-1 block text-sm font-medium">Email</label>
          <input
            id="uf-email"
            type="email"
            value={values.email}
            onChange={(e) => setField('email', e.target.value)}
            aria-invalid={!!errors.email}
            aria-describedby={errors.email ? 'uf-email-error' : undefined}
            className={inputClass('email')}
          />
          {errors.email && <p id="uf-email-error" className="mt-1 text-xs text-danger">{errors.email}</p>}
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label htmlFor="uf-role" className="mb-1 block text-sm font-medium">Role</label>
            <select
              id="uf-role"
              value={values.role}
              onChange={(e) => setField('role', e.target.value as Role)}
              className={inputClass('role')}
            >
              {ROLES.map((r) => (
                <option key={r} value={r}>{ROLE_LABELS[r]}</option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="uf-status" className="mb-1 block text-sm font-medium">Status</label>
            <select
              id="uf-status"
              value={values.status}
              onChange={(e) => setField('status', e.target.value as Status)}
              className={inputClass('status')}
            >
              {STATUSES.map((s) => (
                <option key={s} value={s}>{STATUS_LABELS[s]}</option>
              ))}
            </select>
          </div>
        </div>
      </form>
    </Modal>
  )
}

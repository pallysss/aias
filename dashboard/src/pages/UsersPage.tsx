import { useCallback, useEffect, useRef, useState } from 'react'
import { deleteUser, listUsers } from '../api/users'
import { ApiError } from '../api/http'
import { ConfirmDialog } from '../components/ConfirmDialog'
import { useToast } from '../components/Toast'
import type { PageResponse, Role, Status, User } from '../types'
import { ROLE_LABELS, STATUS_LABELS, UserFormModal } from './UserFormModal'

const PAGE_SIZE = 10

const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })

const STATUS_STYLES: Record<Status, string> = {
  ACTIVE: 'bg-ok-soft text-ok',
  INACTIVE: 'bg-canvas text-muted',
  SUSPENDED: 'bg-warn-soft text-warn',
}

const ROLE_STYLES: Record<Role, string> = {
  ROLE_ADMIN: 'bg-accent-soft text-accent-strong',
  ROLE_MANAGER: 'bg-canvas text-ink',
  ROLE_USER: 'bg-canvas text-muted',
}

type Dialog = { kind: 'create' } | { kind: 'edit'; user: User } | { kind: 'delete'; user: User } | null

export function UsersPage() {
  const toast = useToast()
  const [searchInput, setSearchInput] = useState('')
  const [search, setSearch] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState<PageResponse<User> | null>(null)
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [dialog, setDialog] = useState<Dialog>(null)
  const [deleting, setDeleting] = useState(false)
  const [reloadTick, setReloadTick] = useState(0)
  const latestRequest = useRef(0)

  // Debounce the search box and go back to the first page when the term changes.
  useEffect(() => {
    const timer = window.setTimeout(() => {
      setSearch(searchInput.trim())
      setPage(0)
    }, 350)
    return () => window.clearTimeout(timer)
  }, [searchInput])

  useEffect(() => {
    const requestId = ++latestRequest.current
    setLoading(true)
    listUsers(search, page, PAGE_SIZE)
      .then((response) => {
        if (requestId !== latestRequest.current) return
        setData(response.data)
        setLoadError(null)
      })
      .catch((e: unknown) => {
        if (requestId !== latestRequest.current) return
        const message = e instanceof ApiError ? e.message : 'Could not load users.'
        setLoadError(message)
        if (!(e instanceof ApiError && e.status === 401)) toast.error(message)
      })
      .finally(() => {
        if (requestId === latestRequest.current) setLoading(false)
      })
  }, [search, page, reloadTick, toast])

  const reload = useCallback(() => setReloadTick((t) => t + 1), [])

  async function confirmDelete() {
    if (dialog?.kind !== 'delete') return
    const target = dialog.user
    setDeleting(true)
    try {
      const response = await deleteUser(target.id)
      toast.success(response.message)
      setDialog(null)
      // If the last row of a later page was removed, step back one page.
      if (data && data.content.length === 1 && page > 0) setPage(page - 1)
      else reload()
    } catch (e) {
      toast.error(e instanceof ApiError ? e.message : 'Could not delete the user.')
    } finally {
      setDeleting(false)
    }
  }

  const users = data?.content ?? []
  const total = data?.totalElements ?? 0
  const totalPages = data?.totalPages ?? 0
  const from = total === 0 ? 0 : page * PAGE_SIZE + 1
  const to = Math.min((page + 1) * PAGE_SIZE, total)

  return (
    <div className="mx-auto max-w-6xl">
      <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold">Users</h1>
          <p className="text-sm text-muted">Manage who can access AIAS and what they can do.</p>
        </div>
        <button
          type="button"
          onClick={() => setDialog({ kind: 'create' })}
          className="rounded-md bg-accent px-4 py-2 text-sm font-medium text-white hover:bg-accent-strong"
        >
          Create user
        </button>
      </div>

      <div className="rounded-lg border border-line bg-panel shadow-sm">
        <div className="border-b border-line p-4">
          <label htmlFor="user-search" className="sr-only">Search users</label>
          <input
            id="user-search"
            type="search"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Search by username, name or email"
            className="w-full max-w-sm rounded-md border border-line px-3 py-2 text-sm"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full min-w-[56rem] text-left text-sm">
            <thead className="border-b border-line bg-canvas/60 text-xs font-semibold text-muted">
              <tr>
                <th scope="col" className="px-4 py-3">ID</th>
                <th scope="col" className="px-4 py-3">Username</th>
                <th scope="col" className="px-4 py-3">Full name</th>
                <th scope="col" className="px-4 py-3">Email</th>
                <th scope="col" className="px-4 py-3">Role</th>
                <th scope="col" className="px-4 py-3">Status</th>
                <th scope="col" className="px-4 py-3">Created</th>
                <th scope="col" className="px-4 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody aria-busy={loading}>
              {users.map((u) => (
                <tr key={u.id} className="border-b border-line last:border-0 hover:bg-canvas/50">
                  <td className="px-4 py-3 tabular-nums text-muted">{u.id}</td>
                  <td className="px-4 py-3 font-medium">{u.username}</td>
                  <td className="px-4 py-3">{u.fullName}</td>
                  <td className="px-4 py-3 text-muted">{u.email}</td>
                  <td className="px-4 py-3">
                    <span className={'rounded-full px-2.5 py-0.5 text-xs font-medium ' + (ROLE_STYLES[u.role] ?? 'bg-canvas')}>
                      {ROLE_LABELS[u.role] ?? u.role}
                    </span>
                  </td>
                  <td className="px-4 py-3">
                    <span className={'rounded-full px-2.5 py-0.5 text-xs font-medium ' + (STATUS_STYLES[u.status] ?? 'bg-canvas')}>
                      {STATUS_LABELS[u.status] ?? u.status}
                    </span>
                  </td>
                  <td className="whitespace-nowrap px-4 py-3 text-muted">{dateFormat.format(new Date(u.createdAt))}</td>
                  <td className="whitespace-nowrap px-4 py-3 text-right">
                    <button
                      type="button"
                      onClick={() => setDialog({ kind: 'edit', user: u })}
                      aria-label={`Edit ${u.username}`}
                      className="rounded px-2 py-1 text-sm font-medium text-accent hover:bg-accent-soft"
                    >
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => setDialog({ kind: 'delete', user: u })}
                      aria-label={`Delete ${u.username}`}
                      className="ml-1 rounded px-2 py-1 text-sm font-medium text-danger hover:bg-danger-soft"
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {!loading && users.length === 0 && (
                <tr>
                  <td colSpan={8} className="px-4 py-12 text-center text-sm text-muted">
                    {loadError
                      ? loadError
                      : search
                        ? `No users match “${search}”. Try a different search.`
                        : 'No users yet. Select Create user to add the first one.'}
                  </td>
                </tr>
              )}
              {loading && users.length === 0 && (
                <tr>
                  <td colSpan={8} className="px-4 py-12 text-center text-sm text-muted">Loading users…</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-line px-4 py-3 text-sm">
          <span className="text-muted">
            {total === 0 ? 'No results' : `Showing ${from}–${to} of ${total}`}
          </span>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setPage((p) => Math.max(p - 1, 0))}
              disabled={page === 0 || loading}
              className="rounded-md border border-line px-3 py-1.5 font-medium hover:bg-canvas disabled:opacity-40"
            >
              Previous
            </button>
            <span className="px-1 tabular-nums text-muted">
              Page {totalPages === 0 ? 0 : page + 1} of {totalPages}
            </span>
            <button
              type="button"
              onClick={() => setPage((p) => p + 1)}
              disabled={page + 1 >= totalPages || loading}
              className="rounded-md border border-line px-3 py-1.5 font-medium hover:bg-canvas disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </div>
      </div>

      {(dialog?.kind === 'create' || dialog?.kind === 'edit') && (
        <UserFormModal
          user={dialog.kind === 'edit' ? dialog.user : null}
          onClose={() => setDialog(null)}
          onSaved={() => {
            setDialog(null)
            reload()
          }}
        />
      )}

      {dialog?.kind === 'delete' && (
        <ConfirmDialog
          title="Delete user"
          message={`Delete ${dialog.user.fullName} (${dialog.user.username})? This cannot be undone.`}
          confirmLabel="Delete user"
          busy={deleting}
          onConfirm={confirmDelete}
          onCancel={() => setDialog(null)}
        />
      )}
    </div>
  )
}

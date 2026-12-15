import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { MENU_ITEMS } from './menu'

export function AppLayout() {
  const { session, logout } = useAuth()
  const navigate = useNavigate()

  function handleSignOut() {
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <div className="flex min-h-full">
      <aside className="flex w-60 shrink-0 flex-col bg-ink text-white">
        <div className="flex h-16 items-center gap-3 border-b border-white/10 px-5">
          <span className="flex h-8 w-8 items-center justify-center rounded-md bg-accent text-sm font-bold tracking-wide">A</span>
          <span className="text-lg font-semibold tracking-wide">AIAS</span>
        </div>
        <nav className="flex-1 px-3 py-4" aria-label="Main">
          <ul className="space-y-1">
            {MENU_ITEMS.map((item) => (
              <li key={item.key}>
                <NavLink
                  to={item.path}
                  className={({ isActive }) =>
                    'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition-colors ' +
                    (isActive ? 'bg-white/12 text-white' : 'text-white/70 hover:bg-white/8 hover:text-white')
                  }
                >
                  {item.icon}
                  {item.label}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-16 items-center justify-end gap-4 border-b border-line bg-panel px-6">
          <span className="text-sm text-muted">
            Signed in as <span className="font-medium text-ink">{session?.username}</span>
          </span>
          <button
            type="button"
            onClick={handleSignOut}
            className="rounded-md border border-line px-3 py-1.5 text-sm font-medium text-ink hover:bg-canvas"
          >
            Sign out
          </button>
        </header>
        <main className="flex-1 overflow-x-auto p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

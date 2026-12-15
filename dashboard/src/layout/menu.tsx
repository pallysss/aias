import type { ReactNode } from 'react'

export interface MenuItem {
  key: string
  label: string
  path: string
  icon: ReactNode
}

function UsersIcon() {
  return (
    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <circle cx="9" cy="8" r="3.2" />
      <path d="M2.8 19.5c.6-3.3 3.1-5.2 6.2-5.2s5.6 1.9 6.2 5.2" />
      <circle cx="17.2" cy="9.2" r="2.4" />
      <path d="M17.6 14.4c2 .3 3.3 1.8 3.7 4.2" />
    </svg>
  )
}

/**
 * Sidebar navigation. To add a menu, append an entry here and add a matching <Route> in App.tsx.
 */
export const MENU_ITEMS: MenuItem[] = [
  { key: 'users', label: 'User', path: '/users', icon: <UsersIcon /> },
]

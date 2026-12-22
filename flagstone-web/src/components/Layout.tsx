import { useState } from 'react'
import { Link, Outlet } from 'react-router'
import { logOut, type User } from '../api/auth'
import Brand from './Brand'

interface LayoutProps {
  user: User
  onLogout: () => void
}

const Layout = ({ user, onLogout }: LayoutProps) => {
  const [error, setError] = useState('')

  const handleLogout = () =>
    logOut()
      .then(onLogout)
      .catch((e: Error) => setError(e.message))

  return (
    <>
      <header className="topbar">
        <Link to="/">
          <Brand />
        </Link>
        <span className="muted">{user.email}</span>
        <button className="secondary" onClick={handleLogout}>
          Log out
        </button>
      </header>
      <main className="page">
        {error && <p role="alert">{error}</p>}
        <Outlet />
      </main>
    </>
  )
}

export default Layout

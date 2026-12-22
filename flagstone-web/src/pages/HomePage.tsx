import { useState } from 'react'
import { logOut, type User } from '../api/auth'
import Brand from '../components/Brand'

interface HomePageProps {
  user: User
  onLogout: () => void
}

const HomePage = ({ user, onLogout }: HomePageProps) => {
  const [error, setError] = useState('')

  const handleLogout = () =>
    logOut()
      .then(onLogout)
      .catch((e: Error) => setError(e.message))

  return (
    <>
      <header className="topbar">
        <Brand />
        <span className="muted">{user.email}</span>
        <button className="secondary" onClick={handleLogout}>
          Log out
        </button>
      </header>
      <main className="page">
        {error && <p role="alert">{error}</p>}
        <h1>Projects</h1>
        <p className="muted">You don't have any projects yet.</p>
      </main>
    </>
  )
}

export default HomePage

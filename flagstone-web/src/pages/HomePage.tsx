import { useState } from 'react'
import { logOut, type User } from '../api/auth'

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
    <main>
      <h1>Flagstone</h1>
      <p>Logged in as {user.email}</p>
      {error && <p role="alert">{error}</p>}
      <button onClick={handleLogout}>Log out</button>
    </main>
  )
}

export default HomePage

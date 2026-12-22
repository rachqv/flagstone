import { useEffect, useState } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import { getCurrentUser, type User } from './api/auth'
import AuthPage from './pages/AuthPage'
import HomePage from './pages/HomePage'

const App = () => {
  // undefined: not checked yet, null: logged out
  const [user, setUser] = useState<User | null>()
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    getCurrentUser()
      .then(setUser)
      .catch(() => setFailed(true))
  }, [])

  if (failed) {
    return (
      <main className="centered">
        <p role="alert">Can't reach the server.</p>
      </main>
    )
  }
  if (user === undefined) return <main className="centered">Loading…</main>

  if (user === null) {
    return (
      <Routes>
        <Route
          path="/login"
          element={<AuthPage key="login" mode="login" onLogin={setUser} />}
        />
        <Route
          path="/signup"
          element={<AuthPage key="signup" mode="signup" onLogin={setUser} />}
        />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    )
  }

  return (
    <Routes>
      <Route
        path="/"
        element={<HomePage user={user} onLogout={() => setUser(null)} />}
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App

import { useEffect, useState } from 'react'
import { Navigate, Route, Routes } from 'react-router'
import { getCurrentUser, type User } from './api/auth'
import Layout from './components/Layout'
import AuthPage from './pages/AuthPage'
import NotFoundPage from './pages/NotFoundPage'
import ProjectPage from './pages/ProjectPage'
import ProjectsPage from './pages/ProjectsPage'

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
      <Route element={<Layout user={user} onLogout={() => setUser(null)} />}>
        <Route path="/" element={<ProjectsPage />} />
        <Route path="/projects/:projectId" element={<ProjectPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
      <Route path="/login" element={<Navigate to="/" replace />} />
      <Route path="/signup" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default App

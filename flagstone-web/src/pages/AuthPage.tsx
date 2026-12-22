import { useState } from 'react'
import { Link } from 'react-router'
import { getCurrentUser, logIn, signUp, type User } from '../api/auth'

interface AuthPageProps {
  mode: 'login' | 'signup'
  onLogin: (user: User | null) => void
}

const AuthPage = ({ mode, onLogin }: AuthPageProps) => {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const isSignUp = mode === 'signup'
  const title = isSignUp ? 'Sign up' : 'Log in'

  const submit = async () => {
    setError('')
    setSubmitting(true)
    try {
      if (isSignUp) await signUp(email, password)
      await logIn(email, password)
      onLogin(await getCurrentUser())
    } catch (e) {
      setError((e as Error).message)
      setSubmitting(false)
    }
  }

  return (
    <main>
      <h1>{title}</h1>
      <form
        onSubmit={(event) => {
          event.preventDefault()
          void submit()
        }}
      >
        <p>
          <label>
            Email{' '}
            <input
              type="email"
              autoComplete="username"
              maxLength={254}
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </label>
        </p>
        <p>
          <label>
            Password{' '}
            <input
              type="password"
              autoComplete={isSignUp ? 'new-password' : 'current-password'}
              minLength={isSignUp ? 8 : undefined}
              required
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </label>
        </p>
        {error && <p role="alert">{error}</p>}
        <button disabled={submitting}>{title}</button>
      </form>
      {isSignUp ? (
        <Link to="/login">Already have an account? Log in</Link>
      ) : (
        <Link to="/signup">New here? Sign up</Link>
      )}
    </main>
  )
}

export default AuthPage

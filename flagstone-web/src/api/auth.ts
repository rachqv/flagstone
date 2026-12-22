export interface User {
  id: number
  email: string
}

export const getCurrentUser = async (): Promise<User | null> => {
  const response = await fetch('/api/auth/me')
  if (response.status === 401) return null
  if (!response.ok) throw new Error("Can't reach the server")
  return response.json()
}

export const signUp = (email: string, password: string) =>
  post(
    '/api/auth/signup',
    {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    },
    {
      400: 'Enter a valid email and a password of 8 to 72 characters',
      409: 'That email is already registered',
    },
  )

export const logIn = (email: string, password: string) =>
  post(
    '/api/auth/login',
    { body: new URLSearchParams({ email, password }) },
    { 401: 'Wrong email or password' },
  )

export const logOut = () => post('/api/auth/logout')

const post = async (
  url: string,
  init: RequestInit = {},
  errors: Record<number, string> = {},
) => {
  // Login and logout clear the CSRF cookie, and any GET sets a new one.
  if (!csrfToken()) await getCurrentUser()

  const headers = new Headers(init.headers)
  headers.set('X-XSRF-TOKEN', csrfToken() ?? '')

  const response = await fetch(url, { ...init, method: 'POST', headers })
  if (!response.ok) {
    throw new Error(
      errors[response.status] ?? 'Something went wrong. Try again.',
    )
  }
}

const csrfToken = () => document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1]

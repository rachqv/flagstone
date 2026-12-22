import { send } from './http'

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
  send(
    'POST',
    '/api/auth/signup',
    { email, password },
    {
      400: 'Enter a valid email and a password of 8 to 72 characters',
      409: 'That email is already registered',
    },
  )

export const logIn = (email: string, password: string) =>
  send('POST', '/api/auth/login', new URLSearchParams({ email, password }), {
    401: 'Wrong email or password',
  })

export const logOut = () => send('POST', '/api/auth/logout')

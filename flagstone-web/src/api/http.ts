const DEFAULT_ERROR = 'Something went wrong. Reload the page and try again.'

export const get = async <T>(url: string): Promise<T> => {
  const response = await fetch(url)
  if (!response.ok) throw new Error(DEFAULT_ERROR, { cause: response.status })
  return response.json()
}

export const send = async (
  method: 'POST' | 'PATCH' | 'DELETE',
  url: string,
  body?: object,
  errors: Record<number, string> = {},
) => {
  // Login and logout clear the CSRF cookie, and any GET sets a new one.
  if (!csrfToken()) await fetch('/api/auth/me')

  const isForm = body instanceof URLSearchParams
  const response = await fetch(url, {
    method,
    headers: {
      'X-XSRF-TOKEN': csrfToken() ?? '',
      ...(!isForm && { 'Content-Type': 'application/json' }),
    },
    body: isForm ? body : JSON.stringify(body),
  })
  if (!response.ok) throw new Error(errors[response.status] ?? DEFAULT_ERROR)
}

const csrfToken = () => document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1]

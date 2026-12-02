// Every call goes to the API Gateway (via the /api proxy) with the JWT as a Bearer token.
const BASE = '/api'

export function getSession() {
  try {
    return JSON.parse(localStorage.getItem('ug_session'))
  } catch {
    return null
  }
}

export function saveSession(session) {
  if (session) localStorage.setItem('ug_session', JSON.stringify(session))
  else localStorage.removeItem('ug_session')
}

export async function api(path, { method = 'GET', body } = {}) {
  const session = getSession()
  const headers = { 'Content-Type': 'application/json' }
  if (session?.token) headers.Authorization = `Bearer ${session.token}`

  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  })

  const text = await res.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text
  }

  if (!res.ok) {
    const message =
      (data && (data.message || data.error)) || `Request failed (${res.status})`
    const err = new Error(message)
    err.status = res.status
    throw err
  }
  return data
}

import Keycloak from 'keycloak-js'

export const identity = new Keycloak({
  url: 'http://localhost:8081', realm: 'consenthub', clientId: 'consenthub-web',
})

export const session = identity.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })

export async function api<T>(path: string, payload?: object): Promise<T> {
  await identity.updateToken(20)
  const response = await fetch('/api/v1' + path, {
    method: payload === undefined ? 'GET' : 'POST',
    headers: { Authorization: 'Bearer ' + identity.token, 'Content-Type': 'application/json' },
    body: payload === undefined ? undefined : JSON.stringify(payload),
    cache: 'no-store',
  })
  if (!response.ok) {
    const contentType = response.headers.get('content-type') ?? ''
    if (contentType.includes('application/json')) {
      const problem = await response.json() as { message?: string; detail?: string; error?: string }
      if (problem.message) throw new Error(problem.message)
      if (problem.detail) throw new Error(problem.detail)
    }
    switch (response.status) {
      case 400: throw new Error('The request is invalid. Check the entered values.')
      case 401: throw new Error('Your session has expired. Sign in again.')
      case 403: throw new Error('Access denied.')
      case 404: throw new Error('This item is unavailable.')
      case 409: throw new Error('That identifier is already in use.')
      default: throw new Error('The service is temporarily unavailable.')
    }
  }
  return response.status === 204 ? undefined as T : await response.json() as T
}

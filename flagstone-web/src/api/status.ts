export interface BackendStatus {
  message: string
  serverTime: string
}

export const fetchStatus = async (): Promise<BackendStatus> => {
  const response = await fetch('/api/status')
  if (!response.ok) {
    throw new Error(`Backend responded with ${response.status}`)
  }
  return response.json()
}

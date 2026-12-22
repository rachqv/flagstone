import { get, send } from './http'

export interface Project {
  id: number
  name: string
}

export interface Flag {
  id: number
  name: string
  enabled: boolean
}

const NAME_TAKEN = { 409: 'That name is already taken' }

export const getProjects = () => get<Project[]>('/api/projects')

export const getProject = (id: string) => get<Project>(`/api/projects/${id}`)

export const createProject = (name: string) =>
  send('POST', '/api/projects', { name }, NAME_TAKEN)

export const getFlags = (projectId: string) =>
  get<Flag[]>(`/api/projects/${projectId}/flags`)

export const createFlag = (projectId: string, name: string) =>
  send('POST', `/api/projects/${projectId}/flags`, { name }, NAME_TAKEN)

export const setFlagEnabled = (
  projectId: string,
  flagId: number,
  enabled: boolean,
) => send('PATCH', `/api/projects/${projectId}/flags/${flagId}`, { enabled })

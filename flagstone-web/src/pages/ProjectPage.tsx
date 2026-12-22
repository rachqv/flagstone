import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import {
  createFlag,
  getFlags,
  getProject,
  setFlagEnabled,
  type Flag,
  type Project,
} from '../api/projects'
import AddForm from '../components/AddForm'

const ProjectPage = () => {
  const { projectId = '' } = useParams()
  const [project, setProject] = useState<Project>()
  const [flags, setFlags] = useState<Flag[]>([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getProject(projectId), getFlags(projectId)])
      .then(([project, flags]) => {
        setProject(project)
        setFlags(flags)
      })
      .catch((e: Error) => setError(e.message))
  }, [projectId])

  const addFlag = async (name: string) => {
    await createFlag(projectId, name)
    setFlags(await getFlags(projectId))
  }

  const toggleFlag = async (flag: Flag) => {
    setError('')
    try {
      await setFlagEnabled(projectId, flag.id, !flag.enabled)
      setFlags(await getFlags(projectId))
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <>
      <Link to="/">← Projects</Link>
      {error && <p role="alert">{error}</p>}
      {project && (
        <>
          <h1>{project.name}</h1>
          <AddForm
            label="Flag name"
            placeholder="New flag, such as new-checkout"
            pattern="[a-z0-9]+(-[a-z0-9]+)*"
            hint="Use lowercase letters, numbers and single hyphens"
            onAdd={addFlag}
          />
          {flags.length === 0 && (
            <p className="muted">This project doesn't have any flags yet.</p>
          )}
          <ul className="list">
            {flags.map((flag) => (
              <li key={flag.id}>
                <label>
                  {flag.name}
                  <input
                    type="checkbox"
                    role="switch"
                    checked={flag.enabled}
                    onChange={() => void toggleFlag(flag)}
                  />
                </label>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}

export default ProjectPage

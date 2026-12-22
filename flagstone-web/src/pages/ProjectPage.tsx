import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import {
  createFlag,
  deleteFlag,
  deleteProject,
  getFlags,
  getProject,
  renameProject,
  setFlagEnabled,
  type Flag,
  type Project,
} from '../api/projects'
import FlagItem from '../components/FlagItem'
import InlineForm from '../components/InlineForm'
import NotFoundPage from './NotFoundPage'

const ProjectPage = () => {
  const { projectId = '' } = useParams()
  const navigate = useNavigate()
  const [project, setProject] = useState<Project>()
  const [flags, setFlags] = useState<Flag[]>([])
  const [renaming, setRenaming] = useState(false)
  const [error, setError] = useState<Error>()

  useEffect(() => {
    Promise.all([getProject(projectId), getFlags(projectId)])
      .then(([project, flags]) => {
        setProject(project)
        setFlags(flags)
      })
      .catch(setError)
  }, [projectId])

  const rename = async (data: FormData) => {
    await renameProject(projectId, data.get('name') as string)
    setProject(await getProject(projectId))
    setRenaming(false)
  }

  const removeProject = () => {
    if (!confirm(`Delete "${project?.name}" and all its flags?`)) return
    deleteProject(projectId)
      .then(() => navigate('/'))
      .catch(setError)
  }

  const refreshFlags = async () => setFlags(await getFlags(projectId))

  const addFlag = async (data: FormData) => {
    await createFlag(
      projectId,
      data.get('name') as string,
      data.get('description') as string,
    )
    await refreshFlags()
  }

  const toggleFlag = (flag: Flag) => {
    setFlagEnabled(projectId, flag.id, !flag.enabled)
      .then(refreshFlags)
      .catch(setError)
  }

  const removeFlag = (flag: Flag) => {
    if (!confirm(`Delete the flag "${flag.name}"?`)) return
    deleteFlag(projectId, flag.id).then(refreshFlags).catch(setError)
  }

  if (error?.cause === 404 || error?.cause === 400) return <NotFoundPage />
  if (error) return <p role="alert">{error.message}</p>
  if (!project) return <p>Loading…</p>

  return (
    <>
      <Link to="/">← Projects</Link>
      {renaming ? (
        <InlineForm button="Save" onSubmit={rename}>
          <input
            name="name"
            aria-label="Project name"
            defaultValue={project.name}
            maxLength={100}
            required
            autoFocus
          />
        </InlineForm>
      ) : (
        <div className="title">
          <h1>{project.name}</h1>
          <button className="secondary" onClick={() => setRenaming(true)}>
            Rename
          </button>
          <button className="secondary" onClick={removeProject}>
            Delete
          </button>
        </div>
      )}
      <InlineForm button="Add" onSubmit={addFlag}>
        <input
          name="name"
          aria-label="Flag name"
          placeholder="New flag, such as new-checkout"
          pattern="[a-z0-9]+(-[a-z0-9]+)*"
          title="Use lowercase letters, numbers and single hyphens"
          maxLength={100}
          required
        />
        <input
          name="description"
          aria-label="Description"
          placeholder="What it controls (optional)"
          maxLength={200}
        />
      </InlineForm>
      {flags.length === 0 && (
        <p className="muted">This project doesn't have any flags yet.</p>
      )}
      <ul className="list">
        {flags.map((flag) => (
          <FlagItem
            key={flag.id}
            flag={flag}
            onToggle={() => toggleFlag(flag)}
            onDelete={() => removeFlag(flag)}
          />
        ))}
      </ul>
    </>
  )
}

export default ProjectPage

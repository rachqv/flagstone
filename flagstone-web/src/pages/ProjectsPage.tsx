import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { createProject, getProjects, type Project } from '../api/projects'
import AddForm from '../components/AddForm'

const ProjectsPage = () => {
  const [projects, setProjects] = useState<Project[]>()
  const [error, setError] = useState('')

  useEffect(() => {
    getProjects()
      .then(setProjects)
      .catch((e: Error) => setError(e.message))
  }, [])

  const addProject = async (name: string) => {
    await createProject(name)
    setProjects(await getProjects())
  }

  if (error) return <p role="alert">{error}</p>
  if (!projects) return <p>Loading…</p>

  return (
    <>
      <h1>Projects</h1>
      <AddForm
        label="Project name"
        placeholder="New project, such as My Shop"
        onAdd={addProject}
      />
      {projects.length === 0 && (
        <p className="muted">You don't have any projects yet.</p>
      )}
      <ul className="list">
        {projects.map((project) => (
          <li key={project.id}>
            <Link to={`/projects/${project.id}`}>{project.name}</Link>
          </li>
        ))}
      </ul>
    </>
  )
}

export default ProjectsPage

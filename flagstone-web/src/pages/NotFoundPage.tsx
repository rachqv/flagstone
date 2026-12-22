import { Link } from 'react-router'

const NotFoundPage = () => (
  <>
    <h1>Page not found</h1>
    <p className="muted">It may have been deleted, or the link is wrong.</p>
    <Link to="/">Go to your projects</Link>
  </>
)

export default NotFoundPage

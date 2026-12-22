import { useEffect, useState } from 'react'
import { fetchStatus } from './api/status'

const App = () => {
  const [message, setMessage] = useState('Loading…')

  useEffect(() => {
    fetchStatus()
      .then((status) => setMessage(status.message))
      .catch(() => setMessage("Can't reach the backend"))
  }, [])

  return (
    <main>
      <h1>Flagstone</h1>
      <p>{message}</p>
    </main>
  )
}

export default App

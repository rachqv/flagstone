import { useState, type ReactNode } from 'react'

interface InlineFormProps {
  button: string
  onSubmit: (data: FormData) => Promise<void>
  children: ReactNode
}

const InlineForm = ({ button, onSubmit, children }: InlineFormProps) => {
  const [error, setError] = useState('')

  const submit = async (form: HTMLFormElement) => {
    setError('')
    try {
      await onSubmit(new FormData(form))
      form.reset()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <form
      className="inline-form"
      onSubmit={(event) => {
        event.preventDefault()
        void submit(event.currentTarget)
      }}
    >
      {children}
      <button>{button}</button>
      {error && <p role="alert">{error}</p>}
    </form>
  )
}

export default InlineForm

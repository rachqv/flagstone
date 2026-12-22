import { useState } from 'react'

interface AddFormProps {
  label: string
  placeholder: string
  pattern?: string
  hint?: string
  onAdd: (name: string) => Promise<void>
}

const AddForm = ({
  label,
  placeholder,
  pattern,
  hint,
  onAdd,
}: AddFormProps) => {
  const [name, setName] = useState('')
  const [error, setError] = useState('')

  const submit = async () => {
    setError('')
    try {
      await onAdd(name)
      setName('')
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <form
      className="add-form"
      onSubmit={(event) => {
        event.preventDefault()
        void submit()
      }}
    >
      <input
        aria-label={label}
        placeholder={placeholder}
        pattern={pattern}
        title={hint}
        maxLength={100}
        required
        value={name}
        onChange={(event) => setName(event.target.value)}
      />
      <button>Add</button>
      {error && <p role="alert">{error}</p>}
    </form>
  )
}

export default AddForm

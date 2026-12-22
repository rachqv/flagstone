import type { Flag } from '../api/projects'

interface FlagItemProps {
  flag: Flag
  onToggle: () => void
  onDelete: () => void
}

const FlagItem = ({ flag, onToggle, onDelete }: FlagItemProps) => (
  <li>
    <label>
      <span>
        {flag.name}
        {flag.description && <small>{flag.description}</small>}
      </span>
      <input
        type="checkbox"
        role="switch"
        checked={flag.enabled}
        onChange={onToggle}
      />
    </label>
    <button
      className="secondary"
      aria-label={`Delete ${flag.name}`}
      onClick={onDelete}
    >
      Delete
    </button>
  </li>
)

export default FlagItem

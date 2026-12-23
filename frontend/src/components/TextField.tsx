interface Props {
  id: string
  label: string
  value: string
  onChange: (value: string) => void
  type?: 'text' | 'email' | 'password'
  autoComplete?: string
  hint?: string
  /** A message under the field; also marks the field as invalid for screen readers. */
  error?: string
}

/** A labelled text input with an optional hint and error message, as in the form prototypes. */
export default function TextField({ id, label, value, onChange, type = 'text', autoComplete, hint, error }: Props) {
  const describedBy = error ? `${id}-error` : hint ? `${id}-hint` : undefined
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input
        id={id}
        type={type}
        className={error ? 'input error' : 'input'}
        value={value}
        autoComplete={autoComplete}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy}
        onChange={(event) => onChange(event.target.value)}
      />
      {error
        ? <div className="field-error" id={`${id}-error`}>{error}</div>
        : hint && <div className="hint" id={`${id}-hint`}>{hint}</div>}
    </div>
  )
}

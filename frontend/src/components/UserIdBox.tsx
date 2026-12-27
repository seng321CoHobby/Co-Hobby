import { useState } from 'react'

/** The full user ID with a copy button. */
export default function UserIdBox({ userId }: { userId: string }) {
  const [copied, setCopied] = useState(false)

  async function copy() {
    try {
      await navigator.clipboard.writeText(userId)
      setCopied(true)
    } catch {
      // No clipboard access: the ID stays on screen to select by hand.
    }
  }

  return (
    <div className="idbox">
      <span className="mono">{userId}</span>
      <button type="button" className="btn link" onClick={copy}>{copied ? 'Copied' : 'Copy my ID'}</button>
    </div>
  )
}

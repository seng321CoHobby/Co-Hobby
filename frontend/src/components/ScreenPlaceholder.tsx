import { Fragment, type ReactNode } from 'react'

const ISSUES_URL = 'https://github.com/seng321CoHobby/Co-Hobby/issues'

interface Props {
  /** The screen's main heading, taken from the prototype. */
  title: string
  lead: ReactNode
  /** User story and use case, as in docs/09-ui-ux.md. */
  story: string
  /** Issues that build the screen. */
  issues: number[]
  operations: string[]
  /** PNG in docs/figma/ that the screen follows. */
  prototype: string
}

function joinWithCommas(items: ReactNode[]): ReactNode[] {
  return items.map((item, i) => (
    <Fragment key={i}>
      {i > 0 && ', '}
      {item}
    </Fragment>
  ))
}

/** Empty page used until the story that owns the screen builds it. */
export default function ScreenPlaceholder({ title, lead, story, issues, operations, prototype }: Props) {
  return (
    <main className="page">
      <div className="head">
        <div>
          <h1>{title}</h1>
          <p className="lead">{lead}</p>
        </div>
      </div>
      <section className="empty" aria-label="Screen status">
        <h3>Not built yet</h3>
        <p className="small">
          Built in {story} ({joinWithCommas(issues.map((n) => <a href={`${ISSUES_URL}/${n}`}>#{n}</a>))})
          {' '}from the prototype <code>docs/figma/{prototype}</code>.
        </p>
        <p className="small">API: {joinWithCommas(operations.map((op) => <code>{op}</code>))}</p>
      </section>
    </main>
  )
}

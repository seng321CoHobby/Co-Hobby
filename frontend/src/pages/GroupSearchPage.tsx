import { useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import {
  groupSearchQuery,
  type GroupDetailState,
  type GroupListingResponse,
  type GroupSearch,
} from '../api/groups.ts'
import { useTags } from '../api/tags.ts'
import { useApi } from '../api/useApi.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import './GroupSearchPage.css'

function plural(count: number, word: string) {
  return `${count} ${word}${count === 1 ? '' : 's'}`
}

/** "a Drummer", "an Actor". */
function withArticle(role: string) {
  return `${/^[aeiou]/i.test(role) ? 'an' : 'a'} ${role}`
}

/**
 * Screen 03 (docs/figma/03-group-search.png), US-03 / UC-03. Public. The search lives in the URL
 * (`/groups?category=Music&seekingRole=Drummer`), so Back and the detail breadcrumb return to it.
 */
export default function GroupSearchPage() {
  const [params, setParams] = useSearchParams()
  const { key: visit } = useLocation()
  const search: GroupSearch = {
    category: params.get('category') ?? '',
    seekingRole: params.get('seekingRole') || undefined,
  }

  function runSearch(next: GroupSearch) {
    setParams(groupSearchQuery(next))
  }

  return (
    <main className="page group-search-page">
      <div className="head">
        <div>
          <h1>Find a group</h1>
          <p className="lead">Pick a hobby category, then narrow it down to the role you play. No sign-in needed.</p>
        </div>
      </div>
      {/* The key resets the form when the URL changes, e.g. with the Back button. */}
      <SearchForm key={params.toString()} initial={search} onSearch={runSearch} />
      {/* The key changes with every search, so repeating the same one asks the server again. */}
      {search.category && (
        <SearchResults key={visit} search={search} onClearRole={() => runSearch({ category: search.category })} />
      )}
    </main>
  )
}

function SearchForm({ initial, onSearch }: { initial: GroupSearch; onSearch: (search: GroupSearch) => void }) {
  const { tags, error: tagsError, retry: retryTags } = useTags()
  const [category, setCategory] = useState(initial.category)
  const [seekingRole, setSeekingRole] = useState(initial.seekingRole ?? '')
  const [categoryError, setCategoryError] = useState('')

  const roles = tags?.find((tag) => tag.category === category)?.roles ?? []

  function handleSubmit(event: FormEvent) {
    event.preventDefault()
    if (!category) {
      setCategoryError('Choose a category to search.')
      focusFirstError({ category: 'Choose a category to search.' })
      return
    }
    setCategoryError('')
    onSearch({ category, seekingRole: seekingRole || undefined })
  }

  return (
    <form className="panel search-form" onSubmit={handleSubmit} noValidate role="search" aria-label="Group search">
      {tagsError && (
        <div className="form-alert">
          <ProblemAlert error={tagsError} />
          <button type="button" className="btn link retry" onClick={retryTags}>Try again</button>
        </div>
      )}
      <div className="search-row">
        <div>
          <label className="lbl" htmlFor="category">Category <span className="req" aria-hidden="true">*</span></label>
          <select id="category" className={categoryError ? 'select error' : 'select'} value={category}
            required disabled={!tags}
            aria-invalid={categoryError ? true : undefined}
            aria-describedby={categoryError ? 'category-error' : undefined}
            onChange={(e) => { setCategory(e.target.value); setSeekingRole('') }}>
            <option value="">{tags || tagsError ? 'Select a category' : 'Loading…'}</option>
            {tags?.map((tag) => <option key={tag.category}>{tag.category}</option>)}
          </select>
          {categoryError && <div className="field-error" id="category-error">{categoryError}</div>}
        </div>
        <div>
          <label className="lbl" htmlFor="seekingRole">Role you play <span className="opt">optional</span></label>
          <select id="seekingRole" className="select" value={seekingRole} disabled={!category}
            onChange={(e) => setSeekingRole(e.target.value)}>
            <option value="">Any open role</option>
            {roles.map((role) => <option key={role}>{role}</option>)}
          </select>
        </div>
        <button type="submit" className="btn primary">Search groups</button>
      </div>
    </form>
  )
}

interface Results {
  query: string
  groups?: GroupListingResponse[]
  error?: ApiError
}

function SearchResults({ search, onClearRole }: { search: GroupSearch; onClearRole: () => void }) {
  const api = useApi()
  const query = groupSearchQuery(search)
  const [results, setResults] = useState<Results | null>(null)
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    api.get<GroupListingResponse[]>(`/groups?${query}`, controller.signal)
      .then((groups) => setResults({ query, groups }))
      .catch((caught: unknown) => {
        if (!controller.signal.aborted) setResults({ query, error: toApiError(caught) })
      })
    return () => controller.abort()
  }, [api, query, attempt])

  function retry() {
    setResults(null)
    setAttempt((n) => n + 1)
  }

  // Results of an earlier search are not shown while the new one loads.
  if (!results || results.query !== query) {
    return <p className="loading results-status" role="status">Searching…</p>
  }
  if (results.error) {
    return (
      <div className="results">
        <ProblemAlert error={results.error} />
        <button type="button" className="btn link retry" onClick={retry}>Try again</button>
      </div>
    )
  }

  const groups = results.groups ?? []
  const { category, seekingRole } = search
  if (groups.length === 0) {
    return (
      <div className="results empty">
        <b>No open groups match</b>
        <p className="small">
          {seekingRole
            ? `No ${category} group is looking for ${withArticle(seekingRole)} right now. Try another role, or create your own group.`
            : `No ${category} group has an open role right now. Create your own group.`}
        </p>
        <div className="row empty-actions">
          {seekingRole && <button type="button" className="btn" onClick={onClearRole}>Clear role filter</button>}
          <Link className="btn primary" to="/groups/new">Create a group</Link>
        </div>
      </div>
    )
  }

  return (
    <section className="results" aria-labelledby="results-heading">
      <div className="spread results-head">
        <h2 id="results-heading">
          {seekingRole
            ? `${plural(groups.length, 'open group')} ${groups.length === 1 ? 'needs' : 'need'} ${withArticle(seekingRole)}`
            : `${plural(groups.length, 'open group')} in ${category}`}
        </h2>
        <span className="small">Category: {category}</span>
      </div>
      <div className="list">
        {groups.map((group) => <GroupItem key={group.id} group={group} search={search} />)}
      </div>
    </section>
  )
}

function GroupItem({ group, search }: { group: GroupListingResponse; search: GroupSearch }) {
  const state: GroupDetailState = { group, search }
  return (
    <article className="li" aria-labelledby={`group-${group.id}`}>
      <div>
        <div className="row">
          <h3 id={`group-${group.id}`}>{group.groupName}</h3>
          <span className="tag">{group.category}</span>
        </div>
        {group.description && <p>{group.description}</p>}
        <div className="cast" aria-label="Roles">
          {group.neededRoles.map((role) => <span key={`open-${role}`} className="status open">{role}</span>)}
          {group.members.map((member) => (
            <span key={member.userId} className="status filled">
              {member.skillRole}{member.memberRole === 'OWNER' ? ' (owner)' : ''}
            </span>
          ))}
        </div>
      </div>
      <div className="item-side">
        <Link className="btn sm" to={`/groups/${group.id}`} state={state}
          aria-label={`View group ${group.groupName}`}>View group</Link>
        <div className="small">
          {plural(group.members.length, 'member')} · {plural(group.neededRoles.length, 'open role')}
        </div>
      </div>
    </article>
  )
}

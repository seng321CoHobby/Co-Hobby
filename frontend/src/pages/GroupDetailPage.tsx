import { useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { groupSearchQuery, type GroupDetailState, type GroupListingResponse, type GroupSearch } from '../api/groups.ts'
import { useAuth } from '../auth/useAuth.ts'
import './GroupDetailPage.css'

/**
 * Screen 04 (docs/figma/04-group-detail.png), US-03 / UC-03. The API has no single-group
 * endpoint, so the screen shows the listing item picked on Screen 03 (router state). Opened
 * directly, it sends the user to the search.
 */
export default function GroupDetailPage() {
  const { groupId } = useParams()
  const state = useLocation().state as GroupDetailState | null
  const group = state && state.group.id === groupId ? state.group : null

  if (!state || !group) {
    return (
      <main className="page group-detail-page">
        <div className="head">
          <div>
            <h1>Group detail</h1>
            <p className="lead">Group <span className="mono">{groupId}</span></p>
          </div>
        </div>
        <div className="alert info">
          <b>Open this group from the search</b>
          Group details come from the search results. <Link to="/groups">Find groups</Link> and choose
          {' '}<i>View group</i>.
        </div>
      </main>
    )
  }

  const { search } = state
  const searchLabel = [search.category, search.seekingRole].filter(Boolean).join(', ')
  return (
    <main className="page group-detail-page">
      <nav className="crumb" aria-label="Breadcrumb">
        <Link to="/groups">Find groups</Link> / <Link to={`/groups?${groupSearchQuery(search)}`}>{searchLabel}</Link>
        {' '}/ {group.groupName}
      </nav>
      <div className="head">
        <div>
          <div className="row">
            <h1>{group.groupName}</h1>
            <span className="tag">{group.category}</span>
          </div>
          {group.description && <p className="lead">{group.description}</p>}
        </div>
      </div>
      <div className="two">
        <RolesTable group={group} />
        <aside>
          <SideActions group={group} search={search} />
        </aside>
      </div>
    </main>
  )
}

function shortId(userId: string) {
  return `user ${userId.slice(0, 8)}…`
}

function RolesTable({ group }: { group: GroupListingResponse }) {
  const total = group.members.length + group.neededRoles.length
  return (
    <section aria-labelledby="roles-heading">
      <div className="spread roles-head">
        <h2 id="roles-heading">Roles</h2>
        <span className="small">{group.neededRoles.length} of {total} roles open</span>
      </div>
      <table className="tbl">
        <thead>
          <tr><th scope="col">Role</th><th scope="col">Status</th><th scope="col">Member</th></tr>
        </thead>
        <tbody>
          {group.members.map((member) => (
            <tr key={member.userId}>
              <td><b>{member.skillRole}</b><div className="small">{member.memberRole === 'OWNER' ? "Creator's role" : 'Needed role'}</div></td>
              <td><span className="status filled">Filled</span></td>
              <td>
                <span className="role-badge">{member.memberRole}</span>
                <div className="mono" title={member.userId}>{shortId(member.userId)}</div>
              </td>
            </tr>
          ))}
          {group.neededRoles.map((role) => (
            <tr key={`open-${role}`}>
              <td><b>{role}</b><div className="small">Needed role</div></td>
              <td><span className="status open">Open</span></td>
              <td className="small">No member yet</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}

function joinOr(items: string[]) {
  return items.length <= 1 ? items.join('') : `${items.slice(0, -1).join(', ')} or ${items[items.length - 1]}`
}

/** The owner sees the owner actions; anyone else sees how to get into an open role. */
function SideActions({ group, search }: { group: GroupListingResponse; search: GroupSearch }) {
  const { userId } = useAuth()
  const location = useLocation()
  const isOwner = group.members.some((member) => member.memberRole === 'OWNER' && member.userId === userId)

  if (isOwner) {
    return (
      <div className="panel">
        <h3>Manage this group</h3>
        <div className="stack owner-actions">
          <Link className="btn primary block" to={`/groups/${group.id}/members/new`} state={{ group, search }}>Assign a member to an open role</Link>
          <Link className="btn block" to={`/groups/${group.id}/project`} state={{ group, search }}>Start the group project</Link>
        </div>
      </div>
    )
  }

  return (
    <div className="panel">
      <h3>{group.neededRoles.length > 0 ? `Want the ${joinOr(group.neededRoles)} role?` : 'All roles are filled'}</h3>
      <p className="small">
        The group owner adds members to open roles. Send the owner your Collabio user ID so they can add you.
      </p>
      {userId ? <UserIdBox userId={userId} /> : (
        <p className="small"><Link to="/login" state={{ from: location }}>Log in</Link> to see your user ID.</p>
      )}
      <p className="small">No profile yet? <Link to="/profile/new">Create one first</Link>. Owners check your skill role.</p>
    </div>
  )
}

function UserIdBox({ userId }: { userId: string }) {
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

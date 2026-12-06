import { useParams } from 'react-router'
import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function MemberAssignmentPage() {
  const { groupId } = useParams()
  return (
    <ScreenPlaceholder
      title="Assign a member to an open role"
      lead={<>The owner of group <span className="mono">{groupId}</span> enters a hobbyist's user ID and picks the role they fill.</>}
      story="US-04 / UC-04"
      issues={[67]}
      operations={['addGroupMember']}
      prototype="05-member-assignment.png"
    />
  )
}

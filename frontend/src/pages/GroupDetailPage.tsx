import { useParams } from 'react-router'
import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function GroupDetailPage() {
  const { groupId } = useParams()
  return (
    <ScreenPlaceholder
      title="Group detail"
      lead={<>Group <span className="mono">{groupId}</span>: its roles, which are open, and the owner actions.</>}
      story="US-03 / UC-03"
      issues={[66]}
      operations={['listAvailableGroups (selected item)']}
      prototype="04-group-detail.png"
    />
  )
}

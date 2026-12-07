import { useParams } from 'react-router'
import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function MilestonesPage() {
  const { groupId } = useParams()
  return (
    <ScreenPlaceholder
      title="Project milestones"
      lead={<>Project of group <span className="mono">{groupId}</span>: start it in PLANNING, then advance one stage at a time to COMPLETED.</>}
      story="US-05, US-06 / UC-05"
      issues={[68, 69]}
      operations={['createProject', 'updateProjectProgress']}
      prototype="06-milestones.png"
    />
  )
}

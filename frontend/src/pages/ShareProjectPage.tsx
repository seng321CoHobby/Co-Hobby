import { useParams } from 'react-router'
import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function ShareProjectPage() {
  const { projectId } = useParams()
  return (
    <ScreenPlaceholder
      title="Share project"
      lead={<>Share completed project <span className="mono">{projectId}</span> to the public feed. Only COMPLETED projects can be shared.</>}
      story="US-07 / UC-05"
      issues={[70]}
      operations={['shareProject']}
      prototype="07-share-project.png"
    />
  )
}

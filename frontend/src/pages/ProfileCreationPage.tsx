import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function ProfileCreationPage() {
  return (
    <ScreenPlaceholder
      title="Create your hobbyist profile"
      lead="Pick a hobby category and skill role, add a short bio and links to your work on external sites."
      story="US-01 / UC-01"
      issues={[64]}
      operations={['getTags', 'createProfile']}
      prototype="02-profile-creation.png"
    />
  )
}

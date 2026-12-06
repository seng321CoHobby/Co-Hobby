import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function CreateGroupPage() {
  return (
    <ScreenPlaceholder
      title="Create a group"
      lead="You become the group's owner. List the roles you still need so hobbyists can find you."
      story="US-02 / UC-02"
      issues={[65]}
      operations={['getTags', 'createGroup']}
      prototype="08-create-group.png"
    />
  )
}

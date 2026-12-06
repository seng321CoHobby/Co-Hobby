import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function GroupSearchPage() {
  return (
    <ScreenPlaceholder
      title="Find a group"
      lead="Search open groups by hobby category and, optionally, the skill role you play. No sign-in needed."
      story="US-03 / UC-03"
      issues={[66]}
      operations={['getTags', 'listAvailableGroups']}
      prototype="03-group-search.png"
    />
  )
}

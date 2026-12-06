import ScreenPlaceholder from '../components/ScreenPlaceholder.tsx'

export default function FeedPage() {
  return (
    <ScreenPlaceholder
      title="Find a group for your hobby"
      lead="Landing page and public feed of completed projects that groups chose to share. No sign-in needed."
      story="US-07 / UC-05"
      issues={[70]}
      operations={['getSharedProjectsFeed']}
      prototype="01-feed.png"
    />
  )
}

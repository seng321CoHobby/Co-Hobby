import { Link } from 'react-router'

export default function NotFoundPage() {
  return (
    <main className="page">
      <h1>Page not found</h1>
      <p className="lead">
        This address does not match any screen. <Link to="/">Go to the feed</Link>.
      </p>
    </main>
  )
}

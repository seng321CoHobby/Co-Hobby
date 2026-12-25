import { Route, Routes } from 'react-router'
import RequireAuth from './auth/RequireAuth.tsx'
import AppShell from './layout/AppShell.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'
import { pageRoutes } from './screens.ts'

export default function App() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        {pageRoutes.map(({ path, Page, requiresAuth }) => (
          <Route
            key={path}
            path={path}
            element={requiresAuth ? <RequireAuth><Page /></RequireAuth> : <Page />}
          />
        ))}
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

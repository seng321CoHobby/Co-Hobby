import { Route, Routes } from 'react-router'
import AppShell from './layout/AppShell.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'
import { screens } from './screens.ts'

export default function App() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        {screens.map(({ path, Page }) => (
          <Route key={path} path={path} element={<Page />} />
        ))}
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

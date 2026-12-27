import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import '@fontsource-variable/figtree'
import '@fontsource-variable/outfit'
import App from './App.tsx'
import { AuthProvider } from './auth/AuthProvider.tsx'
import NewRequestsProvider from './joinRequests/NewRequestsProvider.tsx'
import './styles/app.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <NewRequestsProvider>
          <App />
        </NewRequestsProvider>
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,
)

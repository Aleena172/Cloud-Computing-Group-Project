
import { useState } from 'react'
import './App.css'

function App() {
  const [message, setMessage] = useState('')

  async function checkBackend() {
    try {
      const response = await fetch('/api/health')

      if (!response.ok) {
        throw new Error('Backend request failed')
      }

      const result = await response.text()
      setMessage(result)
    } catch (error) {
      setMessage('Could not connect to backend')
    }
  }
  return (
      <main>
        <h1>Serverless Workflow Optimiser</h1>

        <p>IN3046 Cloud Computing Group Project</p>

        <button onClick={checkBackend}>
          Check Backend Connection
        </button>

        <p>{message}</p>
      </main>
  )
}

export default App

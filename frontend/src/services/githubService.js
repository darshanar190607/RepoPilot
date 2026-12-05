import api from './api'

export const ingestRepository = async (repoUrl, branch) => {
  const payload = branch ? { repoUrl, branch } : { repoUrl }
  const response = await api.post('/repository/ingest', payload)
  return response.data
}


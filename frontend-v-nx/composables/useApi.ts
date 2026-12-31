import { useRuntimeConfig } from '#app'
import { getCsrfTokenCookie, setCsrfTokenStorage, redirectToLogin, refreshSession } from '../components/BaseHelper'
import { canRefreshSession } from '../utils/authSession'

export const useApi = async (url: string, opts: any = {}) => {
  const config = useRuntimeConfig()

  const apiUrl = config.public.apiUrl

  const defaultOpts = {
    baseURL: apiUrl,
    headers: {
      'Content-Type': 'application/json',
      'X-XSRF-TOKEN': getCsrfTokenCookie()
    },
    credentials: 'include',
    onRequest({ options }: any) {
      const token = getCsrfTokenCookie()
      if (token) {
        options.headers['X-XSRF-TOKEN'] = token
      }
    },
    onResponse({ response }: any) {
      const token = response.headers.get('X-CSRF-TOKEN')
      if (token) {
        setCsrfTokenStorage(token)
      }
    }
  }

  const mergedOpts = { ...defaultOpts, ...opts }

  try {
    return await $fetch(url, mergedOpts)
  } catch (error: any) {
    const status = error.response?.status
    const data = error.response?._data
    
    if (status === 401 && canRefreshSession(url)
        && !(typeof window !== 'undefined' && window.location.pathname === '/login')) {
      await refreshSession(apiUrl)
      return $fetch(url, mergedOpts)
    }
    // Handle other errors (Client-side only)
    if (status && typeof window !== 'undefined') {
      switch (status) {
        case 400:
          alert(`Error 400: ${data?.message || 'Invalid Request'}`)
          break
        case 401:
          if (url.includes('/auth/refreshNewToken')) redirectToLogin()
          break
        case 404:
          alert('Error 404: Resource not found')
          break
        case 500:
          alert('Error 500: Internal Server Error')
          break
        default:
          alert(`Error ${status}: ${data?.message || 'Unexpected error'}`)
      }
    }
    throw error
  }
}

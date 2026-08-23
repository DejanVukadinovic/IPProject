// Leave VITE_API_URL unset during local development: Vite proxies /api to the backend.
// Set it only when the deployed frontend and API are served from different origins with CORS enabled.
const API_URL = import.meta.env.VITE_API_URL || '';

export async function api(path, { token, body, headers, ...options } = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: { ...(body && !(body instanceof FormData) ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: `Bearer ${token}` } : {}), ...headers },
    body: body instanceof FormData ? body : body ? JSON.stringify(body) : undefined
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new Error(data?.message || data?.error || 'Something went wrong. Please try again.');
  return data;
}

export { API_URL };

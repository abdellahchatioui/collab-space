const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

export class ApiError extends Error {
  constructor(message, status, body = null) {
    super(message);

    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

function resolveApiUrl(path) {
  if (!API_BASE_URL) {
    throw new Error('VITE_API_BASE_URL is not configured.');
  }

  const baseUrl = API_BASE_URL.endsWith('/')
    ? API_BASE_URL
    : `${API_BASE_URL}/`;

  const normalizedPath = path.replace(/^\/+/, '');

  return new URL(normalizedPath, baseUrl);
}

async function readResponseBody(response) {
  if (response.status === 204) {
    return null;
  }

  const responseText = await response.text();

  if (!responseText) {
    return null;
  }

  const contentType = response.headers.get('content-type') ?? '';

  if (contentType.includes('application/json')) {
    try {
      return JSON.parse(responseText);
    } catch {
      return responseText;
    }
  }

  return responseText;
}

export async function apiRequest(
  path,
  { getToken, headers: customHeaders, ...options } = {}
) {
  if (typeof getToken !== 'function') {
    throw new TypeError('A getToken function is required.');
  }

  // Ask the authentication layer for a valid access token.
  const token = await getToken();

  if (!token) {
    throw new Error('No access token is available.');
  }

  // Construct request headers.
  const headers = new Headers(customHeaders);

  headers.set('Accept', 'application/json');
  headers.set('Authorization', `Bearer ${token}`);

  // Send the authenticated HTTP request.
  const response = await fetch(resolveApiUrl(path), {
    ...options,
    headers,
  });

  const responseBody = await readResponseBody(response);

  if (!response.ok) {
    const message =
      typeof responseBody === 'string'
        ? responseBody
        : responseBody?.message ??
          responseBody?.error ??
          `API request failed with status ${response.status}.`;

    throw new ApiError(
      message,
      response.status,
      responseBody
    );
  }

  return responseBody;
}
// 1. Use a Generic <T> to allow the caller to define the expected response type.
// 2. Use 'unknown' instead of 'any' for errors to enforce safer error handling.
type Callback<T = unknown> = (
  data: T | null,
  status: number,
  error: unknown | null,
) => void;

function performRequest<T = unknown>(
  request: RequestInfo,
  callback: Callback<T>,
  token?: string,
): void {
  const headers = new Headers();

  if (request instanceof Request) {
    request.headers.forEach((value, key) => {
      headers.append(key, value);
    });
  }

  if (token) {
    headers.append("Authorization", `Bearer ${token}`);
  }

  fetch(request, { headers })
    .then(async (response) => {
      // Handle non-2xx responses immediately
      if (!response.ok) {
        return callback(null, response.status, null);
      }

      const contentType = response.headers.get("Content-Type");

      if (contentType && contentType.includes("json")) {
        try {
          // Using await here flattens the promise chain and makes it easier to catch parsing errors
          const json = (await response.json()) as T;
          return callback(json, response.status, null);
        } catch (parseError) {
          // Handle cases where the server sends invalid JSON
          return callback(null, response.status, parseError);
        }
      }

      // Fallback for non-JSON successful responses
      return callback(null, response.status, null);
    })
    .catch((err) => {
      // Catch network-level errors or CORS failures
      callback(null, 1, err);
    });
}

export { performRequest };
export type { Callback };

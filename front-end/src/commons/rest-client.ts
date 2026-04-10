type Callback<T = unknown, E = unknown> = (
    data: T | null,
    status: number,
    error: E | null
) => void;

async function performRequest<T = unknown, E = unknown>(
    request: RequestInfo,
    callback: Callback<T, E>,
    token?: string
): Promise<void> {
    const headers: HeadersInit = new Headers();

    if (request instanceof Request) {
        request.headers.forEach((value, key) => {
            headers.append(key, value);
        });
    }

    if (token) {
        headers.append("Authorization", `Bearer ${token}`);
    }

    try {
        const response = await fetch(request, { headers });

        if (!response.ok) {
            callback(null, response.status, null);
            return;
        }

        const contentType = response.headers.get("Content-Type");

        if (contentType?.includes("json")) {
            const json = (await response.json()) as T;
            callback(json, response.status, null);
        } else {
            callback(null, response.status, null);
        }
    } catch (err) {
        callback(null, 1, err as E);
    }
}

export { performRequest };
export type { Callback };
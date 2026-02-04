type Callback = (data: any | null, status: number, error: any | null) => void;

function performRequest(
    request: RequestInfo,
    callback: Callback,
    token?: string
): void {
    const headers: HeadersInit = new Headers();
    if (request instanceof Request) {
        const existingHeaders = request.headers;
        existingHeaders.forEach((value, key) => {
            headers.append(key, value);
        });
    }

    if (token) headers.append("Authorization", `Bearer ${token}`);

    fetch(request, { headers })
        .then((response) => {
            if (response.ok) {
                const contentType = response.headers.get("Content-Type");

                if (contentType && contentType.includes("json"))
                    response
                        .json()
                        .then((json) => callback(json, response.status, null));
                else callback(null, response.status, null);
            } else {
                callback(null, response.status, null);
            }
        })
        .catch((err) => {
            // Catch any other unexpected error, and set custom code for error = 1
            callback(null, 1, err);
        });
}

export { performRequest };
export type { Callback };

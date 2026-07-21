export type Endpoint<TResponse, TParams = void> = {
	method: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
	url: (params: TParams) => string;
};

export type ApiError = {
	status: number; // 0 = no HTTP response (network failure, abort, bad JSON)
	message: string;
	cause?: unknown;
};

export type ApiResult<T> = { ok: true; data: T } | { ok: false; error: ApiError };

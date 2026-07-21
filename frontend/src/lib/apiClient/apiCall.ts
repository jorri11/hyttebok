import type { ApiResult, Endpoint } from './types';

// async function callApi<T, P = void>(
// 	endpoint: Endpoint<T, P>,
// 	params: P,
// 	fetchFn: typeof fetch = fetch
// ): Promise<ApiResult<T>> {
// 	let res: Response;
// 	try {
// 		fetchFn(endpoint.url());
// 	} catch (error) {}
// }

// fetch("http://localhost", {
// 	method: "POST",
// 	headers: {
// 		""
// 	}
// })

// async function callApi<ReturnType = void>(endpoint: Endpoint<ReturnType>, params?: RequestInit, fetchFn: typeof fetch = fetch): Promise<ReturnType> {
// 	let res: Response;

// 	try {
// 		fetchFn(endpoint.url(),)
// 	} catch (error) {

// 	}

// }

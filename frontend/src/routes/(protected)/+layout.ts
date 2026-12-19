import { goto } from '$app/navigation';
import type { Site } from '$lib/types/sites.js';

export const load = async ({ fetch }) => {
	fetch('/app/is-logged-in', {
		method: 'GET',
		credentials: 'include'
	}).then((response) => {
		if (!response.ok) {
			goto('/login');
		}
		return;
	});
	try {
		const res = await fetch('/app/site', {
			method: 'GET',
			credentials: 'include'
		});
		const json = await res.json();
		return { sites: json as Site[] };
	} catch (error) {}

	return {};
};

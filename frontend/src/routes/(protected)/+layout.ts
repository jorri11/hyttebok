import { goto } from '$app/navigation';
import type { Site } from '$lib/types/sites.js';

export const load = async ({ fetch }) => {
	fetch('http://localhost:8080/app/is-logged-in', {
		method: 'GET',
		credentials: 'include'
	}).then((response) => {
		if (!response.ok) {
			goto('/login');
		}
		return;
	});
	try {
		let res = await fetch('http://localhost:8080/app/site', {
			method: 'GET',
			credentials: 'include'
		});
		let json = await res.json();
		return { sites: json as Site[] };
	} catch (error) {}

	return {};
};

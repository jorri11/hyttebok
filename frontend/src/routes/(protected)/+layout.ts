import { goto } from '$app/navigation';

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
	return {};
};

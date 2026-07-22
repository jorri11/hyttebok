import type { Site } from '$lib/types/sites';
import { error } from '@sveltejs/kit';

export const load = async ({ params, fetch }) => {
	async function getSite(id: String): Promise<Site> {
		try {
			let res = await fetch(`http://localhost:8080/app/site/${id}`, {
				credentials: 'include'
			});
			if (!res.ok) {
				throw new Error(res.statusText);
			}
			return res.json() as Promise<Site>;
		} catch (err) {
			console.error(err);
		}
		error(404, 'Cant find site');
	}

	return {
		site: getSite(params.siteId)
	};
};

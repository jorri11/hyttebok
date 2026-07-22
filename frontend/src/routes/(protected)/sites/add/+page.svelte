<script lang="ts">
	import { goto } from '$app/navigation';

	let displayName = $state<string>('');
	let domain = $state<string>('');
	async function onSubmit(e: Event) {
		e.preventDefault();
		try {
			let res = await fetch('http://localhost:8080/app/site', {
				method: 'POST',
				credentials: 'include',
				headers: {
					'Content-type': 'Application/json'
				},

				body: JSON.stringify({ domain, displayName })
			});
			if (!res.ok) {
				throw new Error(await res.text());
			}
			console.log('Success');
			goto('/');
		} catch (error) {
			console.error(error);
		}
	}
</script>

<section class="mt-9">
	<h2 class="text-2xl font-bold">Add a site</h2>
	<p class="text-sm text-text-secondary">
		Start collecting privacy-friendly analytics in under a minute.
	</p>
	<form
		onsubmit={onSubmit}
		class="bg-surface p-7 rounded-card border border-border mt-4 grid max-w-xl"
	>
		<label for="domain"> Domain </label>
		<input
			bind:value={domain}
			class="bg-bg border border-input-border rounded-control"
			type="text"
			name="domain"
			id="domain"
			required
			placeholder="example.com"
		/>
		<label for="name" class="mt-4"> Display name </label>
		<input
			bind:value={displayName}
			type="text"
			name="name"
			id="name"
			class="bg-bg border border-input-border rounded-control"
			required
			placeholder="My Website"
		/>
		<button type="submit" class="bg-brand mt-6 rounded-control py-3 px-4 hover:bg-brand-hover"
			>Create site</button
		>
	</form>
</section>

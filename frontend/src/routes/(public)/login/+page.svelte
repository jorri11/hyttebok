<script lang="ts">
	import { goto } from '$app/navigation';

	let password = $state('');
	function logIn(e: Event) {
		e.preventDefault();
		fetch('http://localhost:8080/app/login', {
			method: 'POST',
			body: JSON.stringify({
				password
			}),
			credentials: 'include',
			headers: {
				'Content-Type': 'application/json'
			}
		})
			.then((res) => {
				if (!res.ok) {
					//set some error state
					return;
				}
				goto('/');
			})
			.catch((error) => {
				console.error('Something went wrong', error);
			});
	}
</script>

<form class="bg-surface m-3 p-2 border-border border-2 rounded-card" onsubmit={logIn}>
	<h2 class="text-2xl font-bold">Log in</h2>
	<input
		bind:value={password}
		placeholder="Password"
		type="password"
		name="password"
		id="password"
		class="border-input-border bg-surface rounded-control"
	/>

	<button class="bg-brand hover:bg-brand-hover p-2.5 rounded-control" type="submit">Log in</button>
</form>

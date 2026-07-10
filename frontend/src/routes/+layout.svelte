<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';

	let { children } = $props();
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<script src="http://localhost:8080/js/script.js" data-site-id="tixAYsRx" defer></script>
</svelte:head>
{@render children()}

<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';

	let { children } = $props();
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<link rel="preconnect" href="https://fonts.googleapis.com" />
	<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin="" />
	<link
		href="https://fonts.googleapis.com/css2?family=Manrope:wght@200..800&display=swap"
		rel="stylesheet"
	/>
	<!-- <script src="http://localhost:8080/js/script.js" data-site-id="tixAYsRx" defer></script> -->
</svelte:head>
<div class="grid grid-rows-[auto_1fr]">
	<header class="sticky top-0 bg-bg px-6 py-3.5 border-b-2 border-b-border">
		<div class="flex gap-1.5">
			<svg
				data-dc-tpl="11"
				width="26"
				height="26"
				viewBox="0 0 24 24"
				fill="none"
				data-om-id="f2811a22:16"
			>
				<path
					data-dc-tpl="12"
					d="M3.4 10.6 L12 3.6 L20.6 10.6"
					stroke="#C9D6CF"
					stroke-width="1.8"
					stroke-linecap="round"
					stroke-linejoin="round"
					data-om-id="f2811a22:17"
				></path>
				<path
					data-dc-tpl="13"
					d="M5 10.2 V20.4 H19 V10.2"
					stroke="#C9D6CF"
					stroke-width="1.8"
					stroke-linecap="round"
					stroke-linejoin="round"
					data-om-id="f2811a22:18"
				></path>
				<rect
					data-dc-tpl="14"
					x="7.4"
					y="16.2"
					width="2"
					height="3"
					rx="1"
					fill="#7E938B"
					data-om-id="f2811a22:19"
				></rect>
				<rect
					data-dc-tpl="15"
					x="10.9"
					y="14.4"
					width="2"
					height="4.8"
					rx="1"
					fill="#7E938B"
					data-om-id="f2811a22:20"
				></rect>
				<rect
					data-dc-tpl="16"
					x="14.4"
					y="12.2"
					width="2"
					height="7"
					rx="1"
					fill="#F0B35A"
					data-om-id="f2811a22:21"
				></rect>
			</svg>
			<h1 class="font-display text-xl font-bold">hyttebok</h1>
		</div>
	</header>
	<main class="container mx-auto">
		{@render children()}
	</main>
</div>

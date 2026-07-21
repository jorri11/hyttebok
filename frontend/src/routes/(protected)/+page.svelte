<script lang="ts">
	let { data } = $props();
</script>

<section class="mt-9">
	<div class="grid grid-cols-[1fr_auto]">
		<h2 class="col-start-1 text-2xl">Your sites</h2>
		<a
			href="/add-site"
			class="row-start-1 row-span-2 self-center col-start-2 bg-brand py-2.5 px-4 rounded-control"
			>+ Add site</a
		>
		<p class="col-start-1 text-sm text-text-secondary mt-2">
			{data.sites?.length} sites currently tracking
		</p>
	</div>
	<div class="mt-6 grid gap-y-2 gridtemplate">
		{#each data.sites as site (site.id)}
			<article
				class="col-span-full grid grid-cols-subgrid bg-surface border-2 border-border rounded-card px-5 py-4 items-center"
			>
				<div
					class="bg-badge w-10 aspect-square rounded-card flex items-center justify-center shrink-0"
				>
					A
				</div>
				<div>
					<span class="text-sm font-semibold">{site.domain}</span>
					<h3 class="text-xs text-text-secondary">{site.displayName}</h3>
				</div>
				<svg
					class="justify-self-end"
					data-dc-tpl="37"
					width="132"
					height="38"
					viewBox="0 0 132 38"
					preserveAspectRatio="none"
					data-om-id="f2811a22:42"
					style="flex-shrink: 0; overflow: visible;"
				>
					<path
						data-dc-tpl="38"
						d="M0.0 27.3 L22.0 9.0 L44.0 7.0 L66.0 10.7 L88.0 5.0 L110.0 24.6 L132.0 33.0 L 132 38 L 0 38 Z"
						fill="#6E9184"
						opacity="0.16"
						data-om-id="f2811a22:43"
					></path>
					<path
						data-dc-tpl="39"
						d="M0.0 27.3 L22.0 9.0 L44.0 7.0 L66.0 10.7 L88.0 5.0 L110.0 24.6 L132.0 33.0"
						fill="none"
						stroke="#7CA294"
						stroke-width="1.6"
						stroke-linecap="round"
						stroke-linejoin="round"
						vector-effect="non-scaling-stroke"
						data-om-id="f2811a22:44"
					></path>
				</svg>
				<div class="flex flex-col items-center">
					<span class="text-lg font-semibold font-display tabular-nums">32</span>
					<span class="text-xs text-text-secondary">today</span>
				</div>
				<div class="flex flex-col items-center">
					<span class="text-lg font-semibold font-display tabular-nums">280</span>
					<span class="text-xs text-text-secondary">this week</span>
				</div>
				<a class="justify-self-end" href="sites/{site.id}">></a>
			</article>
		{/each}
	</div>
</section>

<style>
	.gridtemplate {
		grid-template-columns: repeat(6, auto);
	}
</style>

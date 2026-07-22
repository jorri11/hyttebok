<script lang="ts">
	import Badge from '$lib/Badge.svelte';
	import TrendChart from '$lib/TrendChart.svelte';

	let { data } = $props();
</script>

{#await data.site}
	<h2>Loading site...</h2>
{:then site}
	{@const totalVisits =
		site.siteVisits?.reduce((accumulator, currentValue) => accumulator + currentValue, 0) ?? 0}
	<section class="grid grid-cols-6 gap-x-3.5 gap-y-4">
		<div class="col-span-full grid grid-cols-[auto_1fr_1fr] gap-x-2 mt-3.5 mb-6">
			<div class="row-span-2">
				<Badge letter={site.displayName.charAt(0)} size={46} />
			</div>
			<h2 class="text-text-secondary text-xs col-start-2 row-start-2">{site.displayName}</h2>
			<p class="text-2xl font-bold col-start-2 row-start-1">{site.domain}</p>
		</div>
		{@render metricCard('Visits today', site.siteVisits?.at(-1) ?? 0)}
		{@render metricCard('Visits last week', totalVisits)}
		{@render metricCard('Avg. per day', Math.round(totalVisits / 7))}
		<div class="bg-surface px-4 py-5 rounded-card border border-border col-span-full">
			<TrendChart data={site.siteVisits}></TrendChart>
		</div>
		<div class="col-span-full bg-surface px-4 py-5 rounded-card border border-border">
			<p class="text-sm font-semibold font-display">Integration</p>
			<hr class="border-border mb-3" />
			<code>
				<span>
					&lt;script defer data-site={site.id}
					src=&quot;https://hyttebok.sneisen.tech/js/script.js&quot; &gt;&lt;/script&gt;
				</span>
			</code>
		</div>
		<div class="col-span-3 bg-surface px-4 py-5 rounded-card border border-border">
			<p class="text-sm font-semibold font-display">Top pages</p>
			<hr class="border-border" />
			<div class="h-16 flex items-center justify-center text-text-muted">
				<p class="font-bold">Coming Soon</p>
			</div>
		</div>
		<div class="col-span-3 bg-surface px-4 py-5 rounded-card border border-border">
			<p class="text-sm font-semibold font-display">Top referrers</p>
			<hr class="border-border" />
			<div class="h-16 flex items-center justify-center text-text-muted">
				<p class="font-bold">Coming Soon</p>
			</div>
		</div>
	</section>
{/await}

{#snippet metricCard(title: string, metric: number)}
	<div class="col-span-2 bg-surface px-4 py-5 rounded-card border border-border">
		<p class="text-text-secondary text-xs">{title}</p>
		<p class="text-2xl">{metric}</p>
	</div>
{/snippet}

<script lang="ts">
	let { letter, size }: { letter: String; size: number } = $props();
</script>

<p class="badge" style:--badge-size="{size}px">
	{letter}
</p>

<style>
	.badge {
		background-color: var(--color-badge);
		border-radius: var(--radius-card);
		width: var(--badge-size);
		aspect-ratio: 1;
		display: flex;
		justify-content: center;
		align-items: center;
		flex-shrink: 0;
		text-transform: uppercase;
	}
</style>

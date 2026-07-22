<script>
	//Fully vibe coded since i did not want to start bothering with a dependency
	let {
		/** numbers, oldest first */
		data = [],
		/** x-axis labels, only drawn when variant is "full" */
		labels = [],
		variant = 'full', // 'full' | 'spark'
		height = variant === 'spark' ? 56 : 240,
		/** width used before measuring / during SSR */
		fallbackWidth = 640,
		/** clamp the y-scale; null means derive from data */
		min = null,
		max = null,
		/** breathing room above/below the data, as a fraction of its range */
		padTop = 0.15,
		padBottom = 0.55,
		gridLines = variant === 'full' ? 5 : 0,
		dot = variant === 'full',
		class: klass = ''
	} = $props();

	const uid = $props.id();

	let measured = $state(0);
	let w = $derived(measured || fallbackWidth);

	let inset = $derived(
		variant === 'full' ? { t: 10, r: 4, b: 30, l: 4 } : { t: 3, r: 3, b: 1, l: 1 }
	);
	let plotH = $derived(Math.max(height - inset.t - inset.b, 1));
	let plotW = $derived(Math.max(w - inset.l - inset.r, 1));
	let baseY = $derived(inset.t + plotH);

	let points = $derived.by(() => {
		const n = data.length;
		if (!n) return [];
		const lo = Math.min(...data);
		const hi = Math.max(...data);
		const range = hi - lo || Math.abs(hi) || 1;
		const bottom = min ?? lo - range * padBottom;
		const top = max ?? hi + range * padTop;
		const span = top - bottom || 1;

		return data.map((value, i) => ({
			value,
			x: inset.l + (n === 1 ? plotW / 2 : (i / (n - 1)) * plotW),
			y: inset.t + plotH - ((value - bottom) / span) * plotH
		}));
	});

	let line = $derived(points.map((p, i) => `${i ? 'L' : 'M'}${p.x} ${p.y}`).join(' '));
	let area = $derived(
		points.length
			? `${line} L${points[points.length - 1].x} ${baseY} L${points[0].x} ${baseY} Z`
			: ''
	);
	let last = $derived(points[points.length - 1]);
</script>

<div class="chart {klass}" bind:clientWidth={measured}>
	<svg width={w} {height} viewBox="0 0 {w} {height}" role="presentation">
		<defs>
			<linearGradient id="fill-{uid}" x1="0" y1="0" x2="0" y2="1">
				<stop offset="0%" class="fill-top" />
				<stop offset="100%" class="fill-bottom" />
			</linearGradient>
		</defs>

		{#each { length: gridLines }, i (i)}
			{@const y = inset.t + (i / (gridLines - 1 || 1)) * plotH}
			<line class="grid" x1={inset.l} x2={w - inset.r} y1={y} y2={y} />
		{/each}

		{#if points.length}
			<path class="area" d={area} fill="url(#fill-{uid})" />
			<path class="line" d={line} />
		{/if}

		{#if dot && last}
			<circle class="dot-glow" cx={last.x} cy={last.y} r="9" />
			<circle class="dot-ring" cx={last.x} cy={last.y} r="5" />
			<circle class="dot" cx={last.x} cy={last.y} r="3.5" />
		{/if}

		{#if variant === 'full'}
			{#each labels as label, i (i)}
				{#if points[i]}
					<text
						class="label"
						x={points[i].x}
						y={height - 8}
						text-anchor={i === 0 ? 'start' : i === labels.length - 1 ? 'end' : 'middle'}
					>
						{label}
					</text>
				{/if}
			{/each}
		{/if}
	</svg>
</div>

<style>
	.chart {
		display: block;
		width: 100%;
	}

	svg {
		display: block;
		overflow: visible;
	}

	.line {
		fill: none;
		stroke: var(--chart-line, #8fb3a2);
		stroke-width: var(--chart-line-width, 2);
		stroke-linejoin: round;
		stroke-linecap: round;
	}

	.fill-top {
		stop-color: var(--chart-fill, #8fb3a2);
		stop-opacity: var(--chart-fill-opacity, 0.16);
	}

	.fill-bottom {
		stop-color: var(--chart-fill, #8fb3a2);
		stop-opacity: 0;
	}

	.grid {
		stroke: var(--chart-grid, rgb(255 255 255 / 0.06));
		stroke-width: 1;
	}

	.dot {
		fill: var(--chart-dot, #f0c987);
	}

	.dot-ring {
		fill: var(--chart-dot-ring, #0f1a15);
	}

	.dot-glow {
		fill: var(--chart-dot, #f0c987);
		opacity: 0.22;
	}

	.label {
		fill: var(--chart-label, rgb(255 255 255 / 0.42));
		font-size: var(--chart-label-size, 0.85rem);
		font-family: inherit;
	}
</style>

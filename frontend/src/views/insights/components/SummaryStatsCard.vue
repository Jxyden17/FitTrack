<template>
  <article class="rounded-3xl border border-white/80 bg-white/85 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.36)] backdrop-blur">
    <div class="flex items-center justify-between gap-4">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('insights.summaryLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.summaryTitle') }}</h2>
      </div>
    </div>

    <div class="mt-5 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
      <div
        v-for="metric in metrics"
        :key="metric.label"
        class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
      >
        <p class="text-[0.68rem] font-semibold uppercase tracking-[0.22em] text-slate-500">{{ metric.label }}</p>
        <p class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ metric.value }}</p>
      </div>
    </div>
  </article>
</template>

<script setup>
defineProps({
  metrics: {
    type: Array,
    default: () => [],
  },
})
</script>

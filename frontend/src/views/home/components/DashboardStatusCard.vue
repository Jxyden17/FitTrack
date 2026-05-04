<template>
  <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_24px_70px_-46px_rgba(15,23,42,0.4)] backdrop-blur sm:p-6">
    <div class="flex flex-col gap-5 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('home.todayLabel') }}
        </p>
        <h2 class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ $t('home.todayTitle') }}</h2>
        <p class="mt-2 text-sm leading-6 text-slate-500">{{ latestStatusText }}</p>
      </div>
      <RouterLink
        class="inline-flex min-h-11 items-center justify-center rounded-full border border-slate-300 bg-white/80 px-5 py-2.5 text-sm font-semibold text-slate-700 shadow-[0_10px_30px_-26px_rgba(15,23,42,0.65)] transition hover:bg-white hover:text-slate-950"
        to="/insights"
      >
        {{ $t('home.viewInsights') }}
      </RouterLink>
    </div>

    <div class="mt-5 grid gap-2 sm:grid-cols-2 lg:grid-cols-4">
      <div
        v-for="metric in primaryMetrics"
        :key="metric.label"
        class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
      >
        <p class="text-[0.68rem] font-semibold uppercase tracking-[0.22em] text-slate-500">{{ metric.label }}</p>
        <p class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ metric.value }}</p>
        <p class="mt-1 text-sm text-slate-500">{{ metric.helper }}</p>
      </div>
    </div>
  </article>
</template>

<script setup>
import { RouterLink } from 'vue-router'

defineProps({
  latestStatusText: {
    type: String,
    required: true,
  },
  primaryMetrics: {
    type: Array,
    default: () => [],
  },
})
</script>

<template>
  <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.36)] backdrop-blur">
    <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('insights.measurementCheckLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.measurementCheckTitle') }}</h2>
      </div>
      <p class="w-fit rounded-full border px-3 py-1 text-sm font-semibold" :class="measurementCheck.badgeClass">
        {{ measurementCheck.status }}
      </p>
    </div>

    <p class="mt-4 text-sm leading-6 text-slate-600">
      {{ measurementCheck.body }}
    </p>

    <div class="mt-5 grid gap-2 sm:grid-cols-3">
      <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
        <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.measurementUsualTime') }}</p>
        <p class="mt-2 text-lg font-semibold tracking-tight text-slate-950">{{ measurementCheck.usualPeriod }}</p>
      </div>
      <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
        <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.measurementLatestTime') }}</p>
        <p class="mt-2 text-lg font-semibold tracking-tight text-slate-950">{{ measurementCheck.latestPeriod }}</p>
      </div>
      <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
        <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.measurementDataLabel') }}</p>
        <p class="mt-2 text-lg font-semibold tracking-tight text-slate-950">
          {{ $t('insights.measurementCount', { count: measurementCheck.count }) }}
        </p>
      </div>
    </div>
  </article>
</template>

<script setup>
defineProps({
  measurementCheck: {
    type: Object,
    required: true,
  },
})
</script>

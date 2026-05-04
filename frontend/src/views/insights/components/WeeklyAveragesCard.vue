<template>
  <article class="rounded-3xl border border-white/80 bg-white/85 p-6 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.4)] backdrop-blur">
    <div class="flex items-center justify-between gap-4">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('insights.weeklyLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.weeklyTitle') }}</h2>
      </div>
    </div>

    <div v-if="weeklyAverages.length" class="mt-5 space-y-3">
      <div
        v-for="week in weeklyAverages"
        :key="`${week.year}-${week.week}`"
        class="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-4 rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
      >
        <div class="min-w-0">
          <p class="font-semibold text-slate-950">{{ $t('insights.weekLabel', { week: week.week, year: week.year }) }}</p>
          <p class="text-sm text-slate-500">{{ $t('insights.entryCount', { count: week.entryCount }) }}</p>
        </div>
        <p class="text-lg font-semibold tracking-tight text-slate-950">{{ formatKg(week.averageWeightKg) }}</p>
      </div>
    </div>

    <div v-else class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
      {{ $t('insights.emptyWeekly') }}
    </div>
  </article>
</template>

<script setup>
defineProps({
  weeklyAverages: {
    type: Array,
    default: () => [],
  },
  formatKg: {
    type: Function,
    required: true,
  },
})
</script>

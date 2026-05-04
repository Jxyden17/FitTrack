<template>
  <article class="rounded-3xl border border-white/80 bg-white/85 p-6 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.42)] backdrop-blur">
    <div class="flex items-center justify-between gap-4">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('home.recentLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('home.recentTitle') }}</h2>
      </div>
      <RouterLink class="text-sm font-semibold text-emerald-700 hover:text-emerald-600" to="/weight">
        {{ $t('home.viewAll') }}
      </RouterLink>
    </div>

    <div v-if="recentEntries.length" class="mt-5 space-y-3">
      <div
        v-for="entry in recentEntries"
        :key="entry.id"
        class="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-4 rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
      >
        <div class="min-w-0">
          <p class="text-lg font-semibold tracking-tight text-slate-950">{{ formatKg(entry.weightKg) }}</p>
          <p class="text-sm text-slate-500">{{ formatDate(entry.measuredAt) }}</p>
          <p class="mt-1 truncate text-sm text-slate-500">{{ entry.note || $t('weight.noNote') }}</p>
        </div>
        <span class="h-2.5 w-2.5 rounded-full bg-emerald-500" aria-hidden="true" />
      </div>
    </div>

    <div v-else class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
      {{ $t('home.emptyRecent') }}
    </div>
  </article>
</template>

<script setup>
import { RouterLink } from 'vue-router'

defineProps({
  recentEntries: {
    type: Array,
    default: () => [],
  },
  formatKg: {
    type: Function,
    required: true,
  },
  formatDate: {
    type: Function,
    required: true,
  },
})
</script>

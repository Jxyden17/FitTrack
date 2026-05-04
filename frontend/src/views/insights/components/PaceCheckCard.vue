<template>
  <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.36)] backdrop-blur">
    <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('insights.paceLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.paceTitle') }}</h2>
      </div>
      <div class="grid grid-cols-2 gap-1 rounded-full border border-slate-200 bg-slate-50 p-1">
        <button
          v-for="mode in paceModes"
          :key="mode.key"
          type="button"
          class="min-h-10 rounded-full px-3 text-sm font-semibold transition"
          :class="paceMode === mode.key ? 'bg-slate-950 text-white shadow-sm' : 'text-slate-600'"
          @click="$emit('update:paceMode', mode.key)"
        >
          {{ mode.label }}
        </button>
      </div>
    </div>

    <div v-if="tempoCheck" class="mt-5 space-y-4">
      <div class="grid gap-2 sm:grid-cols-3">
        <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
          <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.pacePreviousLabel') }}</p>
          <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatKg(tempoCheck.previousWeight) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
          <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.paceCurrentLabel') }}</p>
          <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatKg(tempoCheck.currentWeight) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
          <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.paceChangeLabel') }}</p>
          <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatSignedPercent(tempoCheck.changePercent) }}</p>
        </div>
      </div>

      <div class="rounded-2xl border px-4 py-3" :class="paceStatus.toneClass">
        <p class="text-sm font-semibold">{{ paceStatus.label }}</p>
        <p class="mt-2 text-sm leading-6">{{ paceComparisonText }}</p>
        <p class="mt-2 text-sm leading-6">{{ paceStatus.body }}</p>
      </div>
    </div>

    <div v-else class="mt-5 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
      {{ $t('insights.paceEmpty') }}
    </div>
  </article>
</template>

<script setup>
defineProps({
  paceModes: {
    type: Array,
    default: () => [],
  },
  paceMode: {
    type: String,
    required: true,
  },
  tempoCheck: {
    type: Object,
    default: null,
  },
  paceStatus: {
    type: Object,
    required: true,
  },
  paceComparisonText: {
    type: String,
    default: '',
  },
  formatKg: {
    type: Function,
    required: true,
  },
  formatSignedPercent: {
    type: Function,
    required: true,
  },
})

defineEmits(['update:paceMode'])
</script>

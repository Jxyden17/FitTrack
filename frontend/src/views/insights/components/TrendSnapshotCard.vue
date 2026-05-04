<template>
  <article class="rounded-3xl bg-slate-950 bg-[radial-gradient(circle_at_top_right,rgba(16,185,129,0.32),transparent_18rem)] p-6 text-white shadow-[0_28px_80px_-48px_rgba(15,23,42,0.9)]">
    <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-300">
      {{ $t('insights.trendLabel') }}
    </p>
    <h2 class="mt-3 text-3xl font-semibold tracking-tight sm:text-2xl">{{ trendSummary }}</h2>
  </article>
</template>

<script setup>
defineProps({
  trendSummary: {
    type: String,
    required: true,
  },
})
</script>

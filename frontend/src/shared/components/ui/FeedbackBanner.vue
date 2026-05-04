<template>
  <p
    v-if="message"
    class="rounded-2xl border px-4 py-3 text-sm font-medium shadow-[0_14px_35px_-30px_rgba(15,23,42,0.45)]"
    :class="tones[tone]"
  >
    {{ message }}
  </p>
</template>

<script setup>
defineProps({
  message: {
    type: String,
    default: '',
  },
  tone: {
    type: String,
    default: 'success',
    validator: (v) => ['success', 'error'].includes(v),
  },
})

const tones = {
  success: 'border-emerald-200 bg-emerald-50 text-emerald-800',
  error: 'border-rose-200 bg-rose-50 text-rose-800',
}
</script>

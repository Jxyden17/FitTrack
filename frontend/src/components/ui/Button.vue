<template>
  <button
    :type="type"
    :disabled="disabled"
    :class="[base, variants[variant]]"
  >
    <slot />
  </button>
</template>

<script setup>
defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (v) => ['primary', 'success', 'secondary'].includes(v),
  },
  type: {
    type: String,
    default: 'button',
  },
  disabled: {
    type: Boolean,
    default: false,
  },
})

const base =
  'inline-flex min-h-11 items-center justify-center rounded-full px-5 py-2.5 text-sm font-semibold transition duration-200 focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-emerald-200 active:scale-[0.98] disabled:cursor-not-allowed disabled:active:scale-100'

const variants = {
  primary:
    'bg-slate-950 text-white shadow-[0_14px_35px_-22px_rgba(15,23,42,0.9)] hover:bg-slate-800 disabled:bg-slate-300 disabled:shadow-none',
  success:
    'bg-emerald-600 text-white shadow-[0_16px_36px_-22px_rgba(5,150,105,0.85)] hover:bg-emerald-500 disabled:bg-emerald-300 disabled:shadow-none',
  secondary:
    'border border-slate-300 bg-white/80 text-slate-700 shadow-[0_10px_30px_-26px_rgba(15,23,42,0.65)] hover:border-slate-400 hover:bg-white hover:text-slate-950 disabled:border-slate-200 disabled:bg-slate-50 disabled:text-slate-400 disabled:shadow-none',
}
</script>

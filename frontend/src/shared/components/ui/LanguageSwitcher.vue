<template>
  <label class="flex items-center gap-2 text-sm text-slate-600">
    <span class="sr-only">{{ $t('common.language') }}</span>
    <select
      :value="current"
      class="min-h-11 w-full rounded-2xl border border-slate-200 bg-white/90 px-4 py-3 text-base font-medium text-slate-700 outline-none transition hover:border-slate-300 focus:border-emerald-500 focus:ring-4 focus:ring-emerald-100 sm:rounded-full sm:px-3 sm:py-2 sm:text-sm"
      @change="onChange"
    >
      <option
        v-for="option in available"
        :key="option.code"
        :value="option.code"
      >
        {{ option.label }}
      </option>
    </select>
  </label>
</template>

<script setup>
import { useLocale } from '../../composables/useLocale'

const { current, available, setLocale } = useLocale()

const onChange = (event) => {
  setLocale(event.target.value)
}
</script>

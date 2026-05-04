<template>
  <label class="block space-y-2">
    <span :class="labelClass">{{ label }}</span>
    <input
      :type="type"
      :value="modelValue"
      :required="required"
      :placeholder="placeholder"
      :class="inputClass"
      @input="handleInput"
    >
  </label>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  label: {
    type: String,
    required: true,
  },
  type: {
    type: String,
    default: 'text',
  },
  required: {
    type: Boolean,
    default: false,
  },
  placeholder: {
    type: String,
    default: '',
  },
  trim: {
    type: Boolean,
    default: true,
  },
  tone: {
    type: String,
    default: 'light',
    validator: (v) => ['light', 'dark'].includes(v),
  },
})

const emit = defineEmits(['update:modelValue'])

const labelClass = {
  light: 'text-sm font-medium text-slate-700',
  dark: 'text-sm font-medium text-emerald-50',
}[props.tone]

const inputClass = {
  light:
    'min-h-12 w-full rounded-2xl border border-slate-300 bg-white px-4 py-3 text-base text-slate-950 outline-none transition placeholder:text-slate-400 focus:border-emerald-500 focus:ring-4 focus:ring-emerald-100',
  dark:
    'min-h-12 w-full rounded-2xl border border-white/15 bg-white/95 px-4 py-3 text-base text-slate-950 outline-none transition placeholder:text-slate-400 focus:border-emerald-300 focus:ring-4 focus:ring-emerald-300/20',
}[props.tone]

const handleInput = (event) => {
  const nextValue = props.trim ? event.target.value.trim() : event.target.value
  emit('update:modelValue', nextValue)
}
</script>

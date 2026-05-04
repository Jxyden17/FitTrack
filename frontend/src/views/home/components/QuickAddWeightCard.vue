<template>
  <article class="rounded-3xl bg-slate-950 bg-[radial-gradient(circle_at_top_right,rgba(16,185,129,0.34),transparent_18rem)] p-6 text-white shadow-[0_28px_80px_-44px_rgba(15,23,42,0.9)]">
    <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-300">
      {{ $t('home.quickAddLabel') }}
    </p>
    <h2 class="mt-3 text-2xl font-semibold tracking-tight">{{ $t('home.quickAddTitle') }}</h2>

    <form class="mt-6 space-y-4" @submit.prevent="$emit('submit')">
      <TextInput
        v-model="form.weightKg"
        :label="$t('weight.weightLabel')"
        type="number"
        required
        :trim="false"
        tone="dark"
      />
      <TextInput
        v-model="form.note"
        :label="$t('weight.noteLabel')"
        :placeholder="$t('weight.notePlaceholder')"
        tone="dark"
      />
      <p class="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm font-medium text-emerald-50">
        {{ $t('home.autoTimeHint') }}
      </p>
      <Button type="submit" variant="success" class="w-full" :disabled="isSubmitting">
        {{ isSubmitting ? $t('common.saving') : $t('home.quickAddButton') }}
      </Button>
    </form>
  </article>
</template>

<script setup>
import Button from '../../../shared/components/ui/Button.vue'
import TextInput from '../../../shared/components/ui/TextInput.vue'

defineProps({
  form: {
    type: Object,
    required: true,
  },
  isSubmitting: Boolean,
})

defineEmits(['submit'])
</script>

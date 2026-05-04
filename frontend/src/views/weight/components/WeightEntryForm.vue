<template>
  <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-44px_rgba(15,23,42,0.36)] backdrop-blur">
    <div class="mb-5">
      <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
        {{ $t('weight.newEntryLabel') }}
      </p>
      <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('weight.newEntryTitle') }}</h2>
    </div>

    <form class="grid gap-4 md:grid-cols-[1fr_1fr_1.4fr_auto]" @submit.prevent="$emit('submit')">
      <TextInput v-model="createForm.weightKg" :label="$t('weight.weightLabel')" type="number" required :trim="false" />
      <TextInput v-model="createForm.note" :label="$t('weight.noteLabel')" :placeholder="$t('weight.notePlaceholder')" />
      <div class="space-y-2 md:col-span-2">
        <button
          type="button"
          class="min-h-11 rounded-full border border-slate-300 bg-white/80 px-4 py-2 text-sm font-semibold text-slate-700 transition hover:bg-white hover:text-slate-950"
          @click="$emit('toggle-custom-date')"
        >
          {{ isCustomCreateDateOpen ? $t('weight.hideDateButton') : $t('weight.changeDateButton') }}
        </button>
        <p v-if="!isCustomCreateDateOpen" class="rounded-2xl bg-slate-50 px-4 py-3 text-sm font-medium text-slate-500">
          {{ $t('weight.autoDateHint') }}
        </p>
        <TextInput
          v-else
          v-model="createForm.measuredAt"
          :label="$t('weight.measuredAtLabel')"
          type="datetime-local"
          required
          :trim="false"
        />
      </div>
      <div class="flex items-end">
        <Button type="submit" class="w-full" :disabled="isSaving">
          {{ isSaving ? $t('common.saving') : $t('weight.addButton') }}
        </Button>
      </div>
    </form>
  </article>
</template>

<script setup>
import Button from '../../../shared/components/ui/Button.vue'
import TextInput from '../../../shared/components/ui/TextInput.vue'

defineProps({
  createForm: {
    type: Object,
    required: true,
  },
  isSaving: Boolean,
  isCustomCreateDateOpen: Boolean,
})

defineEmits(['submit', 'toggle-custom-date'])
</script>

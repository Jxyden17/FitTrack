<template>
  <article
    v-if="entries.length"
    class="rounded-3xl border border-white/80 bg-white/85 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.34)] backdrop-blur"
  >
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('weight.logLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('weight.logTitle') }}</h2>
        <p class="mt-1 text-sm text-slate-500">{{ $t('weight.entryCount', { count: entries.length }) }}</p>
      </div>
      <div class="grid grid-cols-2 gap-1 rounded-full border border-slate-200 bg-slate-50 p-1">
        <button
          v-for="option in sortOptions"
          :key="option.value"
          type="button"
          class="min-h-10 rounded-full px-3 text-sm font-semibold transition"
          :class="sortOrder === option.value ? 'bg-slate-950 text-white shadow-sm' : 'text-slate-600'"
          @click="$emit('update:sortOrder', option.value)"
        >
          {{ option.label }}
        </button>
      </div>
    </div>

    <div class="mt-5 divide-y divide-slate-100 overflow-hidden rounded-3xl border border-slate-100 bg-slate-50/80">
      <article
        v-for="entry in sortedEntries"
        :key="entry.id"
        class="bg-white/70 p-4"
      >
        <form v-if="editingId === entry.id" class="space-y-4" @submit.prevent="$emit('submit-update', entry.id)">
          <div class="grid gap-4 md:grid-cols-3">
            <TextInput v-model="editForm.weightKg" :label="$t('weight.weightLabel')" type="number" required :trim="false" />
            <TextInput
              v-model="editForm.measuredAt"
              :label="$t('weight.measuredAtLabel')"
              type="datetime-local"
              required
              :trim="false"
            />
            <TextInput v-model="editForm.note" :label="$t('weight.noteLabel')" />
          </div>
          <div class="flex flex-wrap gap-2">
            <Button type="submit" class="flex-1 sm:flex-none" :disabled="isSaving">{{ $t('common.save') }}</Button>
            <Button variant="secondary" class="flex-1 sm:flex-none" @click="$emit('cancel-edit')">{{ $t('common.cancel') }}</Button>
          </div>
        </form>

        <div v-else class="grid gap-4 sm:grid-cols-[minmax(0,1fr)_auto] sm:items-center">
          <div class="min-w-0">
            <div class="flex items-start justify-between gap-4 sm:block">
              <div>
                <p class="text-sm font-semibold text-slate-500">{{ formatDate(entry.measuredAt) }}</p>
                <p class="mt-1 text-sm text-slate-400">{{ formatTime(entry.measuredAt) }}</p>
              </div>
              <p class="text-3xl font-semibold tracking-tight text-slate-950 sm:mt-2 sm:text-2xl">{{ formatKg(entry.weightKg) }}</p>
            </div>
            <p v-if="entry.note" class="mt-3 text-sm leading-6 text-slate-600">{{ entry.note }}</p>
            <p v-else class="mt-3 text-sm text-slate-400">{{ $t('weight.noNote') }}</p>
          </div>
          <div class="flex gap-2 sm:shrink-0">
            <Button variant="secondary" class="flex-1 sm:flex-none" @click="$emit('start-edit', entry)">{{ $t('common.edit') }}</Button>
            <Button variant="secondary" class="flex-1 sm:flex-none" :disabled="isSaving" @click="$emit('remove-entry', entry.id)">
              {{ $t('common.delete') }}
            </Button>
          </div>
        </div>
      </article>
    </div>
  </article>

  <article v-else class="rounded-3xl border border-dashed border-slate-300 bg-white/75 p-8 text-center shadow-[0_18px_50px_-44px_rgba(15,23,42,0.34)] backdrop-blur">
    <h2 class="text-xl font-semibold text-slate-950">{{ $t('weight.emptyTitle') }}</h2>
    <p class="mt-2 text-sm leading-6 text-slate-500">{{ $t('weight.emptyDescription') }}</p>
  </article>
</template>

<script setup>
import Button from '../../../shared/components/ui/Button.vue'
import TextInput from '../../../shared/components/ui/TextInput.vue'

defineProps({
  entries: {
    type: Array,
    default: () => [],
  },
  sortedEntries: {
    type: Array,
    default: () => [],
  },
  sortOptions: {
    type: Array,
    default: () => [],
  },
  sortOrder: {
    type: String,
    required: true,
  },
  editingId: {
    type: [Number, String],
    default: null,
  },
  editForm: {
    type: Object,
    required: true,
  },
  isSaving: Boolean,
  formatKg: {
    type: Function,
    required: true,
  },
  formatDate: {
    type: Function,
    required: true,
  },
  formatTime: {
    type: Function,
    required: true,
  },
})

defineEmits(['update:sortOrder', 'submit-update', 'cancel-edit', 'start-edit', 'remove-entry'])
</script>

<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('weight.label')"
      :title="$t('weight.title')"
      :description="$t('weight.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />
    <FeedbackBanner :message="successMessage" tone="success" />

    <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-44px_rgba(15,23,42,0.36)] backdrop-blur">
      <div class="mb-5">
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
          {{ $t('weight.newEntryLabel') }}
        </p>
        <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('weight.newEntryTitle') }}</h2>
      </div>

      <form class="grid gap-4 md:grid-cols-[1fr_1fr_1.4fr_auto]" @submit.prevent="submitCreate">
        <TextInput v-model="createForm.weightKg" :label="$t('weight.weightLabel')" type="number" required :trim="false" />
        <TextInput
          v-model="createForm.measuredAt"
          :label="$t('weight.measuredAtLabel')"
          type="datetime-local"
          required
          :trim="false"
        />
        <TextInput v-model="createForm.note" :label="$t('weight.noteLabel')" :placeholder="$t('weight.notePlaceholder')" />
        <div class="flex items-end">
          <Button type="submit" class="w-full" :disabled="isSaving">
            {{ isSaving ? $t('common.saving') : $t('weight.addButton') }}
          </Button>
        </div>
      </form>
    </article>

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
            @click="sortOrder = option.value"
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
          <form v-if="editingId === entry.id" class="space-y-4" @submit.prevent="submitUpdate(entry.id)">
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
              <Button variant="secondary" class="flex-1 sm:flex-none" @click="cancelEdit">{{ $t('common.cancel') }}</Button>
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
              <Button variant="secondary" class="flex-1 sm:flex-none" @click="startEdit(entry)">{{ $t('common.edit') }}</Button>
              <Button variant="secondary" class="flex-1 sm:flex-none" :disabled="isSaving" @click="removeEntry(entry.id)">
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
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../components/ui/PageHeader.vue'
import TextInput from '../components/ui/TextInput.vue'
import Button from '../components/ui/Button.vue'
import FeedbackBanner from '../components/ui/FeedbackBanner.vue'
import { useAuth } from '../composables/useAuth'
import {
  createWeightEntry,
  deleteWeightEntry,
  listWeightEntries,
  updateWeightEntry,
} from '../services/weightEntryService'

const auth = useAuth()
const { t, locale } = useI18n()

const entries = ref([])
const errorMessage = ref('')
const successMessage = ref('')
const isSaving = ref(false)
const editingId = ref(null)
const sortOrder = ref('newest')

const sortOptions = computed(() => [
  { value: 'newest', label: t('weight.sortNewest') },
  { value: 'oldest', label: t('weight.sortOldest') },
])

const sortedEntries = computed(() =>
  [...entries.value].sort((a, b) => {
    const diff = new Date(a.measuredAt) - new Date(b.measuredAt)
    return sortOrder.value === 'oldest' ? diff : -diff
  }),
)

const createForm = reactive({
  weightKg: '',
  measuredAt: new Date().toISOString().slice(0, 16),
  note: '',
})

const editForm = reactive({
  weightKg: '',
  measuredAt: '',
  note: '',
})

const loadEntries = async () => {
  errorMessage.value = ''

  try {
    entries.value = (await listWeightEntries(auth.accessToken.value)) ?? []
  } catch (error) {
    errorMessage.value = error.message
  }
}

const submitCreate = async () => {
  isSaving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await createWeightEntry(toPayload(createForm), auth.accessToken.value)
    createForm.weightKg = ''
    createForm.note = ''
    successMessage.value = t('weight.addSuccess')
    await loadEntries()
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSaving.value = false
  }
}

const startEdit = (entry) => {
  editingId.value = entry.id
  editForm.weightKg = String(entry.weightKg)
  editForm.measuredAt = entry.measuredAt.slice(0, 16)
  editForm.note = entry.note ?? ''
}

const cancelEdit = () => {
  editingId.value = null
}

const submitUpdate = async (id) => {
  isSaving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await updateWeightEntry(id, toPayload(editForm), auth.accessToken.value)
    editingId.value = null
    successMessage.value = t('weight.updateSuccess')
    await loadEntries()
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSaving.value = false
  }
}

const removeEntry = async (id) => {
  isSaving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await deleteWeightEntry(id, auth.accessToken.value)
    successMessage.value = t('weight.deleteSuccess')
    await loadEntries()
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSaving.value = false
  }
}

const toPayload = (source) => ({
  weightKg: Number(source.weightKg),
  measuredAt: source.measuredAt,
  note: source.note,
})

const formatKg = (value) => `${Number(value).toFixed(2)} kg`
const formatDate = (value) =>
  new Intl.DateTimeFormat(locale.value, {
    weekday: 'short',
    month: 'short',
    day: 'numeric',
  }).format(new Date(value))

const formatTime = (value) =>
  new Intl.DateTimeFormat(locale.value, {
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))

onMounted(loadEntries)
</script>

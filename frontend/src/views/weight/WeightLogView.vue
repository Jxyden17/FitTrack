<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('weight.label')"
      :title="$t('weight.title')"
      :description="$t('weight.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />
    <FeedbackBanner :message="successMessage" tone="success" />

    <WeightEntryForm
      :create-form="createForm"
      :is-saving="isSaving"
      :is-custom-create-date-open="isCustomCreateDateOpen"
      @submit="submitCreate"
      @toggle-custom-date="isCustomCreateDateOpen = !isCustomCreateDateOpen"
    />

    <WeightEntryList
      v-model:sort-order="sortOrder"
      :entries="entries"
      :sorted-entries="sortedEntries"
      :sort-options="sortOptions"
      :editing-id="editingId"
      :edit-form="editForm"
      :is-saving="isSaving"
      :format-kg="formatKg"
      :format-date="formatDate"
      :format-time="formatTime"
      @submit-update="submitUpdate"
      @cancel-edit="cancelEdit"
      @start-edit="startEdit"
      @remove-entry="removeEntry"
    />
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../../shared/components/ui/PageHeader.vue'
import FeedbackBanner from '../../shared/components/ui/FeedbackBanner.vue'
import { useAuth } from '../../shared/composables/useAuth'
import {
  createWeightEntry,
  deleteWeightEntry,
  listWeightEntries,
  updateWeightEntry,
} from '../../services/weightEntryService'
import WeightEntryForm from './components/WeightEntryForm.vue'
import WeightEntryList from './components/WeightEntryList.vue'

const auth = useAuth()
const { t, locale } = useI18n()

const entries = ref([])
const errorMessage = ref('')
const successMessage = ref('')
const isSaving = ref(false)
const editingId = ref(null)
const sortOrder = ref('newest')
const isCustomCreateDateOpen = ref(false)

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
    await createWeightEntry(toCreatePayload(), auth.accessToken.value)
    createForm.weightKg = ''
    createForm.note = ''
    createForm.measuredAt = getCurrentDateTimeValue()
    isCustomCreateDateOpen.value = false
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

const toCreatePayload = () => ({
  weightKg: Number(createForm.weightKg),
  measuredAt: isCustomCreateDateOpen.value ? createForm.measuredAt : getCurrentDateTimeValue(),
  note: createForm.note,
})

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

const getCurrentDateTimeValue = () => new Date().toISOString().slice(0, 16)

onMounted(loadEntries)
</script>

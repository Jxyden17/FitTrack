<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('home.label')"
      :title="$t('home.title', { name: auth.currentUserName.value || $t('home.fallbackName') })"
      :description="$t('home.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />
    <FeedbackBanner :message="successMessage" tone="success" />

    <DashboardStatusCard
      :latest-status-text="latestStatusText"
      :primary-metrics="primaryMetrics"
    />

    <div class="grid gap-5 lg:grid-cols-[0.95fr_1.05fr]">
      <QuickAddWeightCard
        :form="form"
        :is-submitting="isSubmitting"
        @submit="submitEntry"
      />

      <RecentEntriesCard
        :recent-entries="recentEntries"
        :format-kg="formatKg"
        :format-date="formatDate"
      />
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../../shared/components/ui/PageHeader.vue'
import FeedbackBanner from '../../shared/components/ui/FeedbackBanner.vue'
import { useAuth } from '../../shared/composables/useAuth'
import { createWeightEntry, listWeightEntries } from '../../services/weightEntryService'
import { getWeightInsights } from '../../services/weightInsightService'
import DashboardStatusCard from './components/DashboardStatusCard.vue'
import QuickAddWeightCard from './components/QuickAddWeightCard.vue'
import RecentEntriesCard from './components/RecentEntriesCard.vue'

const auth = useAuth()
const { t } = useI18n()

const insights = ref(null)
const entries = ref([])
const errorMessage = ref('')
const successMessage = ref('')
const isSubmitting = ref(false)

const form = reactive({
  weightKg: '',
  note: '',
})

const sortedEntries = computed(() =>
  [...entries.value].sort((a, b) => new Date(b.measuredAt) - new Date(a.measuredAt)),
)

const recentEntries = computed(() => sortedEntries.value.slice(0, 4))

const primaryMetrics = computed(() => [
  {
    label: t('home.latestMetric'),
    value: formatNullableKg(insights.value?.latestWeightKg),
    helper: insights.value?.latestMeasuredAt ? formatDate(insights.value.latestMeasuredAt) : t('home.noData'),
  },
  {
    label: t('home.changeMetric'),
    value: formatSignedKg(insights.value?.changeSincePreviousKg),
    helper: t('home.sincePrevious'),
  },
  {
    label: t('home.fourWeekMetric'),
    value: formatSignedKg(insights.value?.fourWeekChangeKg),
    helper: t('home.fourWeekHelper'),
  },
  {
    label: t('home.trendMetric'),
    value: insights.value?.trendSummary ?? t('home.noData'),
    helper: t('home.trendHelper'),
  },
])

const latestStatusText = computed(() => {
  if (!insights.value?.latestMeasuredAt) return t('home.statusNoData')

  const latestDate = new Date(insights.value.latestMeasuredAt)
  const today = new Date()
  latestDate.setHours(0, 0, 0, 0)
  today.setHours(0, 0, 0, 0)

  const daysAgo = Math.max(0, Math.round((today - latestDate) / 86400000))

  if (daysAgo === 0) return t('home.statusToday')
  if (daysAgo === 1) return t('home.statusYesterday')
  return t('home.statusDaysAgo', { count: daysAgo })
})

const loadDashboard = async () => {
  errorMessage.value = ''

  try {
    const [nextInsights, nextEntries] = await Promise.all([
      getWeightInsights(auth.accessToken.value),
      listWeightEntries(auth.accessToken.value),
    ])
    insights.value = nextInsights
    entries.value = nextEntries ?? []
  } catch (error) {
    errorMessage.value = error.message
  }
}

const submitEntry = async () => {
  isSubmitting.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    await createWeightEntry(
      {
        weightKg: Number(form.weightKg),
        measuredAt: getCurrentDateTimeValue(),
        note: form.note,
      },
      auth.accessToken.value,
    )
    form.weightKg = ''
    form.note = ''
    successMessage.value = t('home.addSuccess')
    await loadDashboard()
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSubmitting.value = false
  }
}

const formatKg = (value) => `${Number(value).toFixed(2)} kg`
const formatNullableKg = (value) => (value == null ? t('home.noData') : formatKg(value))
const formatSignedKg = (value) => {
  if (value == null) return t('home.noData')
  const number = Number(value)
  return `${number > 0 ? '+' : ''}${number.toFixed(2)} kg`
}
const formatDate = (value) =>
  new Intl.DateTimeFormat(undefined, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))

const getCurrentDateTimeValue = () => new Date().toISOString().slice(0, 16)

onMounted(loadDashboard)
</script>

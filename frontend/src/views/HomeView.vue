<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('home.label')"
      :title="$t('home.title', { name: auth.currentUserName.value || $t('home.fallbackName') })"
      :description="$t('home.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />
    <FeedbackBanner :message="successMessage" tone="success" />

    <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_24px_70px_-46px_rgba(15,23,42,0.4)] backdrop-blur sm:p-6">
      <div class="flex flex-col gap-5 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
            {{ $t('home.todayLabel') }}
          </p>
          <h2 class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ $t('home.todayTitle') }}</h2>
          <p class="mt-2 text-sm leading-6 text-slate-500">{{ latestStatusText }}</p>
        </div>
        <RouterLink
          class="inline-flex min-h-11 items-center justify-center rounded-full border border-slate-300 bg-white/80 px-5 py-2.5 text-sm font-semibold text-slate-700 shadow-[0_10px_30px_-26px_rgba(15,23,42,0.65)] transition hover:bg-white hover:text-slate-950"
          to="/insights"
        >
          {{ $t('home.viewInsights') }}
        </RouterLink>
      </div>

      <div class="mt-5 grid gap-2 sm:grid-cols-2 lg:grid-cols-4">
        <div
          v-for="metric in primaryMetrics"
          :key="metric.label"
          class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
        >
          <p class="text-[0.68rem] font-semibold uppercase tracking-[0.22em] text-slate-500">{{ metric.label }}</p>
          <p class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ metric.value }}</p>
          <p class="mt-1 text-sm text-slate-500">{{ metric.helper }}</p>
        </div>
      </div>
    </article>

    <div class="grid gap-5 lg:grid-cols-[0.95fr_1.05fr]">
      <article class="rounded-3xl bg-slate-950 bg-[radial-gradient(circle_at_top_right,rgba(16,185,129,0.34),transparent_18rem)] p-6 text-white shadow-[0_28px_80px_-44px_rgba(15,23,42,0.9)]">
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-300">
          {{ $t('home.quickAddLabel') }}
        </p>
        <h2 class="mt-3 text-2xl font-semibold tracking-tight">{{ $t('home.quickAddTitle') }}</h2>

        <form class="mt-6 space-y-4" @submit.prevent="submitEntry">
          <TextInput
            v-model="form.weightKg"
            :label="$t('weight.weightLabel')"
            type="number"
            required
            :trim="false"
            tone="dark"
          />
          <TextInput
            v-model="form.measuredAt"
            :label="$t('weight.measuredAtLabel')"
            type="datetime-local"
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
          <Button type="submit" variant="success" class="w-full" :disabled="isSubmitting">
            {{ isSubmitting ? $t('common.saving') : $t('home.quickAddButton') }}
          </Button>
        </form>
      </article>

      <article class="rounded-3xl border border-white/80 bg-white/85 p-6 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.42)] backdrop-blur">
        <div class="flex items-center justify-between gap-4">
          <div>
            <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
              {{ $t('home.recentLabel') }}
            </p>
            <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('home.recentTitle') }}</h2>
          </div>
          <RouterLink class="text-sm font-semibold text-emerald-700 hover:text-emerald-600" to="/weight">
            {{ $t('home.viewAll') }}
          </RouterLink>
        </div>

        <div v-if="recentEntries.length" class="mt-5 space-y-3">
          <div
            v-for="entry in recentEntries"
            :key="entry.id"
            class="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-4 rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
          >
            <div class="min-w-0">
              <p class="text-lg font-semibold tracking-tight text-slate-950">{{ formatKg(entry.weightKg) }}</p>
              <p class="text-sm text-slate-500">{{ formatDate(entry.measuredAt) }}</p>
              <p class="mt-1 truncate text-sm text-slate-500">{{ entry.note || $t('weight.noNote') }}</p>
            </div>
            <span class="h-2.5 w-2.5 rounded-full bg-emerald-500" aria-hidden="true" />
          </div>
        </div>

        <div v-else class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
          {{ $t('home.emptyRecent') }}
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useI18n } from 'vue-i18n'
import PageHeader from '../components/ui/PageHeader.vue'
import TextInput from '../components/ui/TextInput.vue'
import Button from '../components/ui/Button.vue'
import FeedbackBanner from '../components/ui/FeedbackBanner.vue'
import { useAuth } from '../composables/useAuth'
import { createWeightEntry, listWeightEntries } from '../services/weightEntryService'
import { getWeightInsights } from '../services/weightInsightService'

const auth = useAuth()
const { t } = useI18n()

const insights = ref(null)
const entries = ref([])
const errorMessage = ref('')
const successMessage = ref('')
const isSubmitting = ref(false)

const form = reactive({
  weightKg: '',
  measuredAt: new Date().toISOString().slice(0, 16),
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
        measuredAt: form.measuredAt,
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

onMounted(loadDashboard)
</script>

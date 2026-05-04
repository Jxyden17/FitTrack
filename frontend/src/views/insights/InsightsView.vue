<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('insights.label')"
      :title="$t('insights.title')"
      :description="$t('insights.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />

    <SevenDayChartCard
      :chart-has-data="chartHasData"
      :chart-range-label="chartRangeLabel"
      :guide-controls="guideControls"
      :chart-ticks="chartTicks"
      :active-guide-lines="activeGuideLines"
      :chart-line-segments="chartLineSegments"
      :chart-points="chartPoints"
      :selected-chart-day="selectedChartDay"
      :selected-guide-details="selectedGuideDetails"
      :format-kg="formatKg"
      :format-compact-kg="formatCompactKg"
      :format-date-time="formatDateTimeForLocale"
      @toggle-guide="toggleGuide"
      @select-day="selectChartDay"
    />

    <MeasurementTimingCard :measurement-check="measurementCheck" />

    <PaceCheckCard
      v-model:pace-mode="paceMode"
      :pace-modes="paceModes"
      :tempo-check="tempoCheck"
      :pace-status="paceStatus"
      :pace-comparison-text="paceComparisonText"
      :format-kg="formatKg"
      :format-signed-percent="formatSignedPercent"
    />

    <SummaryStatsCard :metrics="metrics" />

    <TrendSnapshotCard :trend-summary="trendSummary" />

    <WeeklyAveragesCard
      :weekly-averages="weeklyAverages"
      :format-kg="formatKg"
    />
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../../shared/components/ui/PageHeader.vue'
import FeedbackBanner from '../../shared/components/ui/FeedbackBanner.vue'
import { useAuth } from '../../shared/composables/useAuth'
import { getWeightInsights } from '../../services/weightInsightService'
import { listWeightEntries } from '../../services/weightEntryService'
import MeasurementTimingCard from './components/MeasurementTimingCard.vue'
import PaceCheckCard from './components/PaceCheckCard.vue'
import SevenDayChartCard from './components/SevenDayChartCard.vue'
import SummaryStatsCard from './components/SummaryStatsCard.vue'
import TrendSnapshotCard from './components/TrendSnapshotCard.vue'
import WeeklyAveragesCard from './components/WeeklyAveragesCard.vue'
import { useMeasurementTiming } from './composables/useMeasurementTiming'
import { usePaceCheck } from './composables/usePaceCheck'
import { useSevenDayChart } from './composables/useSevenDayChart'
import {
  formatCompactKg,
  formatDate,
  formatDateTime,
  formatKg,
  formatNullableKg,
  formatSignedKg,
  formatSignedPercent,
} from './utils/formatters'

const auth = useAuth()
const { t, locale } = useI18n()

const insights = ref(null)
const entries = ref([])
const errorMessage = ref('')

const sortedEntries = computed(() =>
  [...entries.value].sort((a, b) => new Date(a.measuredAt) - new Date(b.measuredAt)),
)

const metrics = computed(() => [
  { label: t('insights.latest'), value: formatNullableKg(insights.value?.latestWeightKg, t('home.noData')) },
  { label: t('insights.previousChange'), value: formatSignedKg(insights.value?.changeSincePreviousKg, t('home.noData')) },
  { label: t('insights.fourWeekChange'), value: formatSignedKg(insights.value?.fourWeekChangeKg, t('home.noData')) },
  { label: t('insights.minimum'), value: formatNullableKg(insights.value?.minWeightKg, t('home.noData')) },
  { label: t('insights.maximum'), value: formatNullableKg(insights.value?.maxWeightKg, t('home.noData')) },
  { label: t('insights.latestDate'), value: insights.value?.latestMeasuredAt ? formatDate(insights.value.latestMeasuredAt, locale.value) : t('home.noData') },
])

const weeklyAverages = computed(() => insights.value?.weeklyAverages ?? [])
const trendSummary = computed(() => insights.value?.trendSummary ?? t('home.noData'))
const formatDateTimeForLocale = (value) => formatDateTime(value, locale.value)

const {
  chartHasData,
  chartRangeLabel,
  guideControls,
  activeGuideLines,
  chartLineSegments,
  chartPoints,
  chartTicks,
  selectedChartDay,
  selectedGuideDetails,
  toggleGuide,
  selectChartDay,
} = useSevenDayChart(entries, t, locale)

const { measurementCheck } = useMeasurementTiming(sortedEntries, t)

const {
  paceMode,
  paceModes,
  tempoCheck,
  paceStatus,
  paceComparisonText,
} = usePaceCheck(sortedEntries, t)

const loadInsights = async () => {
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

onMounted(loadInsights)
</script>

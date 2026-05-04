<template>
  <section class="space-y-7">
    <PageHeader
      :label="$t('insights.label')"
      :title="$t('insights.title')"
      :description="$t('insights.description')"
    />

    <FeedbackBanner :message="errorMessage" tone="error" />

    <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.4)] backdrop-blur sm:p-6">
      <div class="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
            {{ $t('insights.sevenDayLabel') }}
          </p>
          <h2 class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ $t('insights.sevenDayTitle') }}</h2>
        </div>
        <p v-if="chartHasData" class="w-fit rounded-full border border-emerald-100 bg-emerald-50 px-3 py-1 text-sm font-semibold text-emerald-800">
          {{ chartRangeLabel }}
        </p>
      </div>

      <div
        v-if="chartHasData"
        class="mt-5 overflow-hidden rounded-3xl border border-slate-100 bg-slate-50/80 p-3"
      >
        <div class="mb-3 flex flex-col gap-2 sm:flex-row sm:flex-wrap">
          <label
            v-for="guide in guideControls"
            :key="guide.key"
            class="inline-flex min-h-11 items-center gap-2 rounded-2xl border px-3 py-2 text-sm font-semibold transition"
            :class="guide.enabled
              ? guide.activeClass
              : 'border-slate-200 bg-white/80 text-slate-600'"
          >
            <input
              type="checkbox"
              class="sr-only"
              :checked="guide.enabled"
              @change="toggleGuide(guide.key)"
            >
            <span
              class="h-2.5 w-2.5 rounded-full"
              :class="guide.dotClass"
              aria-hidden="true"
            />
            {{ guide.label }}
          </label>
        </div>

        <svg
          class="h-64 w-full"
          role="img"
          :aria-label="$t('insights.sevenDayTitle')"
          viewBox="0 0 360 220"
        >
          <line
            v-for="tick in chartTicks"
            :key="tick.value"
            x1="48"
            x2="344"
            :y1="tick.y"
            :y2="tick.y"
            class="stroke-slate-200"
            stroke-width="1"
          />
          <text
            v-for="tick in chartTicks"
            :key="`${tick.value}-label`"
            x="0"
            :y="tick.y + 4"
            class="fill-slate-500 text-[10px] font-medium"
          >
            {{ formatCompactKg(tick.value) }}
          </text>
          <path
            v-for="guide in activeGuideLines"
            :key="guide.key"
            :d="guide.path"
            fill="none"
            :stroke="guide.color"
            stroke-dasharray="7 7"
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="3"
          />
          <g
            v-for="guide in activeGuideLines"
            :key="`${guide.key}-points`"
          >
            <circle
              v-for="point in guide.points"
              :key="`${guide.key}-${point.dayKey}`"
              :cx="point.x"
              :cy="point.y"
              r="9"
              class="cursor-pointer fill-transparent"
              role="button"
              tabindex="0"
              :aria-label="`${guide.label}: ${formatKg(point.value)}`"
              @click="selectChartDay(point.dayKey)"
              @keydown.enter.prevent="selectChartDay(point.dayKey)"
              @keydown.space.prevent="selectChartDay(point.dayKey)"
            />
            <circle
              v-for="point in guide.points"
              :key="`${guide.key}-${point.dayKey}-dot`"
              :cx="point.x"
              :cy="point.y"
              r="3"
              :fill="guide.color"
              class="pointer-events-none"
            />
          </g>
          <path
            v-for="segment in chartLineSegments"
            :key="segment"
            :d="segment"
            fill="none"
            stroke="#059669"
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="4"
          />
          <g
            v-for="point in chartPoints"
            :key="point.key"
            :class="point.hasValue ? 'cursor-pointer' : ''"
            role="button"
            :tabindex="point.hasValue ? 0 : undefined"
            :aria-label="point.hasValue ? `${point.label}: ${formatKg(point.value)}` : undefined"
            @click="selectChartDay(point.key)"
            @keydown.enter.prevent="selectChartDay(point.key)"
            @keydown.space.prevent="selectChartDay(point.key)"
          >
            <line
              :x1="point.x"
              :x2="point.x"
              y1="20"
              y2="178"
              class="stroke-slate-200/70"
              stroke-width="1"
            />
            <circle
              v-if="point.hasValue"
              :cx="point.x"
              :cy="point.y"
              r="11"
              class="fill-transparent"
            />
            <circle
              v-if="point.hasValue"
              :cx="point.x"
              :cy="point.y"
              :r="selectedChartDay?.key === point.key ? 7 : 5"
              :class="selectedChartDay?.key === point.key ? 'fill-emerald-600 stroke-white' : 'fill-white stroke-emerald-600'"
              stroke-width="3"
            />
            <circle
              v-else
              :cx="point.x"
              cy="178"
              r="3"
              class="fill-slate-300"
            />
            <text
              :x="point.x"
              y="202"
              text-anchor="middle"
              class="fill-slate-500 text-[10px] font-semibold"
            >
              {{ point.label }}
            </text>
          </g>
        </svg>

        <div
          v-if="selectedChartDay"
          class="mt-3 rounded-2xl border border-emerald-100 bg-white px-4 py-3 shadow-[0_18px_45px_-36px_rgba(15,23,42,0.55)]"
        >
          <p class="text-xs font-semibold uppercase tracking-[0.22em] text-emerald-700">
            {{ selectedChartDay.label }}
          </p>
          <div class="mt-3 space-y-2">
            <div class="flex items-center justify-between gap-3">
              <p class="text-sm font-medium text-slate-500">{{ $t('insights.actualWeightLabel') }}</p>
              <div class="text-right">
                <p class="text-lg font-semibold tracking-tight text-slate-950">
                  {{ selectedChartDay.hasValue ? formatKg(selectedChartDay.value) : $t('insights.noMeasurement') }}
                </p>
                <p v-if="selectedChartDay.hasValue" class="text-xs font-medium text-slate-500">
                  {{ formatDateTime(selectedChartDay.measuredAt) }}
                </p>
              </div>
            </div>
            <div
              v-for="guide in selectedGuideDetails"
              :key="guide.key"
              class="flex items-center justify-between gap-3 rounded-xl px-3 py-2"
              :class="guide.key === 'loss' ? 'bg-red-50 text-red-800' : 'bg-blue-50 text-blue-800'"
            >
              <span class="flex items-center gap-2 text-sm font-semibold">
                <span class="h-2.5 w-2.5 rounded-full" :style="{ backgroundColor: guide.color }" />
                {{ guide.label }}
              </span>
              <span class="text-sm font-semibold">{{ formatKg(guide.value) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
        {{ $t('insights.emptySevenDay') }}
      </div>
    </article>

    <article class="rounded-3xl border border-white/80 bg-white/90 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.36)] backdrop-blur">
      <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
            {{ $t('insights.paceLabel') }}
          </p>
          <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.paceTitle') }}</h2>
        </div>
        <div class="grid grid-cols-2 gap-1 rounded-full border border-slate-200 bg-slate-50 p-1">
          <button
            v-for="mode in paceModes"
            :key="mode.key"
            type="button"
            class="min-h-10 rounded-full px-3 text-sm font-semibold transition"
            :class="paceMode === mode.key ? 'bg-slate-950 text-white shadow-sm' : 'text-slate-600'"
            @click="paceMode = mode.key"
          >
            {{ mode.label }}
          </button>
        </div>
      </div>

      <div v-if="tempoCheck" class="mt-5 space-y-4">
        <div class="grid gap-2 sm:grid-cols-3">
          <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
            <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.pacePreviousLabel') }}</p>
            <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatKg(tempoCheck.previousWeight) }}</p>
          </div>
          <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
            <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.paceCurrentLabel') }}</p>
            <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatKg(tempoCheck.currentWeight) }}</p>
          </div>
          <div class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3">
            <p class="text-xs font-semibold uppercase tracking-[0.2em] text-slate-500">{{ $t('insights.paceChangeLabel') }}</p>
            <p class="mt-2 text-xl font-semibold tracking-tight text-slate-950">{{ formatSignedPercent(tempoCheck.changePercent) }}</p>
          </div>
        </div>

        <div class="rounded-2xl border px-4 py-3" :class="paceStatus.toneClass">
          <p class="text-sm font-semibold">{{ paceStatus.label }}</p>
          <p class="mt-2 text-sm leading-6">{{ paceComparisonText }}</p>
          <p class="mt-2 text-sm leading-6">{{ paceStatus.body }}</p>
        </div>
      </div>

      <div v-else class="mt-5 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
        {{ $t('insights.paceEmpty') }}
      </div>
    </article>

    <article class="rounded-3xl border border-white/80 bg-white/85 p-5 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.36)] backdrop-blur">
      <div class="flex items-center justify-between gap-4">
        <div>
          <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
            {{ $t('insights.summaryLabel') }}
          </p>
          <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.summaryTitle') }}</h2>
        </div>
      </div>

      <div class="mt-5 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
        <div
          v-for="metric in metrics"
          :key="metric.label"
          class="rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
        >
          <p class="text-[0.68rem] font-semibold uppercase tracking-[0.22em] text-slate-500">{{ metric.label }}</p>
          <p class="mt-2 text-2xl font-semibold tracking-tight text-slate-950">{{ metric.value }}</p>
        </div>
      </div>
    </article>

    <article class="rounded-3xl bg-slate-950 bg-[radial-gradient(circle_at_top_right,rgba(16,185,129,0.32),transparent_18rem)] p-6 text-white shadow-[0_28px_80px_-48px_rgba(15,23,42,0.9)]">
      <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-300">
        {{ $t('insights.trendLabel') }}
      </p>
      <h2 class="mt-3 text-3xl font-semibold tracking-tight sm:text-2xl">{{ insights?.trendSummary ?? $t('home.noData') }}</h2>
    </article>

    <article class="rounded-3xl border border-white/80 bg-white/85 p-6 shadow-[0_22px_60px_-45px_rgba(15,23,42,0.4)] backdrop-blur">
      <div class="flex items-center justify-between gap-4">
        <div>
          <p class="text-xs font-semibold uppercase tracking-[0.24em] text-emerald-700">
            {{ $t('insights.weeklyLabel') }}
          </p>
          <h2 class="mt-2 text-xl font-semibold text-slate-950">{{ $t('insights.weeklyTitle') }}</h2>
        </div>
      </div>

      <div v-if="insights?.weeklyAverages?.length" class="mt-5 space-y-3">
        <div
          v-for="week in insights.weeklyAverages"
          :key="`${week.year}-${week.week}`"
          class="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-4 rounded-2xl border border-slate-100 bg-slate-50/90 px-4 py-3"
        >
          <div class="min-w-0">
            <p class="font-semibold text-slate-950">{{ $t('insights.weekLabel', { week: week.week, year: week.year }) }}</p>
            <p class="text-sm text-slate-500">{{ $t('insights.entryCount', { count: week.entryCount }) }}</p>
          </div>
          <p class="text-lg font-semibold tracking-tight text-slate-950">{{ formatKg(week.averageWeightKg) }}</p>
        </div>
      </div>

      <div v-else class="mt-6 rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-sm text-slate-500">
        {{ $t('insights.emptyWeekly') }}
      </div>
    </article>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import PageHeader from '../components/ui/PageHeader.vue'
import FeedbackBanner from '../components/ui/FeedbackBanner.vue'
import { useAuth } from '../composables/useAuth'
import { getWeightInsights } from '../services/weightInsightService'
import { listWeightEntries } from '../services/weightEntryService'

const auth = useAuth()
const { t, locale } = useI18n()

const insights = ref(null)
const entries = ref([])
const errorMessage = ref('')
const showLossGuide = ref(false)
const showGainGuide = ref(false)
const selectedChartPointKey = ref('')
const paceMode = ref('loss')
const chartBounds = {
  left: 48,
  right: 344,
  top: 20,
  bottom: 178,
}

const metrics = computed(() => [
  { label: t('insights.latest'), value: formatNullableKg(insights.value?.latestWeightKg) },
  { label: t('insights.previousChange'), value: formatSignedKg(insights.value?.changeSincePreviousKg) },
  { label: t('insights.fourWeekChange'), value: formatSignedKg(insights.value?.fourWeekChangeKg) },
  { label: t('insights.minimum'), value: formatNullableKg(insights.value?.minWeightKg) },
  { label: t('insights.maximum'), value: formatNullableKg(insights.value?.maxWeightKg) },
  { label: t('insights.latestDate'), value: insights.value?.latestMeasuredAt ? formatDate(insights.value.latestMeasuredAt) : t('home.noData') },
])

const paceModes = computed(() => [
  { key: 'loss', label: t('insights.paceLossMode') },
  { key: 'gain', label: t('insights.paceGainMode') },
])

const sortedEntries = computed(() =>
  [...entries.value].sort((a, b) => new Date(a.measuredAt) - new Date(b.measuredAt)),
)

const latestEntry = computed(() => sortedEntries.value.at(-1) ?? null)

const comparisonEntry = computed(() => {
  if (!latestEntry.value) return null

  const latestDate = new Date(latestEntry.value.measuredAt)
  const targetDate = new Date(latestDate)
  targetDate.setDate(latestDate.getDate() - 7)

  return sortedEntries.value
    .filter((entry) => new Date(entry.measuredAt) < latestDate)
    .reduce((closest, entry) => {
      const distance = Math.abs(new Date(entry.measuredAt) - targetDate)
      if (!closest || distance < closest.distance) {
        return { entry, distance }
      }

      return closest
    }, null)?.entry ?? null
})

const tempoCheck = computed(() => {
  if (!latestEntry.value || !comparisonEntry.value) return null

  const previousWeight = Number(comparisonEntry.value.weightKg)
  const currentWeight = Number(latestEntry.value.weightKg)
  if (!previousWeight) return null

  const changeKg = currentWeight - previousWeight
  const changePercent = (changeKg / previousWeight) * 100

  return {
    previousWeight,
    currentWeight,
    changeKg,
    changePercent,
    previousMeasuredAt: comparisonEntry.value.measuredAt,
    currentMeasuredAt: latestEntry.value.measuredAt,
  }
})

const paceStatus = computed(() => {
  if (!tempoCheck.value) {
    return {
      label: '',
      body: '',
      toneClass: 'border-slate-200 bg-slate-50 text-slate-700',
    }
  }

  const percent = tempoCheck.value.changePercent

  if (paceMode.value === 'loss') {
    if (percent < -1) {
      return buildPaceStatus('danger', 'paceLossFastStatus', 'paceLossFastBody')
    }

    if (percent <= 0) {
      return buildPaceStatus('success', 'paceLossGoodStatus', 'paceLossGoodBody')
    }

    return buildPaceStatus('warning', 'paceLossNoLossStatus', 'paceLossNoLossBody')
  }

  if (percent > 0.5) {
    return buildPaceStatus('danger', 'paceGainFastStatus', 'paceGainFastBody')
  }

  if (percent >= 0.1) {
    return buildPaceStatus('success', 'paceGainGoodStatus', 'paceGainGoodBody')
  }

  if (percent > 0) {
    return buildPaceStatus('warning', 'paceGainLowStatus', 'paceGainLowBody')
  }

  return buildPaceStatus('warning', 'paceGainNoGainStatus', 'paceGainNoGainBody')
})

const paceComparisonText = computed(() => {
  if (!tempoCheck.value) return ''

  return t('insights.paceComparison', {
    previousWeight: formatCompactKg(tempoCheck.value.previousWeight),
    currentWeight: formatCompactKg(tempoCheck.value.currentWeight),
    percent: formatSignedPercent(tempoCheck.value.changePercent),
  })
})

const lastSevenDays = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)

  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(today)
    date.setDate(today.getDate() - (6 - index))
    return date
  })
})

const latestEntryByDay = computed(() => {
  const result = new Map()

  for (const entry of entries.value) {
    const measuredAt = new Date(entry.measuredAt)
    const key = toDateKey(measuredAt)
    const current = result.get(key)

    if (!current || measuredAt > new Date(current.measuredAt)) {
      result.set(key, entry)
    }
  }

  return result
})

const chartValues = computed(() =>
  lastSevenDays.value
    .map((date) => latestEntryByDay.value.get(toDateKey(date))?.weightKg)
    .filter((value) => value != null)
    .map(Number),
)

const chartHasData = computed(() => chartValues.value.length > 0)

const firstChartValue = computed(() =>
  chartPointsWithoutScale.value.find((point) => point.hasValue),
)

const chartPointsWithoutScale = computed(() =>
  lastSevenDays.value.map((date, index) => {
    const entry = latestEntryByDay.value.get(toDateKey(date))
    const value = entry?.weightKg == null ? null : Number(entry.weightKg)

    return {
      key: toDateKey(date),
      label: formatDayLabel(date),
      index,
      value,
      hasValue: value != null,
    }
  }),
)

const guideSeries = computed(() => {
  const start = firstChartValue.value
  if (!start) return []

  const remainingSteps = Math.max(1, 6 - start.index)
  const base = start.value
  const guides = []

  if (showLossGuide.value) {
    guides.push({
      key: 'loss',
      color: '#dc2626',
      points: buildGuidePoints(start.index, base, -0.01, remainingSteps),
    })
  }

  if (showGainGuide.value) {
    guides.push({
      key: 'gain',
      color: '#2563eb',
      points: buildGuidePoints(start.index, base, 0.0025, remainingSteps),
    })
  }

  return guides
})

const selectedGuideValues = computed(() =>
  guideSeries.value.flatMap((guide) => guide.points.map((point) => point.value)),
)

const chartScale = computed(() => {
  if (!chartHasData.value) {
    return { min: 0, max: 1 }
  }

  const visibleValues = [...chartValues.value, ...selectedGuideValues.value]
  const minValue = Math.min(...visibleValues)
  const maxValue = Math.max(...visibleValues)

  return {
    min: minValue - 0.5,
    max: maxValue + 0.5,
  }
})

const chartPoints = computed(() => {
  const width = chartBounds.right - chartBounds.left
  const height = chartBounds.bottom - chartBounds.top
  const step = width / 6

  return lastSevenDays.value.map((date, index) => {
    const entry = latestEntryByDay.value.get(toDateKey(date))
    const value = entry?.weightKg == null ? null : Number(entry.weightKg)
    const ratio = value == null ? null : (value - chartScale.value.min) / (chartScale.value.max - chartScale.value.min)

    return {
      key: toDateKey(date),
      label: formatDayLabel(date),
      value,
      measuredAt: entry?.measuredAt ?? '',
      hasValue: value != null,
      x: chartBounds.left + index * step,
      y: ratio == null ? chartBounds.bottom : chartBounds.bottom - ratio * height,
    }
  })
})

const selectedChartDay = computed(() =>
  chartPoints.value.find((point) => point.key === selectedChartPointKey.value) ?? null,
)

const selectedGuideDetails = computed(() => {
  if (!selectedChartDay.value) return []

  return activeGuideLines.value
    .map((guide) => {
      const point = guide.points.find((nextPoint) => nextPoint.dayKey === selectedChartDay.value.key)
      if (!point) return null

      return {
        key: guide.key,
        label: guide.label,
        color: guide.color,
        value: point.value,
      }
    })
    .filter(Boolean)
})

const activeGuideLines = computed(() =>
  guideSeries.value.map((guide) => ({
    ...guide,
    label: guide.key === 'loss' ? t('insights.lossGuideLabel') : t('insights.gainGuideLabel'),
    points: guide.points.map((point) => ({
      ...point,
      dayKey: toDateKey(lastSevenDays.value[point.index]),
      x: chartX(point.index),
      y: chartY(point.value),
    })),
    path: pointsToPath(
      guide.points.map((point) => ({
        x: chartX(point.index),
        y: chartY(point.value),
      })),
    ),
  })),
)

const guideControls = computed(() => [
  {
    key: 'loss',
    label: t('insights.lossGuideLabel'),
    enabled: showLossGuide.value,
    dotClass: 'bg-red-600',
    activeClass: 'border-red-100 bg-red-50 text-red-800',
  },
  {
    key: 'gain',
    label: t('insights.gainGuideLabel'),
    enabled: showGainGuide.value,
    dotClass: 'bg-blue-600',
    activeClass: 'border-blue-100 bg-blue-50 text-blue-800',
  },
])

const chartLineSegments = computed(() => {
  const segments = []
  let current = []

  for (const point of chartPoints.value) {
    if (!point.hasValue) {
      if (current.length > 1) segments.push(pointsToPath(current))
      current = []
      continue
    }

    current.push(point)
  }

  if (current.length > 1) segments.push(pointsToPath(current))
  return segments
})

const chartTicks = computed(() => {
  const start = Math.ceil(chartScale.value.min)
  const end = Math.floor(chartScale.value.max)
  const height = chartBounds.bottom - chartBounds.top

  if (start > end) {
    const middle = Math.round((chartScale.value.max + chartScale.value.min) / 2)
    return [{
      value: middle,
      y: chartBounds.bottom - ((middle - chartScale.value.min) / (chartScale.value.max - chartScale.value.min)) * height,
    }]
  }

  return Array.from({ length: end - start + 1 }, (_, index) => start + index).map((value) => ({
    value,
    y: chartBounds.bottom - ((value - chartScale.value.min) / (chartScale.value.max - chartScale.value.min)) * height,
  }))
})

const chartRangeLabel = computed(() => {
  const values = chartValues.value
  return `${formatCompactKg(Math.min(...values))} - ${formatCompactKg(Math.max(...values))}`
})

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

const formatKg = (value) => `${Number(value).toFixed(2)} kg`
const formatCompactKg = (value) => `${Number(value).toFixed(1)} kg`
const formatSignedPercent = (value) => {
  const number = Number(value)
  return `${number > 0 ? '+' : ''}${number.toFixed(1)}%`
}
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
    year: 'numeric',
  }).format(new Date(value))

const formatDateTime = (value) =>
  new Intl.DateTimeFormat(locale.value, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))

const formatDayLabel = (date) =>
  new Intl.DateTimeFormat(locale.value, {
    weekday: 'short',
  }).format(date)

const toDateKey = (date) =>
  `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`

const pointsToPath = (points) =>
  points.map((point, index) => `${index === 0 ? 'M' : 'L'} ${point.x} ${point.y}`).join(' ')

const chartX = (index) => {
  const width = chartBounds.right - chartBounds.left
  return chartBounds.left + index * (width / 6)
}

const chartY = (value) => {
  const height = chartBounds.bottom - chartBounds.top
  const ratio = (value - chartScale.value.min) / (chartScale.value.max - chartScale.value.min)
  return chartBounds.bottom - ratio * height
}

const buildGuidePoints = (startIndex, startValue, targetChange, remainingSteps) =>
  Array.from({ length: 7 - startIndex }, (_, offset) => {
    const progress = offset / remainingSteps
    return {
      index: startIndex + offset,
      value: startValue * (1 + targetChange * progress),
    }
  })

const buildPaceStatus = (tone, labelKey, bodyKey) => {
  const toneClasses = {
    success: 'border-emerald-100 bg-emerald-50 text-emerald-900',
    warning: 'border-amber-100 bg-amber-50 text-amber-900',
    danger: 'border-rose-100 bg-rose-50 text-rose-900',
  }

  return {
    label: t(`insights.${labelKey}`),
    body: t(`insights.${bodyKey}`),
    toneClass: toneClasses[tone],
  }
}

const toggleGuide = (key) => {
  if (key === 'loss') {
    showLossGuide.value = !showLossGuide.value
    return
  }

  if (key === 'gain') {
    showGainGuide.value = !showGainGuide.value
  }
}

const selectChartDay = (key) => {
  selectedChartPointKey.value = selectedChartPointKey.value === key ? '' : key
}

onMounted(loadInsights)
</script>

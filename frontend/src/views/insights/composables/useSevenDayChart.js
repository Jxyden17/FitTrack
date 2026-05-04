import { computed, ref } from 'vue'
import { formatCompactKg, formatDayLabel, pointsToPath, toDateKey } from '../utils/formatters'

const chartBounds = {
  left: 48,
  right: 344,
  top: 20,
  bottom: 178,
}

export const useSevenDayChart = (entries, t, locale) => {
  const showLossGuide = ref(false)
  const showGainGuide = ref(false)
  const selectedChartPointKey = ref('')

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

  const chartPointsWithoutScale = computed(() =>
    lastSevenDays.value.map((date, index) => {
      const entry = latestEntryByDay.value.get(toDateKey(date))
      const value = entry?.weightKg == null ? null : Number(entry.weightKg)

      return {
        key: toDateKey(date),
        label: formatDayLabel(date, locale.value),
        index,
        value,
        hasValue: value != null,
      }
    }),
  )

  const firstChartValue = computed(() =>
    chartPointsWithoutScale.value.find((point) => point.hasValue),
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
        label: formatDayLabel(date, locale.value),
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

  const activeGuideLines = computed(() =>
    guideSeries.value.map((guide) => ({
      ...guide,
      label: guide.key === 'loss' ? t('insights.lossGuideLabel') : t('insights.gainGuideLabel'),
      points: guide.points.map((point) => ({
        ...point,
        dayKey: toDateKey(lastSevenDays.value[point.index]),
        x: chartX(point.index),
        y: chartY(point.value, chartScale.value),
      })),
      path: pointsToPath(
        guide.points.map((point) => ({
          x: chartX(point.index),
          y: chartY(point.value, chartScale.value),
        })),
      ),
    })),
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

  return {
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
  }
}

const chartX = (index) => {
  const width = chartBounds.right - chartBounds.left
  return chartBounds.left + index * (width / 6)
}

const chartY = (value, scale) => {
  const height = chartBounds.bottom - chartBounds.top
  const ratio = (value - scale.min) / (scale.max - scale.min)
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

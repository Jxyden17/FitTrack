import { computed } from 'vue'

export const useMeasurementTiming = (sortedEntries, t) => {
  const recentEntriesForMeasurementCheck = computed(() =>
    [...sortedEntries.value].reverse().slice(0, 14),
  )

  const measurementCheck = computed(() => {
    const recentEntries = recentEntriesForMeasurementCheck.value

    if (!recentEntries.length) {
      return {
        status: t('insights.measurementEmptyStatus'),
        body: t('insights.measurementEmptyBody'),
        badgeClass: 'border-slate-200 bg-slate-50 text-slate-700',
        usualPeriod: t('home.noData'),
        latestPeriod: t('home.noData'),
        count: 0,
      }
    }

    const periodCounts = recentEntries.reduce((counts, entry) => {
      const period = getMeasurementPeriod(entry.measuredAt)
      counts[period] = (counts[period] ?? 0) + 1
      return counts
    }, {})
    const [dominantPeriod, dominantCount] = Object.entries(periodCounts)
      .sort((a, b) => b[1] - a[1])[0]
    const latestPeriod = getMeasurementPeriod(recentEntries[0].measuredAt)
    const dominantShare = dominantCount / recentEntries.length
    const isConsistent = dominantShare >= 0.7

    if (isConsistent && latestPeriod === dominantPeriod) {
      return {
        status: t('insights.measurementConsistentStatus'),
        body: t('insights.measurementConsistentBody', { period: periodLabel(t, dominantPeriod) }),
        badgeClass: 'border-emerald-100 bg-emerald-50 text-emerald-800',
        usualPeriod: periodLabel(t, dominantPeriod),
        latestPeriod: periodLabel(t, latestPeriod),
        count: recentEntries.length,
      }
    }

    if (isConsistent && latestPeriod !== dominantPeriod) {
      return {
        status: t('insights.measurementShiftedStatus'),
        body: t('insights.measurementShiftedBody', {
          usualPeriod: periodLabel(t, dominantPeriod),
          latestPeriod: periodLabel(t, latestPeriod),
        }),
        badgeClass: 'border-amber-100 bg-amber-50 text-amber-900',
        usualPeriod: periodLabel(t, dominantPeriod),
        latestPeriod: periodLabel(t, latestPeriod),
        count: recentEntries.length,
      }
    }

    return {
      status: t('insights.measurementMixedStatus'),
      body: t('insights.measurementMixedBody'),
      badgeClass: 'border-amber-100 bg-amber-50 text-amber-900',
      usualPeriod: t('insights.measurementMixedPeriod'),
      latestPeriod: periodLabel(t, latestPeriod),
      count: recentEntries.length,
    }
  })

  return {
    measurementCheck,
  }
}

const getMeasurementPeriod = (value) => {
  const hour = new Date(value).getHours()

  if (hour >= 4 && hour < 11) return 'morning'
  if (hour >= 11 && hour < 17) return 'afternoon'
  if (hour >= 17 && hour < 23) return 'evening'
  return 'night'
}

const periodLabel = (t, period) => t(`insights.measurementPeriods.${period}`)

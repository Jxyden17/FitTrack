import { computed, ref } from 'vue'
import { formatCompactKg, formatSignedPercent } from '../utils/formatters'

export const usePaceCheck = (sortedEntries, t) => {
  const paceMode = ref('loss')

  const paceModes = computed(() => [
    { key: 'loss', label: t('insights.paceLossMode') },
    { key: 'gain', label: t('insights.paceGainMode') },
  ])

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
        return buildPaceStatus(t, 'danger', 'paceLossFastStatus', 'paceLossFastBody')
      }

      if (percent <= 0) {
        return buildPaceStatus(t, 'success', 'paceLossGoodStatus', 'paceLossGoodBody')
      }

      return buildPaceStatus(t, 'warning', 'paceLossNoLossStatus', 'paceLossNoLossBody')
    }

    if (percent > 0.5) {
      return buildPaceStatus(t, 'danger', 'paceGainFastStatus', 'paceGainFastBody')
    }

    if (percent >= 0.1) {
      return buildPaceStatus(t, 'success', 'paceGainGoodStatus', 'paceGainGoodBody')
    }

    if (percent > 0) {
      return buildPaceStatus(t, 'warning', 'paceGainLowStatus', 'paceGainLowBody')
    }

    return buildPaceStatus(t, 'warning', 'paceGainNoGainStatus', 'paceGainNoGainBody')
  })

  const paceComparisonText = computed(() => {
    if (!tempoCheck.value) return ''

    return t('insights.paceComparison', {
      previousWeight: formatCompactKg(tempoCheck.value.previousWeight),
      currentWeight: formatCompactKg(tempoCheck.value.currentWeight),
      percent: formatSignedPercent(tempoCheck.value.changePercent),
    })
  })

  return {
    paceMode,
    paceModes,
    tempoCheck,
    paceStatus,
    paceComparisonText,
  }
}

const buildPaceStatus = (t, tone, labelKey, bodyKey) => {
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

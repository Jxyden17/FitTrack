<template>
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
            @change="$emit('toggle-guide', guide.key)"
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
            @click="$emit('select-day', point.dayKey)"
            @keydown.enter.prevent="$emit('select-day', point.dayKey)"
            @keydown.space.prevent="$emit('select-day', point.dayKey)"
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
          @click="$emit('select-day', point.key)"
          @keydown.enter.prevent="$emit('select-day', point.key)"
          @keydown.space.prevent="$emit('select-day', point.key)"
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
</template>

<script setup>
defineProps({
  chartHasData: Boolean,
  chartRangeLabel: {
    type: String,
    default: '',
  },
  guideControls: {
    type: Array,
    default: () => [],
  },
  chartTicks: {
    type: Array,
    default: () => [],
  },
  activeGuideLines: {
    type: Array,
    default: () => [],
  },
  chartLineSegments: {
    type: Array,
    default: () => [],
  },
  chartPoints: {
    type: Array,
    default: () => [],
  },
  selectedChartDay: {
    type: Object,
    default: null,
  },
  selectedGuideDetails: {
    type: Array,
    default: () => [],
  },
  formatKg: {
    type: Function,
    required: true,
  },
  formatCompactKg: {
    type: Function,
    required: true,
  },
  formatDateTime: {
    type: Function,
    required: true,
  },
})

defineEmits(['toggle-guide', 'select-day'])
</script>

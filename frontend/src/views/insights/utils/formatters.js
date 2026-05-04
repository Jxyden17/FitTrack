export const formatKg = (value) => `${Number(value).toFixed(2)} kg`

export const formatCompactKg = (value) => `${Number(value).toFixed(1)} kg`

export const formatSignedPercent = (value) => {
  const number = Number(value)
  return `${number > 0 ? '+' : ''}${number.toFixed(1)}%`
}

export const formatNullableKg = (value, fallback) =>
  value == null ? fallback : formatKg(value)

export const formatSignedKg = (value, fallback) => {
  if (value == null) return fallback

  const number = Number(value)
  return `${number > 0 ? '+' : ''}${number.toFixed(2)} kg`
}

export const formatDate = (value, locale) =>
  new Intl.DateTimeFormat(locale, {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(value))

export const formatDateTime = (value, locale) =>
  new Intl.DateTimeFormat(locale, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(value))

export const formatDayLabel = (date, locale) =>
  new Intl.DateTimeFormat(locale, {
    weekday: 'short',
  }).format(date)

export const toDateKey = (date) =>
  `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`

export const pointsToPath = (points) =>
  points.map((point, index) => `${index === 0 ? 'M' : 'L'} ${point.x} ${point.y}`).join(' ')

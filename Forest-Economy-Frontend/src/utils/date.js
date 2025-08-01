/**
 * 将 ISO 日期字符串格式化为 'YYYY-MM-DD HH:mm'
 * @param {string} isoString - ISO 格式的日期字符串
 * @returns {string} 格式化后的日期字符串
 */
export function formatDateTime(isoString) {
  if (!isoString) return ''
  const date = new Date(isoString)

  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}`
}

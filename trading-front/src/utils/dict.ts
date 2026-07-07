import type { DictItem } from '@/types'

export function getDictLabel(code: string, dict: DictItem[]): string {
  const item = dict.find(d => d.code === code)
  return item ? item.name : code
}

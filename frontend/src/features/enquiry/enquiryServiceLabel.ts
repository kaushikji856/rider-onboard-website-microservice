import type { TFunction } from 'i18next'
import { serviceCategories } from '../../content/siteContent.ts'

type ServiceItem = {
  title: string
  text: string
}

export function enquiryServiceLabel(
  categorySlug: string,
  itemSlug: string,
  t: TFunction,
): string {
  const category = serviceCategories.find((entry) => entry.slug === categorySlug)
  if (!category) {
    return itemSlug
  }
  const items = t(category.itemsKey, { returnObjects: true }) as ServiceItem[]
  const index = category.items.findIndex((entry) => entry.slug === itemSlug)
  const title = index >= 0 ? items[index]?.title : undefined
  return title ? `${t(category.titleKey)} · ${title}` : t(category.titleKey)
}

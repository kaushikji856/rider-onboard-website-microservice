import type { TFunction } from 'i18next'
import { contactDetails, serviceActionPath, serviceCategories } from '../../content/siteContent.ts'

export type AssistantAction = {
  label: string
  to: string
}

export type AssistantReply = {
  text: string
  actions: AssistantAction[]
}

type ServiceItem = {
  title: string
  text: string
}

type FaqItem = {
  question: string
  answer: string
}

type Topic = {
  id: string
  keywords: string[]
  reply: (t: TFunction) => AssistantReply
}

function normalize(value: string) {
  return value
    .toLowerCase()
    .replace(/[^\p{L}\p{N}\s]/gu, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function includesKeyword(query: string, keyword: string) {
  const normalizedKeyword = normalize(keyword)
  if (!normalizedKeyword) {
    return false
  }
  if (normalizedKeyword.includes(' ') || normalizedKeyword.length > 3) {
    return query.includes(normalizedKeyword)
  }
  return query.split(' ').includes(normalizedKeyword)
}

function scoreTopic(query: string, topic: Topic) {
  return topic.keywords.reduce(
    (score, keyword) => (includesKeyword(query, keyword) ? score + Math.max(2, normalize(keyword).length) : score),
    0,
  )
}

function action(t: TFunction, key: string, to: string): AssistantAction {
  return { label: t(`assistant.actions.${key}`), to }
}

function serviceItems(t: TFunction, itemsKey: string) {
  return t(itemsKey, { returnObjects: true }) as ServiceItem[]
}

function buildTopics(): Topic[] {
  const serviceTopics: Topic[] = serviceCategories.flatMap((category) => {
    const categoryTopic: Topic = {
      id: `service-${category.slug}`,
      keywords: [
        category.slug,
        category.slug === 'delivery' ? 'delivery services' : '',
        category.slug === 'environmental' ? 'environmental services' : '',
        category.slug === 'pro' ? 'pro services' : '',
        category.slug === 'delivery' ? 'خدمات التوصيل' : '',
        category.slug === 'environmental' ? 'الخدمات البيئية' : '',
        category.slug === 'pro' ? 'العلاقات العامة' : '',
      ].filter(Boolean),
      reply: (t) => {
        const items = serviceItems(t, category.itemsKey)
        return {
          text: t('assistant.serviceCategory', {
            title: t(category.titleKey),
            text: t(category.textKey),
            items: items.map((item) => item.title).join(', '),
          }),
          actions: [
            action(t, 'services', `/services/${category.slug}`),
            action(t, 'enquire', `/services/${category.slug}`),
          ],
        }
      },
    }

    const itemTopics = category.items.map((item, index) => ({
      id: `service-${category.slug}-${item.slug}`,
      keywords: [
        item.slug.replace(/-/g, ' '),
        item.slug,
        ...(category.slug === 'delivery' && item.slug === 'fleet-management'
          ? ['fleet', 'fleet management', 'أسطول']
          : []),
        ...(item.slug === 'driver-supply' ? ['driver supply', 'hire drivers', 'سائقين'] : []),
        ...(item.slug === 'last-mile' ? ['last mile', 'last-mile', 'الميل الأخير'] : []),
        ...(item.slug === 'b2b-supply' ? ['b2b', 'business supply', 'توريد'] : []),
        ...(item.slug === 'waste-permits' ? ['waste permit', 'waste permits', 'تصريح نفايات', 'تصاريح'] : []),
        ...(item.slug === 'environmental-approvals' ? ['environmental approval', 'approvals', 'موافقات'] : []),
        ...(item.slug === 'waste-management' ? ['waste management', 'إدارة النفايات'] : []),
        ...(item.slug === 'compliance-assistance' ? ['compliance', 'امتثال'] : []),
        ...(item.slug === 'visa-services' ? ['visa', 'visas', 'تأشيرة', 'تأشيرات'] : []),
        ...(item.slug === 'qid-services' ? ['qid', 'qatar id', 'البطاقة الشخصية'] : []),
        ...(item.slug === 'cr-renewal' ? ['cr renewal', 'commercial registration', 'السجل التجاري'] : []),
        ...(item.slug === 'labour-approvals' ? ['labour', 'labor approval', 'موافقات العمل'] : []),
        ...(item.slug === 'trade-licence' ? ['trade licence', 'trade license', 'الرخصة التجارية'] : []),
        ...(item.slug === 'documentation' ? ['documentation', 'مستندات'] : []),
      ],
      reply: (t: TFunction) => {
        const items = serviceItems(t, category.itemsKey)
        const current = items[index]
        const applyPath = 'applyPath' in item ? item.applyPath : undefined
        return {
          text: t('assistant.serviceItem', {
            title: current?.title ?? item.slug,
            text: current?.text ?? t(category.textKey),
          }),
          actions: [
            {
              label: applyPath ? t('assistant.actions.apply') : t('assistant.actions.enquire'),
              to: serviceActionPath(category.slug, item.slug, applyPath),
            },
            action(t, 'services', `/services/${category.slug}`),
          ],
        }
      },
    }))

    return [categoryTopic, ...itemTopics]
  })

  return [
    {
      id: 'help',
      keywords: ['help', 'what can you', 'assist', 'مساعدة', 'ماذا يمكنك'],
      reply: (t) => ({
        text: t('assistant.help'),
        actions: [action(t, 'services', '/services'), action(t, 'apply', '/apply'), action(t, 'contact', '/contact')],
      }),
    },
    {
      id: 'greeting',
      keywords: ['hello', 'hi', 'hey', 'good morning', 'مرحبا', 'السلام'],
      reply: (t) => ({
        text: t('assistant.welcome'),
        actions: [action(t, 'services', '/services'), action(t, 'careers', '/careers')],
      }),
    },
    {
      id: 'home',
      keywords: ['home', 'homepage', 'main page', 'الرئيسية'],
      reply: (t) => ({
        text: t('assistant.home'),
        actions: [action(t, 'home', '/')],
      }),
    },
    {
      id: 'about',
      keywords: ['about', 'company', 'octafleets', 'tagline', 'who are you', 'من نحن', 'الشركة'],
      reply: (t) => ({
        text: t('assistant.about', { intro: t('about.intro'), focus: t('about.focusText') }),
        actions: [action(t, 'about', '/about'), action(t, 'services', '/services')],
      }),
    },
    {
      id: 'services',
      keywords: ['service', 'services', 'offer', 'what do you do', 'خدمات', 'تقدمون', 'ماذا تقدم'],
      reply: (t) => ({
        text: t('assistant.servicesIntro', { intro: t('services.intro') }),
        actions: [
          action(t, 'services', '/services'),
          { label: t('nav.deliveryServices'), to: '/services/delivery' },
          { label: t('nav.environmentalServices'), to: '/services/environmental' },
          { label: t('nav.proServices'), to: '/services/pro' },
        ],
      }),
    },
    ...serviceTopics,
    {
      id: 'partners',
      keywords: ['partner', 'partners', 'partnership', 'collaborate', 'شركاء', 'شراكة'],
      reply: (t) => {
        const items = t('partners.items', { returnObjects: true }) as Array<{ title: string; text: string }>
        return {
          text: t('assistant.partners', {
            intro: t('partners.intro'),
            work: t('partners.workText'),
            items: items.map((item) => item.title).join(', '),
          }),
          actions: [action(t, 'partners', '/partners'), action(t, 'contact', '/contact')],
        }
      },
    },
    {
      id: 'careers',
      keywords: ['career', 'careers', 'job', 'jobs', 'vacancy', 'vacancies', 'driver job', 'وظائف', 'وظيفة', 'سائق'],
      reply: (t) => ({
        text: t('assistant.careers', { intro: t('careers.intro') }),
        actions: [
          action(t, 'careers', '/careers'),
          action(t, 'requirements', '/careers/requirements'),
          action(t, 'apply', '/apply'),
        ],
      }),
    },
    {
      id: 'requirements',
      keywords: ['requirement', 'requirements', 'eligible', 'eligibility', 'licence', 'license', '18', 'متطلبات', 'رخصة'],
      reply: (t) => {
        const items = t('requirements.items', { returnObjects: true }) as string[]
        return {
          text: t('assistant.requirements', { items: items.join(' ') }),
          actions: [action(t, 'requirements', '/careers/requirements'), action(t, 'apply', '/apply')],
        }
      },
    },
    {
      id: 'apply',
      keywords: ['apply', 'application', 'join', 'recruit', 'تقديم', 'أتقدم', 'طلب توظيف'],
      reply: (t) => ({
        text: t('assistant.apply', { intro: t('apply.intro') }),
        actions: [action(t, 'apply', '/apply'), action(t, 'requirements', '/careers/requirements')],
      }),
    },
    {
      id: 'documents',
      keywords: ['cv', 'resume', 'document', 'documents', 'pdf', 'excel', 'upload', 'سيرة', 'مستند', 'رفع'],
      reply: (t) => ({
        text: `${t('careers.uploadCv.howText')} ${t('assistant.documents')}`,
        actions: [action(t, 'apply', '/apply')],
      }),
    },
    {
      id: 'otp',
      keywords: ['otp', 'verify', 'verification', 'mobile', 'sms', 'رمز', 'تحقق', 'جوال'],
      reply: (t) => ({
        text: t('assistant.otp'),
        actions: [action(t, 'apply', '/apply'), action(t, 'services', '/services')],
      }),
    },
    {
      id: 'enquiry',
      keywords: ['enquire', 'enquiry', 'inquiry', 'quote', 'استفسار', 'استفسر'],
      reply: (t) => ({
        text: t('assistant.enquiry'),
        actions: [action(t, 'services', '/services'), action(t, 'contact', '/contact')],
      }),
    },
    {
      id: 'contact',
      keywords: ['contact', 'email', 'phone', 'hours', 'office', 'address', 'تواصل', 'بريد', 'هاتف', 'مكتب'],
      reply: (t) => ({
        text: t('assistant.contact', {
          email: contactDetails.email,
          phone: contactDetails.phone,
          hours: t('contact.hoursValue'),
          office: t('contact.officeValue'),
        }),
        actions: [action(t, 'contact', '/contact')],
      }),
    },
    {
      id: 'language',
      keywords: ['language', 'arabic', 'english', 'العربية', 'لغة'],
      reply: (t) => ({
        text: t('assistant.language'),
        actions: [action(t, 'home', '/')],
      }),
    },
  ]
}

const TOPICS = buildTopics()

function faqReply(query: string, t: TFunction): AssistantReply | null {
  const faqs = t('faq.items', { returnObjects: true }) as FaqItem[]
  const match = faqs.find((item) => {
    const question = normalize(item.question)
    return question.length > 0 && (query.includes(question) || question.split(' ').filter((word) => word.length > 3).every((word) => query.includes(word)))
  })

  if (!match) {
    const keywordFaq = [
      { keys: ['vehicle', 'bike', 'scooter', 'motorcycle', 'مركبة', 'دراجة'], index: 0 },
      { keys: ['how soon', 'start date', 'review', 'متى أبدأ', 'مراجعة'], index: 1 },
      { keys: ['part time', 'part-time', 'full time', 'دوام'], index: 2 },
      { keys: ['what does the recruitment', 'background check', 'ماذا يتحقق'], index: 3 },
      { keys: ['joining fee', 'fee', 'pay to apply', 'رسوم'], index: 4 },
    ].find((entry) => entry.keys.some((key) => includesKeyword(query, key)))

    if (!keywordFaq || !faqs[keywordFaq.index]) {
      return null
    }

    return {
      text: faqs[keywordFaq.index].answer,
      actions: [action(t, 'apply', '/apply'), action(t, 'careers', '/careers')],
    }
  }

  return {
    text: match.answer,
    actions: [action(t, 'apply', '/apply'), action(t, 'careers', '/careers')],
  }
}

export function answerAssistant(question: string, t: TFunction): AssistantReply {
  const query = normalize(question)
  if (!query) {
    return {
      text: t('assistant.help'),
      actions: [action(t, 'services', '/services'), action(t, 'contact', '/contact')],
    }
  }

  const faq = faqReply(query, t)
  const ranked = TOPICS.map((topic) => ({ topic, score: scoreTopic(query, topic) }))
    .filter((entry) => entry.score > 0)
    .sort((left, right) => right.score - left.score)

  const wantsDocuments = ['cv', 'resume', 'pdf', 'excel', 'upload', 'document', 'documents', 'سيرة', 'مستند', 'رفع']
    .some((keyword) => includesKeyword(query, keyword))
  if (wantsDocuments) {
    const documentsTopic = TOPICS.find((topic) => topic.id === 'documents')
    if (documentsTopic) {
      return documentsTopic.reply(t)
    }
  }

  const matchedServiceItems = ranked.filter((entry) => entry.topic.id.split('-').length > 2)
  if (matchedServiceItems.length > 1) {
    const servicesTopic = TOPICS.find((topic) => topic.id === 'services')
    if (servicesTopic) {
      return servicesTopic.reply(t)
    }
  }

  if (faq && (ranked[0]?.score ?? 0) < 12) {
    return faq
  }

  if (ranked[0]) {
    return ranked[0].topic.reply(t)
  }

  if (faq) {
    return faq
  }

  return {
    text: t('assistant.fallback'),
    actions: [action(t, 'services', '/services'), action(t, 'partners', '/partners'), action(t, 'contact', '/contact')],
  }
}

export const assistantSuggestionKeys = [
  'assistant.suggestions.services',
  'assistant.suggestions.apply',
  'assistant.suggestions.partners',
  'assistant.suggestions.enquire',
  'assistant.suggestions.contact',
] as const

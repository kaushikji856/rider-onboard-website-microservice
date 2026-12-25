import { apiClient } from '../../shared/api/client.ts'
import type { ApplicationStatus } from './adminDashboardApi.ts'

export type AnalyticsGranularity = 'DAY' | 'WEEK' | 'MONTH' | 'YEAR'

export type AnalyticsQuery = {
  from?: string
  to?: string
  granularity?: AnalyticsGranularity
  status?: string
  adminId?: string
  applicationReference?: string
  page?: number
  size?: number
  lang?: string
}

export type MetricComparison = {
  current: number
  previous: number
  absoluteChange: number
  percentageChange: number | null
}

export type AnalyticsPeriod = {
  from: string
  to: string
  previousFrom: string
  previousTo: string
}

export type AnalyticsOverview = {
  period: AnalyticsPeriod
  totalApplications: number
  submittedInPeriod: number
  submitted: number
  underReview: number
  shortlisted: number
  approved: number
  rejected: number
  pending: number
  submittedInPeriodComparison: MetricComparison
  submittedComparison: MetricComparison
  underReviewComparison: MetricComparison
  shortlistedComparison: MetricComparison
  approvedComparison: MetricComparison
  rejectedComparison: MetricComparison
  pendingComparison: MetricComparison
}

export type TrendPoint = {
  bucketStart: string
  count: number
}

export type AnalyticsTrends = {
  period: AnalyticsPeriod
  granularity: AnalyticsGranularity
  current: TrendPoint[]
  previous: TrendPoint[]
  comparison: MetricComparison
}

export type FunnelStage = {
  stage: ApplicationStatus
  reachedCount: number
  conversionFromPreviousPercent: number | null
  dropOffFromPreviousPercent: number | null
}

export type AnalyticsFunnel = {
  period: AnalyticsPeriod
  stages: FunnelStage[]
  rejectedCount: number
  rejectionRatePercent: number
}

export type StatusCount = {
  status: ApplicationStatus
  count: number
  percentage: number
}

export type AnalyticsStatus = {
  period: AnalyticsPeriod
  currentStatusTotal: number
  currentDistribution: StatusCount[]
  historicalTransitionTotal: number
  historicalTransitions: StatusCount[]
}

export type DurationMetric = {
  sampleSize: number
  averageHours: number | null
  medianHours: number | null
}

export type AnalyticsProcessing = {
  period: AnalyticsPeriod
  submissionToFirstReview: DurationMetric
  submissionToShortlist: DurationMetric
  submissionToDecision: DurationMetric
  overallProcessing: DurationMetric
}

export type AdminPerformanceItem = {
  adminId: string
  adminName: string
  applicationsProcessed: number
  statusChanges: number
  applicationsReviewed: number
  averageDecisionHours: number | null
}

export type AdminPerformancePage = {
  period: AnalyticsPeriod
  content: AdminPerformanceItem[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export type AnalyticsAdministrator = {
  id: string
  fullName: string
}

export type AnalyticsApplicationItem = {
  applicationReference: string
  submittedAt: string
  currentStatus: ApplicationStatus
  firstReviewedAt: string | null
  shortlistedAt: string | null
  decidedAt: string | null
  hoursToDecision: number | null
}

export type AnalyticsApplicationPage = {
  period: AnalyticsPeriod
  content: AnalyticsApplicationItem[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export async function fetchAnalyticsOverview(query: AnalyticsQuery): Promise<AnalyticsOverview> {
  const response = await apiClient.get<AnalyticsOverview>('/api/v1/admin/analytics/overview', { params: query })
  return response.data
}

export async function fetchAnalyticsTrends(query: AnalyticsQuery): Promise<AnalyticsTrends> {
  const response = await apiClient.get<AnalyticsTrends>('/api/v1/admin/analytics/trends', { params: query })
  return response.data
}

export async function fetchAnalyticsFunnel(query: AnalyticsQuery): Promise<AnalyticsFunnel> {
  const response = await apiClient.get<AnalyticsFunnel>('/api/v1/admin/analytics/funnel', { params: query })
  return response.data
}

export async function fetchAnalyticsStatus(query: AnalyticsQuery): Promise<AnalyticsStatus> {
  const response = await apiClient.get<AnalyticsStatus>('/api/v1/admin/analytics/status', { params: query })
  return response.data
}

export async function fetchAnalyticsProcessing(query: AnalyticsQuery): Promise<AnalyticsProcessing> {
  const response = await apiClient.get<AnalyticsProcessing>('/api/v1/admin/analytics/processing', { params: query })
  return response.data
}

export async function fetchAdminPerformance(query: AnalyticsQuery): Promise<AdminPerformancePage> {
  const response = await apiClient.get<AdminPerformancePage>('/api/v1/admin/analytics/admin-performance', {
    params: query,
  })
  return response.data
}

export async function fetchAnalyticsAdministrators(): Promise<AnalyticsAdministrator[]> {
  const response = await apiClient.get<AnalyticsAdministrator[]>('/api/v1/admin/analytics/administrators')
  return response.data
}

export async function fetchAnalyticsApplications(query: AnalyticsQuery): Promise<AnalyticsApplicationPage> {
  const response = await apiClient.get<AnalyticsApplicationPage>('/api/v1/admin/analytics/applications', {
    params: query,
  })
  return response.data
}

export async function downloadAnalyticsExport(
  kind: 'excel' | 'pdf',
  query: AnalyticsQuery,
): Promise<void> {
  const response = await apiClient.get<Blob>(`/api/v1/admin/analytics/export/${kind}`, {
    params: query,
    responseType: 'blob',
  })
  const objectUrl = URL.createObjectURL(response.data)
  const link = document.createElement('a')
  link.href = objectUrl
  link.download = kind === 'excel' ? 'rider-recruitment-analytics.xlsx' : 'rider-recruitment-analytics.pdf'
  document.body.append(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(objectUrl)
}

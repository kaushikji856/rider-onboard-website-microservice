import { useTranslation } from 'react-i18next'
import { APPLICATION_STEPS, type ApplicationStepId } from '../types.ts'

type ProgressIndicatorProps = {
  currentStep: ApplicationStepId
}

export function ProgressIndicator({ currentStep }: ProgressIndicatorProps) {
  const { t } = useTranslation()
  const currentIndex = APPLICATION_STEPS.findIndex((step) => step.id === currentStep)

  return (
    <nav className="application-progress" aria-label={t('apply.progress')}>
      <ol>
        {APPLICATION_STEPS.map((step, index) => {
          const state =
            index < currentIndex ? 'complete' : index === currentIndex ? 'current' : 'upcoming'

          return (
            <li
              key={step.id}
              className={`is-${state}`}
              aria-current={state === 'current' ? 'step' : undefined}
            >
              <span>{index + 1}</span>
              {t(`apply.steps.${step.id}`)}
            </li>
          )
        })}
      </ol>
    </nav>
  )
}

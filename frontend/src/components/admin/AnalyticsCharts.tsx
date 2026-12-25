type Point = {
  label: string
  value: number
}

type SeriesChartProps = {
  title: string
  points: Point[]
  emptyLabel: string
}

type NamedValue = {
  label: string
  value: number
  hint?: string
}

export function TrendChart({ title, points, emptyLabel }: SeriesChartProps) {
  const max = Math.max(...points.map((point) => point.value), 0)
  return (
    <section className="admin-panel analytics-chart">
      <h2>{title}</h2>
      {points.length === 0 || max === 0 ? (
        <p>{emptyLabel}</p>
      ) : (
        <svg viewBox="0 0 640 220" role="img" aria-label={title}>
          {points.map((point, index) => {
            const width = 640 / points.length
            const barHeight = max === 0 ? 0 : (point.value / max) * 160
            const x = index * width + width * 0.2
            const y = 180 - barHeight
            return (
              <g key={point.label}>
                <rect x={x} y={y} width={width * 0.6} height={barHeight} rx="4" fill="#0b1f3a" />
                <text x={x + width * 0.3} y={198} textAnchor="middle" fontSize="10" fill="#5c6b7a">
                  {point.label.slice(5)}
                </text>
              </g>
            )
          })}
        </svg>
      )}
    </section>
  )
}

export function FunnelChart({
  title,
  stages,
  emptyLabel,
}: {
  title: string
  stages: NamedValue[]
  emptyLabel: string
}) {
  const max = Math.max(...stages.map((stage) => stage.value), 0)
  return (
    <section className="admin-panel analytics-chart">
      <h2>{title}</h2>
      {max === 0 ? (
        <p>{emptyLabel}</p>
      ) : (
        <div className="analytics-funnel">
          {stages.map((stage) => (
            <div key={stage.label} className="analytics-funnel-row">
              <span>{stage.label}</span>
              <div className="analytics-bar-track">
                <div
                  className="analytics-bar-fill"
                  style={{ width: `${Math.max((stage.value / max) * 100, stage.value > 0 ? 6 : 0)}%` }}
                />
              </div>
              <strong>{stage.value}</strong>
              {stage.hint ? <small>{stage.hint}</small> : null}
            </div>
          ))}
        </div>
      )}
    </section>
  )
}

export function StatusChart({
  title,
  items,
  emptyLabel,
}: {
  title: string
  items: NamedValue[]
  emptyLabel: string
}) {
  const total = items.reduce((sum, item) => sum + item.value, 0)
  return (
    <section className="admin-panel analytics-chart">
      <h2>{title}</h2>
      {total === 0 ? (
        <p>{emptyLabel}</p>
      ) : (
        <div className="analytics-status-list">
          {items.map((item) => (
            <div key={item.label} className="analytics-status-row">
              <span>{item.label}</span>
              <div className="analytics-bar-track">
                <div className="analytics-bar-fill is-orange" style={{ width: `${(item.value / total) * 100}%` }} />
              </div>
              <strong>
                {item.value} · {item.hint}
              </strong>
            </div>
          ))}
        </div>
      )}
    </section>
  )
}

export function ProcessingChart({
  title,
  items,
  emptyLabel,
}: {
  title: string
  items: NamedValue[]
  emptyLabel: string
}) {
  const max = Math.max(...items.map((item) => item.value), 0)
  return (
    <section className="admin-panel analytics-chart">
      <h2>{title}</h2>
      {max === 0 ? (
        <p>{emptyLabel}</p>
      ) : (
        <div className="analytics-status-list">
          {items.map((item) => (
            <div key={item.label} className="analytics-status-row">
              <span>{item.label}</span>
              <div className="analytics-bar-track">
                <div className="analytics-bar-fill" style={{ width: `${(item.value / max) * 100}%` }} />
              </div>
              <strong>{item.hint}</strong>
            </div>
          ))}
        </div>
      )}
    </section>
  )
}

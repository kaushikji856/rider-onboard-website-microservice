type SectionHeadingProps = {
  id: string
  eyebrow: string
  title: string
  text?: string
  align?: 'start' | 'center'
}

export function SectionHeading({
  id,
  eyebrow,
  title,
  text,
  align = 'start',
}: SectionHeadingProps) {
  return (
    <div className={`section-heading ${align === 'center' ? 'text-center mx-auto' : ''}`}>
      <p className="section-eyebrow">{eyebrow}</p>
      <h2 id={id}>{title}</h2>
      {text ? <p className="section-lead">{text}</p> : null}
    </div>
  )
}

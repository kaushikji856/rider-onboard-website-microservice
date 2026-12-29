type PageBannerProps = {
  eyebrow: string
  title: string
  text: string
}

export function PageBanner({ eyebrow, title, text }: PageBannerProps) {
  return (
    <section className="page-banner">
      <div className="container">
        <p className="section-eyebrow">{eyebrow}</p>
        <h1>{title}</h1>
        <p>{text}</p>
      </div>
    </section>
  )
}

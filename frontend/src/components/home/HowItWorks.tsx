import { HOW_IT_WORKS_STEPS } from '../../assets/constants/StringConstants'

export default function HowItWorks() {
  return (
    <section className="mt-7">
      <h2 className="font-display text-3xl text-[var(--color-forest)]">How Secret Santa works</h2>
      <ol className="mt-3 grid gap-4 md:grid-cols-3">
        {HOW_IT_WORKS_STEPS.map((step) => (
          <li
            key={step.id}
            className="rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] p-5"
          >
            <h3 className="text-xs font-semibold uppercase text-[var(--color-action)]">
              {step.id} {step.title}
            </h3>
            <p className="mt-3 text-[var(--color-sage)]">{step.description}</p>
          </li>
        ))}
      </ol>
    </section>
  )
}

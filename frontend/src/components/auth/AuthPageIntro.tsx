interface AuthPageIntroProps {
    eyebrow: string;
    title: string;
    description: string;
}

export default function AuthPageIntro ( {eyebrow, title, description,}: AuthPageIntroProps ) {
    return (
        <div className="space-y-3">
            <p className="text-xs font-bold uppercase tracking-[0.18em] text-[var(--color-action)]">
                {eyebrow}
            </p>
            <h2 className="font-display text-5xl leading-tight text-[var(--color-text-primary)]">
                {title}
            </h2>
            <p className="text-base leading-7 text-[var(--color-text-secondary)]">
                {description}
            </p>
        </div>
    );
}
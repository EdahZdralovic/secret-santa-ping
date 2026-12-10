import BrandLogo from "../ui/BrandLogo.tsx";

export default function AuthBrandPanel() {
    return (
        <section className="flex min-h-[700px] flex-col justify-between bg-[var(--color-forest)] px-8 py-8 text-[var(--color-cream)] sm:px-12 lg:min-h-screen lg:px-16 lg:py-12">
            <BrandLogo />
            <div className="mx-auto w-full max-w-[580px] py-12">
                <img src="/assets/gift_illustration.png" alt="Christmas gift illustration" className="mx-auto mb-10 h-56 w-full object-contain sm:h-72 lg:h-[320px]" />
                <p className="mb-4 text-xs font-bold uppercase tracking-[0.2em] text-[var(--color-sand)]">
                    The holiday exchange
                </p>
                <h1 className="font-display text-5xl leading-[1.05] tracking-tight sm:text-6xl">
                    Good gifts.<br />Better secrets.
                </h1>
                <p className="mt-5 max-w-lg text-base leading-7 text-[var(--color-cream)]">
                    Draw a name, find a gift, and keep the surprise until exchange day.
                </p>
            </div>
            <div className="border-t border-[var(--color-sage)] pt-5">
                <p className="text-xs font-semibold uppercase tracking-[0.2em] text-[var(--color-sand)]">
                    Holiday edition / 2026
                </p>
            </div>
        </section>
    );
}

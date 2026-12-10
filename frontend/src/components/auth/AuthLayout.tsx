import type { ReactNode } from "react";
import AuthBrandPanel from "./AuthBrandPanel";

interface AuthLayoutProps {
    children: ReactNode;
}

export default function AuthLayout({ children }: AuthLayoutProps) {
    return (
        <div className="grid min-h-screen grid-cols-1 bg-[var(--color-page)] lg:grid-cols-[46%_54%]">
            <AuthBrandPanel />
            <main className="flex min-h-[600px] items-center justify-center px-6 py-16 sm:px-10 lg:min-h-screen lg:px-16">
                <div className="w-full max-w-[462px]">
                    {children}
                </div>
            </main>
        </div>
    );
}
import type { ReactNode } from "react";

import Navbar from "./Navbar";
import Footer from './Footer.tsx'
import { MAIN_CONTAINER_CLASSES } from '../../assets/constants/TailwindConstants.ts'

interface MainLayoutProps {
  children: ReactNode;
  fullName?: string;
}

export default function MainLayout({ children, fullName }: MainLayoutProps) {
  return (
    <div className="flex min-h-screen flex-col bg-[var(--color-page)]">
      <Navbar fullName={fullName} />
      <main className={`${MAIN_CONTAINER_CLASSES} flex-1 py-9`}>
        {children}
      </main>
      <Footer />
    </div>
  );
}

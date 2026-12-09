export default function Footer() {
    return (
        <footer className="w-full border-t border-gray-200 bg-white">
            <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-3 px-6 py-5 sm:flex-row">
                
                <p className="text-sm font-semibold text-gray-800">
                    Secret Santa
                </p>
                
                <p className="text-xs text-gray-500">
                    © {new Date().getFullYear()} Secret Santa. All rights reserved.
                </p>
            
            </div>
        </footer>
    );
}

interface InputProps {
  label: string;
  type?: string;
  placeholder?: string;
  value: string;
  onChange: (value: string) => void;
  error?: string;
}

export default function Input({ label, type = "text", placeholder, value, onChange, error }: InputProps) {
  return (
    <div className="w-full space-y-2">
      <label className="block text-sm font-semibold text-[var(--color-text-primary)]">
        {label}
      </label>
      
      <input
        type={type}
        placeholder={placeholder}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className={`w-full rounded-xl border bg-[var(--color-cream)] px-4 py-4 text-sm text-[var(--color-text-primary)] outline-none placeholder:text-[var(--color-text-secondary)] focus:ring-2 ${error ? "border-red-500 focus:ring-red-500/15" : "border-[var(--color-border)] focus:border-[var(--color-sage)] focus:ring-[var(--color-sage)]/15"}`}
      />
      
      {error && <p className="text-xs text-red-600">{error}</p>}
    </div>
  );
}

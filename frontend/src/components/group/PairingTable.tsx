import { ArrowRight } from 'lucide-react'

interface PairingTableProps {
  rows: { id: number; giver: string; recipient: string }[]
  myId?: number | null
}

export default function PairingTable({ rows, myId }: PairingTableProps) {
  return (
    <table className="w-full table-fixed text-left text-sm">
      <thead className="bg-[var(--color-input)] text-xs uppercase tracking-widest text-[var(--color-sage)]">
        <tr>
          <th scope="col" className="px-6 py-3">
            Gift giver
          </th>
          <th scope="col" className="px-6 py-3">
            Recipient
          </th>
        </tr>
      </thead>
      <tbody className="divide-y divide-[var(--color-border)] text-[var(--color-forest)]">
        {rows.map((row) => (
          <tr key={row.id} className={row.id === myId ? 'bg-[var(--color-soft-green)]' : ''}>
            <td className="break-words px-6 py-3 font-semibold">
              <div className="flex items-center justify-between gap-2">
                <span className="min-w-0">
                  {row.giver}

                  {row.id === myId && (
                    <small className="ml-2 rounded-full bg-[var(--color-soft-green)] px-2 py-1">
                      You
                    </small>
                  )}
                </span>

                <ArrowRight size={15} className="shrink-0 text-[var(--color-sage)]" />
              </div>
            </td>
            <td className="break-words px-6 py-3">{row.recipient}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

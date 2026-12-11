import { todayDate } from '../../helpers/DrawHelpers'
import type { ExchangeFormValues } from '../../types/DrawTypes'

import {
  GROUP_FORM_INPUT_CLASSES,
  GROUP_FORM_LABEL_CLASSES,
  GROUP_FORM_PANEL_CLASSES,
  GROUP_FORM_STEP_CLASSES,
  GROUP_FORM_TITLE_CLASSES,
} from '../../assets/constants/TailwindConstants'

interface ExchangeDetailsProps {
  values: ExchangeFormValues
  onChange: (values: ExchangeFormValues) => void
  disabled: boolean
}

export default function ExchangeDetails({ values, onChange, disabled }: ExchangeDetailsProps) {
  return (
    <section className={GROUP_FORM_PANEL_CLASSES}>
      <p className={GROUP_FORM_STEP_CLASSES}>01 / Details</p>
      <h2 className={GROUP_FORM_TITLE_CLASSES}>Exchange details</h2>
      <fieldset disabled={disabled} className="mt-5 grid grid-cols-1 gap-4 sm:grid-cols-3">
        <label className={GROUP_FORM_LABEL_CLASSES}>
          Group name (required)
          <input
            className={`${GROUP_FORM_INPUT_CLASSES} mt-2`}
            type="text"
            placeholder="Winter Cabin Exchange"
            value={values.title}
            onChange={(e) => onChange({ ...values, title: e.target.value })}
            required
            maxLength={150}
          />
        </label>

        <label className={GROUP_FORM_LABEL_CLASSES}>
          Exchange date
          <input
            className={`${GROUP_FORM_INPUT_CLASSES} mt-2`}
            type="date"
            min={todayDate()}
            value={values.exchangeDate}
            onChange={(e) => onChange({ ...values, exchangeDate: e.target.value })}
          />
        </label>

        <label className={GROUP_FORM_LABEL_CLASSES}>
          Gift budget per person
          <div className="relative mt-2">
            <span className="absolute left-3 top-1/2 -translate-y-1/2 font-normal">$</span>

            <input
              className={`${GROUP_FORM_INPUT_CLASSES} pl-7 pr-12`}
              type="number"
              min="0"
              step="0.01"
              placeholder="30.00"
              value={values.budget}
              onChange={(e) => onChange({ ...values, budget: e.target.value })}
            />
            <span className="absolute right-3 top-1/2 -translate-y-1/2 text-xs font-normal">
              USD
            </span>
          </div>
        </label>
        <label className={`${GROUP_FORM_LABEL_CLASSES} sm:col-span-3`}>
          Exchange location
          <input
            className={`${GROUP_FORM_INPUT_CLASSES} mt-2`}
            type="text"
            placeholder="Office lounge, 2nd floor"
            value={values.placeOfExchange}
            onChange={(e) => onChange({ ...values, placeOfExchange: e.target.value })}
            maxLength={255}
          />
        </label>
      </fieldset>
    </section>
  )
}

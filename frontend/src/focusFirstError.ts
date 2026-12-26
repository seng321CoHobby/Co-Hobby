/**
 * Moves focus to the first field with a message after a rejected submit, so keyboard, screen reader
 * and phone users land on the problem instead of staying on the button. The keys are the element
 * IDs of the fields, in page order.
 */
export function focusFirstError(errors: Record<string, string | undefined>) {
  const field = Object.keys(errors).find((id) => errors[id])
  if (field) document.getElementById(field)?.focus()
}

/** Checks shared by the Login and Register forms. The API checks everything again. */

/** The API only needs an @ with text on both sides, so the form is not stricter than that. */
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+$/

/** BCrypt reads at most 72 bytes of a password; the API rejects longer ones. */
export const MAX_PASSWORD_BYTES = 72
export const MIN_PASSWORD_LENGTH = 8

export function emailError(email: string): string | undefined {
  if (!email.trim()) return 'Enter your email address.'
  if (!EMAIL_PATTERN.test(email.trim())) return 'Enter a valid email address.'
  return undefined
}

export function passwordTooLong(password: string): boolean {
  return new TextEncoder().encode(password).length > MAX_PASSWORD_BYTES
}

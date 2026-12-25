/**
 * The text without the slashes at its end. A loop and not `/\/+$/`: that regular expression takes
 * quadratic time on a long run of slashes that is not at the end.
 */
export function withoutTrailingSlashes(text: string): string {
  let end = text.length
  while (end > 0 && text[end - 1] === '/') {
    end--
  }
  return text.slice(0, end)
}

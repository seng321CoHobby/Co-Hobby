import { describe, expect, it } from 'vitest'
import { withoutTrailingSlashes } from './trailingSlashes.ts'

describe('withoutTrailingSlashes', () => {
  it.each([
    ['/api/v1', '/api/v1'],
    ['/api/v1/', '/api/v1'],
    ['https://example.com/api///', 'https://example.com/api'],
    ['//a', '//a'],
    ['///', ''],
    ['', ''],
  ])('%j -> %j', (text, expected) => {
    expect(withoutTrailingSlashes(text)).toBe(expected)
  })
})

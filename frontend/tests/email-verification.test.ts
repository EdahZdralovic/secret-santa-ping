import assert from 'node:assert/strict'
import test from 'node:test'
import { getLoginDestination, isVerificationCode } from '../src/helpers/EmailVerificationHelpers.ts'
import { getErrorMessage } from '../src/helpers/ErrorHelpers.ts'

test('accepts exactly six digits and preserves leading zeroes', () => {
  assert.equal(isVerificationCode('012345'), true)
  assert.equal(isVerificationCode('000000'), true)
  for (const code of ['', '12345', '1234567', 'abcdef', '12345a', '123456\n']) {
    assert.equal(isVerificationCode(code), false)
  }
})

test('login returns to code entry only for an explicit verification workflow', () => {
  assert.equal(getLoginDestination(true), '/verify-email')
  for (const value of [false, undefined, null, '/verify-email', 'https://example.com', {}]) {
    assert.equal(getLoginDestination(value), '/home')
  }
})

test('shows Spring ProblemDetail errors for expired codes and wrong accounts', () => {
  const error = {
    isAxiosError: true,
    response: { data: { detail: 'Invalid or expired verification code' } },
  }
  assert.equal(getErrorMessage(error, 'Fallback'), 'Invalid or expired verification code')
})

test('shows backend resend cooldown messages', () => {
  const error = {
    isAxiosError: true,
    response: { data: { message: 'Please wait before requesting another email' } },
  }
  assert.equal(getErrorMessage(error, 'Fallback'), 'Please wait before requesting another email')
})

test('unexpected response bodies and network failures use safe fallback text', () => {
  for (const error of [
    new Error('network'),
    { isAxiosError: true },
    { isAxiosError: true, response: { data: { message: {}, detail: '' } } },
  ]) {
    assert.equal(getErrorMessage(error, 'Please try again'), 'Please try again')
  }
})

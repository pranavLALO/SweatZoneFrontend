import { test, expect } from '@playwright/test'
import { SweatZoneWebPage } from '../pages/SweatZoneWebPage'

test.describe('SweatZoneWeb E2E & Security Smoke Suite', () => {
  test('WEB-001: Landing page renders athletic hero and core pillars', async ({ page }) => {
    const app = new SweatZoneWebPage(page)
    await app.gotoLanding()
    await expect(page.getByText(/FORGE YOUR/i)).toBeVisible()
    await expect(page.getByRole('button', { name: /create account/i })).toBeVisible()
    await expect(page.getByRole('button', { name: /sign in/i })).toBeVisible()
  })

  test('WEB-021: Protected routes redirect unauthenticated user to /login', async ({ page }) => {
    await page.goto('/home')
    await expect(page).toHaveURL(/\/login$/)
    await page.goto('/profile')
    await expect(page).toHaveURL(/\/login$/)
    await page.goto('/tools/diet')
    await expect(page).toHaveURL(/\/login$/)
  })

  test('WEB-035: Register form validates password mismatch & strength meter', async ({ page }) => {
    const app = new SweatZoneWebPage(page)
    await app.gotoRegister()
    await page.getByPlaceholder('Your full name').fill('QA Tester')
    await page.getByPlaceholder('you@example.com').fill('qa.tester@example.com')
    await page.getByPlaceholder('Minimum 6 characters').fill('StrongPass123!')
    await expect(page.getByText('Strong')).toBeVisible()
    await page.getByPlaceholder('Re-enter password').fill('Mismatch123!')
    await page.getByRole('button', { name: /create account/i }).click()
    await expect(page.getByText(/passwords do not match/i)).toBeVisible()
  })

  test('WEB-050: Forgot password page renders OTP recovery form', async ({ page }) => {
    await page.goto('/forgot-password')
    await expect(page.getByPlaceholder('Enter registered email')).toBeVisible()
    await expect(page.getByRole('button', { name: /send otp/i })).toBeVisible()
  })

  test('WEB-280: Landing page is responsive on mobile viewport without horizontal overflow', async ({ page }) => {
    await page.setViewportSize({ width: 390, height: 844 })
    await page.goto('/')
    const hasOverflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth)
    expect(hasOverflow).toBe(false)
  })
})

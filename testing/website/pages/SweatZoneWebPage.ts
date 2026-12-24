import { Page, expect } from '@playwright/test'

export class SweatZoneWebPage {
  constructor(private readonly page: Page) {}

  async gotoLanding() {
    await this.page.goto('/')
    await expect(this.page.getByText('SWEATZONE')).toBeVisible()
  }

  async gotoLogin() {
    await this.page.goto('/login')
    await expect(this.page.getByRole('heading', { name: /welcome back/i })).toBeVisible()
  }

  async gotoRegister() {
    await this.page.goto('/register')
    await expect(this.page.getByRole('heading', { name: /create your account/i })).toBeVisible()
  }

  async login(email: string, password: string) {
    await this.gotoLogin()
    await this.page.getByPlaceholder('you@example.com').fill(email)
    await this.page.getByPlaceholder('Enter your password').fill(password)
    await this.page.getByRole('button', { name: /sign in/i }).click()
  }
}

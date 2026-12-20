import { test, expect } from '@playwright/test';

test('viewer can search and page through results', async ({ page }) => {
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({ json: { accessToken: 'demo', role: 'VIEWER' } }),
  );
  await page.route('**/api/products/search?*', (route) => {
    const params = new URL(route.request().url()).searchParams;
    return route.fulfill({
      json: {
        items: [
          {
            id: params.get('page') === '1' ? '2' : '1',
            name: params.get('page') === '1' ? 'Second item' : 'Alpha Drill',
            category: 'TOOLS',
            priceCents: 10000,
          },
        ],
        page: Number(params.get('page')),
        size: 20,
        total: 21,
        totalPages: 2,
      },
    });
  });
  await page.goto('/');
  await page.getByLabel('Username').fill('viewer');
  await page.getByLabel('Password').fill('password');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await page.getByLabel('Product name prefix').fill('alpha');
  await expect(page.getByText('Alpha Drill')).toBeVisible();
  await expect(page.getByRole('checkbox', { name: /Visible/ })).toHaveCount(0);
  await expect(
    page.getByRole('button', { name: 'Hidden products' }),
  ).toHaveCount(0);
  await page.getByRole('button', { name: 'Next' }).click();
  await expect(page.getByText('Second item')).toBeVisible();
});
test('invalid credentials show a message', async ({ page }) => {
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({
      status: 401,
      json: { message: 'Invalid username or password' },
    }),
  );
  await page.goto('/');
  await page.getByLabel('Username').fill('viewer');
  await page.getByLabel('Password').fill('wrong');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page.getByRole('alert')).toContainText(
    'Invalid username or password',
  );
});
test('an expired session returns the user to sign-in', async ({ page }) => {
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({ json: { accessToken: 'demo', role: 'VIEWER' } }),
  );
  await page.route('**/api/products/search?*', (route) => {
    expect(route.request().headers().authorization).toBe('Bearer demo');
    return route.fulfill({ status: 401 });
  });
  await page.goto('/');
  await page.getByLabel('Username').fill('viewer');
  await page.getByLabel('Password').fill('password');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(
    page.getByText('Your session has ended. Please sign in again.'),
  ).toBeVisible();
  await expect(page.getByLabel('Username')).toBeVisible();
});
test('admin can hide and restore a product', async ({ page }) => {
  let hidden = false;
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({ json: { accessToken: 'demo', role: 'ADMIN' } }),
  );
  await page.route('**/api/products/**', (route) => {
    if (route.request().method() === 'PATCH') {
      hidden = !route.request().postDataJSON().active;
      return route.fulfill({ status: 204 });
    }
    const hiddenView = new URL(route.request().url()).pathname.endsWith(
      '/hidden',
    );
    const show = hidden === hiddenView;
    return route.fulfill({
      json: {
        items: show
          ? [
              {
                id: 'FIX-001',
                name: 'Alpha Drill',
                category: 'TOOLS',
                priceCents: 10000,
              },
            ]
          : [],
        page: 0,
        size: 20,
        total: show ? 1 : 0,
        totalPages: show ? 1 : 0,
      },
    });
  });
  await page.goto('/');
  await page.getByLabel('Username').fill('admin');
  await page.getByLabel('Password').fill('password');
  await page.getByRole('button', { name: 'Sign in' }).click();
  const toggle = page.getByRole('checkbox', {
    name: 'Visible Alpha Drill FIX-001',
  });
  await expect(toggle).toBeChecked();
  await toggle.click();
  await expect(
    page.getByText('No products found for this page.'),
  ).toBeVisible();
  await page.getByRole('button', { name: 'Hidden products' }).click();
  await expect(toggle).not.toBeChecked();
  await toggle.click();
  await expect(
    page.getByText('No products found for this page.'),
  ).toBeVisible();
  await page.getByRole('button', { name: 'Active products' }).click();
  await expect(toggle).toBeChecked();
});
test('rapid typing and delayed responses keep the latest search visible', async ({
  page,
}) => {
  const queries: string[] = [];
  await page.route('**/api/auth/login', (route) =>
    route.fulfill({ json: { accessToken: 'demo', role: 'VIEWER' } }),
  );
  await page.route('**/api/products/search?*', async (route) => {
    const q = new URL(route.request().url()).searchParams.get('q') ?? '';
    queries.push(q);
    if (q === 'old') await new Promise((resolve) => setTimeout(resolve, 1000));
    try {
      await route.fulfill({
        json: {
          items: [
            {
              id: q || 'all',
              name: q || 'All products',
              category: 'TOOLS',
              priceCents: 100,
            },
          ],
          page: 0,
          size: 20,
          total: 1,
          totalPages: 1,
        },
      });
    } catch {
      /* canceled request */
    }
  });
  await page.goto('/');
  await page.getByLabel('Username').fill('viewer');
  await page.getByLabel('Password').fill('password');
  await page.getByRole('button', { name: 'Sign in' }).click();
  const input = page.getByLabel('Product name prefix');
  await input.fill('old');
  await page.waitForTimeout(400);
  await input.fill('n');
  await input.fill('ne');
  await input.fill('new');
  await expect(
    page.getByRole('cell', { name: 'new', exact: true }),
  ).toBeVisible();
  await page.waitForTimeout(1100);
  await expect(
    page.getByRole('cell', { name: 'old', exact: true }),
  ).toHaveCount(0);
  expect(queries).not.toContain('n');
  expect(queries).not.toContain('ne');
});

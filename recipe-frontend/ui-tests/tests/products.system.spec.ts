import { expect, Locator, Page, test } from '@playwright/test';
import { cleanDatabase, createDishSeed, createProductSeed } from './helpers/api';

function productCard(page: Page, name: string): Locator {
  return page
    .locator('[data-testid^="product-card-"]')
    .filter({ has: page.getByTestId('product-card-name').filter({ hasText: name }) })
    .first();
}

async function createProductViaUi(
  page: Page,
  name: string,
  overrides?: {
    caloriesPer100g?: string;
    proteinsPer100g?: string;
    fatsPer100g?: string;
    carbsPer100g?: string;
  }
): Promise<void> {
  await page.goto('/products/create');
  await page.getByTestId('product-name').fill(name);
  await page.getByTestId('product-kcal').fill(overrides?.caloriesPer100g ?? '200');
  await page.getByTestId('product-protein').fill(overrides?.proteinsPer100g ?? '40');
  await page.getByTestId('product-fat').fill(overrides?.fatsPer100g ?? '30');
  await page.getByTestId('product-carbs').fill(overrides?.carbsPer100g ?? '30');
  await page.getByTestId('product-submit').click();
  await expect(page.getByText('Network Error')).toHaveCount(0);
  await expect(page).toHaveURL(/\/products$/);
}

test.describe('Product form system tests (UI)', () => {
  test.beforeEach(async ({ request }) => {
    await cleanDatabase(request);
  });

  test('CRUD: create product with valid values', async ({ page }) => {
    const name = `Product-${Date.now()}`;
    await createProductViaUi(page, name);
    await expect(productCard(page, name)).toBeVisible();
  });

  test('CRUD: create with empty name should be rejected by UI', async ({ page }) => {
    await page.goto('/products/create');

    const nameInput = page.getByTestId('product-name');
    await nameInput.fill('');
    await page.getByTestId('product-kcal').fill('100');
    await page.getByTestId('product-protein').fill('10');
    await page.getByTestId('product-fat').fill('5');
    await page.getByTestId('product-carbs').fill('3');

    const isValid = await nameInput.evaluate((el) => (el as HTMLInputElement).checkValidity());
    expect(isValid).toBeFalsy();
  });

  test('CRUD: read product details', async ({ page }) => {
    const name = `Read-${Date.now()}`;
    await createProductViaUi(page, name);

    await productCard(page, name).getByTestId('product-details').click();

    await expect(page).toHaveURL(/\/products\/\d+$/);
    await expect(page.getByRole('heading', { level: 1, name })).toBeVisible();
    await expect(page.getByText('Details')).toBeVisible();
  });

  test('CRUD: update product name', async ({ page }) => {
    const oldName = `Edit-${Date.now()}`;
    const newName = `${oldName}-Updated`;
    await createProductViaUi(page, oldName);

    await productCard(page, oldName).getByTestId('product-edit').click();

    await expect(page).toHaveURL(/\/products\/\d+\/edit$/);
    await page.getByTestId('product-name').fill(newName);
    await page.getByTestId('product-submit').click();

    await expect(page).toHaveURL(/\/products$/);
    await expect(productCard(page, newName)).toBeVisible();
  });

  test('CRUD: delete product', async ({ page }) => {
    const name = `Delete-${Date.now()}`;
    await createProductViaUi(page, name);

    page.once('dialog', async (dialog) => dialog.accept());
    await productCard(page, name).getByTestId('product-delete').click();

    await expect(productCard(page, name)).toHaveCount(0);
  });

  test('equivalence partitioning: rejects invalid macro sum with explicit UI error', async ({ page }) => {
    await page.goto('/products/create');

    await page.getByTestId('product-name').fill('Invalid Macro Product');
    await page.getByTestId('product-kcal').fill('200');
    await page.getByTestId('product-protein').fill('40');
    await page.getByTestId('product-fat').fill('30');
    await page.getByTestId('product-carbs').fill('30.1');

    await page.getByTestId('product-submit').click();

    await expect(page.getByText('Sum of proteins, fats and carbs must be <= 100.')).toBeVisible();
    await expect(page).toHaveURL(/\/products\/create$/);
  });

  test('equivalence partitioning: accepts valid macro sum and creates product', async ({ page }) => {
    const name = `ValidMacro-${Date.now()}`;
    await page.goto('/products/create');

    await page.getByTestId('product-name').fill(name);
    await page.getByTestId('product-kcal').fill('220');
    await page.getByTestId('product-protein').fill('30');
    await page.getByTestId('product-fat').fill('30');
    await page.getByTestId('product-carbs').fill('30');

    await page.getByTestId('product-submit').click();

    await expect(page.getByText('Network Error')).toHaveCount(0);
    await expect(page).toHaveURL(/\/products$/);
    await expect(productCard(page, name)).toBeVisible();
  });

  test('boundary analysis: name length 1 is invalid', async ({ page }) => {
    await page.goto('/products/create');

    const nameInput = page.getByTestId('product-name');

    await nameInput.fill('A');
    expect(await nameInput.evaluate((el) => (el as HTMLInputElement).checkValidity())).toBeFalsy();
  });

  test('boundary analysis: name length 2 and 3 are valid', async ({ page }) => {
    await page.goto('/products/create');

    const nameInput = page.getByTestId('product-name');

    await nameInput.fill('AB');
    expect(await nameInput.evaluate((el) => (el as HTMLInputElement).checkValidity())).toBeTruthy();

    await nameInput.fill('ABC');
    expect(await nameInput.evaluate((el) => (el as HTMLInputElement).checkValidity())).toBeTruthy();
  });

  test('boundary analysis: maximum photos is capped at 5', async ({ page }) => {
    await page.goto('/products/create');

    const photoInput = page.getByTestId('product-photo-url');
    const addPhotoButton = page.getByTestId('product-photo-add-url');

    for (let i = 1; i <= 5; i += 1) {
      await photoInput.fill(`https://img/${i}.jpg`);
      await addPhotoButton.click();
    }

    await expect(page.getByText('Photos (5/5)')).toBeVisible();
    await expect(page.getByTestId('product-photo-url')).toHaveCount(0);
  });

  test('boundary analysis: calories zero is accepted', async ({ page }) => {
    const name = `ZeroCalories-${Date.now()}`;
    await createProductViaUi(page, name, {
      caloriesPer100g: '0',
      proteinsPer100g: '0',
      fatsPer100g: '0',
      carbsPer100g: '0',
    });

    await expect(productCard(page, name)).toBeVisible();
  });

  test('cannot delete product that is used in a dish', async ({ page, request }) => {
    const productName = `InUseProduct-${Date.now()}`;
    const productId = await createProductSeed(request, { name: productName });
    const dishName = `InUseDish-${Date.now()}`;
    await createDishSeed(request, { name: dishName, productId });

    await page.goto('/products');
    page.once('dialog', async (dialog) => dialog.accept());
    await productCard(page, productName).getByTestId('product-delete').click();

    await expect(page.getByText('Cannot delete product. It is used in dishes:')).toBeVisible();
    await expect(page.getByText(dishName)).toBeVisible();
    await expect(productCard(page, productName)).toBeVisible();
  });
});

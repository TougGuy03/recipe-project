import { expect, Locator, Page, test } from '@playwright/test';
import { cleanDatabase, createProductSeed } from './helpers/api';

function dishCard(page: Page, name: string): Locator {
  return page
    .locator('[data-testid^="dish-card-"]')
    .filter({ has: page.getByTestId('dish-card-name').filter({ hasText: name }) })
    .first();
}

async function openDishCreateWithProductLoaded(page: Page, productName: string): Promise<void> {
  await page.goto('/dishes/create');
  await expect(page.getByTestId('ingredient-product')).toContainText(productName);
}

async function createDishViaUi(
  page: Page,
  params: {
    name: string;
    productName: string;
    quantity?: string;
    portionSize?: string;
    proteins?: string;
    fats?: string;
    carbs?: string;
  }
): Promise<void> {
  await openDishCreateWithProductLoaded(page, params.productName);

  await page.getByTestId('dish-name').fill(params.name);
  await page.getByTestId('dish-category').selectOption({ index: 1 });
  await page.getByTestId('ingredient-product').selectOption({ label: params.productName });
  await page.getByTestId('ingredient-amount').fill(params.quantity ?? '100');
  await page.getByTestId('add-ingredient-button').click();

  if (params.portionSize) {
    await page.getByTestId('dish-portion').fill(params.portionSize);
  }
  if (params.proteins) {
    await page.getByTestId('dish-proteins').fill(params.proteins);
  }
  if (params.fats) {
    await page.getByTestId('dish-fats').fill(params.fats);
  }
  if (params.carbs) {
    await page.getByTestId('dish-carbs').fill(params.carbs);
  }

  await page.getByTestId('dish-submit').click();
}

test.describe('Dish form system tests (UI)', () => {
  test.beforeEach(async ({ request }) => {
    await cleanDatabase(request);
  });

  test('CRUD: create dish with valid values', async ({ page, request }) => {
    const productName = `DishProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    const dishName = `Dish-${Date.now()}`;
    await createDishViaUi(page, { name: dishName, productName });

    await expect(page).toHaveURL(/\/dishes$/);
    await expect(dishCard(page, dishName)).toBeVisible();
  });

  test('CRUD: read dish details', async ({ page, request }) => {
    const productName = `DishReadProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    const dishName = `DishRead-${Date.now()}`;
    await createDishViaUi(page, { name: dishName, productName });

    await dishCard(page, dishName).getByTestId('dish-details').click();

    await expect(page).toHaveURL(/\/dishes\/\d+$/);
    await expect(page.getByRole('heading', { level: 1, name: dishName })).toBeVisible();
    await expect(page.getByText('Ingredients')).toBeVisible();
  });

  test('CRUD: update dish name', async ({ page, request }) => {
    const productName = `DishEditProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    const oldName = `DishEdit-${Date.now()}`;
    const newName = `${oldName}-Updated`;
    await createDishViaUi(page, { name: oldName, productName });

    await dishCard(page, oldName).getByTestId('dish-edit').click();
    await expect(page).toHaveURL(/\/dishes\/\d+\/edit$/);

    await page.getByTestId('dish-name').fill(newName);
    await page.getByTestId('dish-submit').click();

    await expect(page).toHaveURL(/\/dishes$/);
    await expect(dishCard(page, newName)).toBeVisible();
  });

  test('CRUD: delete dish', async ({ page, request }) => {
    const productName = `DishDeleteProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    const dishName = `DishDelete-${Date.now()}`;
    await createDishViaUi(page, { name: dishName, productName });

    page.once('dialog', async (dialog) => dialog.accept());
    await dishCard(page, dishName).getByTestId('dish-delete').click();

    await expect(dishCard(page, dishName)).toHaveCount(0);
  });

  test('equivalence partitioning: rejects dish without ingredients', async ({ page }) => {
    await page.goto('/dishes/create');

    await page.getByTestId('dish-name').fill('Dish Without Ingredients');
    await page.getByTestId('dish-portion').fill('100');
    await page.getByTestId('dish-category').selectOption({ index: 1 });

    await page.getByTestId('dish-submit').click();

    await expect(page.getByText('Please add at least one ingredient')).toBeVisible();
    await expect(page).toHaveURL(/\/dishes\/create$/);
  });

  test('equivalence partitioning: derives category from macro in name when category is empty', async ({ page, request }) => {
    const productName = `MacroSeed-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    await openDishCreateWithProductLoaded(page, productName);

    await page.getByTestId('dish-name').fill('!десерт Honey toast');
    await expect(page.getByTestId('dish-category')).toHaveValue('Десерт');

    await page.getByTestId('ingredient-product').selectOption({ label: productName });
    await page.getByTestId('ingredient-amount').fill('100');
    await page.getByTestId('add-ingredient-button').click();

    await page.getByTestId('dish-submit').click();

    await expect(page).toHaveURL(/\/dishes$/);
    await expect(dishCard(page, 'Honey toast')).toBeVisible();
  });

  test('boundary analysis: accepts macro sum exactly equal to portion size', async ({ page, request }) => {
    const productName = `MacroProductValid-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    const dishName = `MacroBoundaryValid-${Date.now()}`;
    await createDishViaUi(page, {
      name: dishName,
      productName,
      quantity: '80',
      portionSize: '100',
      proteins: '40',
      fats: '30',
      carbs: '30',
    });

    await expect(page).toHaveURL(/\/dishes$/);
    await expect(dishCard(page, dishName)).toBeVisible();
  });

  test('boundary analysis: rejects macro sum above portion size by epsilon', async ({ page, request }) => {
    const productName = `MacroProductInvalid-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    await createDishViaUi(page, {
      name: `MacroBoundaryInvalid-${Date.now()}`,
      productName,
      quantity: '80',
      portionSize: '100',
      proteins: '40',
      fats: '30',
      carbs: '30.1',
    });

    await expect(page.getByText('Sum of proteins, fats and carbs must be <= portion size.')).toBeVisible();
    await expect(page).toHaveURL(/\/dishes\/create$/);
  });

  test('boundary analysis: portion size 0 is invalid', async ({ page, request }) => {
    const productName = `PortionProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    await openDishCreateWithProductLoaded(page, productName);
    await page.getByTestId('dish-name').fill(`PortionZero-${Date.now()}`);
    await page.getByTestId('dish-category').selectOption({ index: 1 });
    await page.getByTestId('dish-portion').fill('0');
    await page.getByTestId('ingredient-product').selectOption({ label: productName });
    await page.getByTestId('ingredient-amount').fill('100');
    await page.getByTestId('add-ingredient-button').click();
    await page.getByTestId('dish-submit').click();

    await expect(page.getByText('Portion size must be greater than 0.')).toBeVisible();
    await expect(page).toHaveURL(/\/dishes\/create$/);
  });

  test('boundary analysis: portion size 1 is valid', async ({ page, request }) => {
    const productName = `PortionProduct-${Date.now()}`;
    await createProductSeed(request, { name: productName });

    await openDishCreateWithProductLoaded(page, productName);
    const validName = `PortionOne-${Date.now()}`;
    await page.getByTestId('dish-name').fill(validName);
    await page.getByTestId('dish-category').selectOption({ index: 1 });
    await page.getByTestId('dish-portion').fill('1');
    await page.getByTestId('ingredient-product').selectOption({ label: productName });
    await page.getByTestId('ingredient-amount').fill('100');
    await page.getByTestId('add-ingredient-button').click();
    await page.getByTestId('dish-proteins').fill('0.3');
    await page.getByTestId('dish-fats').fill('0.3');
    await page.getByTestId('dish-carbs').fill('0.4');
    await page.getByTestId('dish-submit').click();

    await expect(page).toHaveURL(/\/dishes$/);
    await expect(dishCard(page, validName)).toBeVisible();
  });

});

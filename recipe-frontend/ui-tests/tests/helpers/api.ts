import type { APIRequestContext } from '@playwright/test';

export type ProductSeed = {
  name: string;
  vegan?: boolean;
  noGluten?: boolean;
  noSugar?: boolean;
};

export type DishSeed = {
  name: string;
  productId: number;
  quantityGrams?: number;
};

const apiBaseUrl = 'http://127.0.0.1:8080/api';

function endpoint(path: string): string {
  return `${apiBaseUrl}${path}`;
}

export async function cleanDatabase(request: APIRequestContext): Promise<void> {
  const dishesResponse = await request.get(endpoint('/dishes'));
  if (dishesResponse.ok()) {
    const dishes = (await dishesResponse.json()) as Array<{ id: number }>;
    for (const dish of dishes) {
      await request.delete(endpoint(`/dishes/${dish.id}`));
    }
  }

  const productsResponse = await request.get(endpoint('/products'));
  if (productsResponse.ok()) {
    const products = (await productsResponse.json()) as Array<{ id: number }>;
    for (const product of products) {
      await request.delete(endpoint(`/products/${product.id}`));
    }
  }
}

export async function createProductSeed(
  request: APIRequestContext,
  seed: ProductSeed
): Promise<number> {
  const payload = {
    name: seed.name,
    photos: [],
    caloriesPer100g: 120,
    proteinsPer100g: 10,
    fatsPer100g: 5,
    carbsPer100g: 20,
    compositionText: 'seed',
    category: 'VEGETABLES',
    cookingNeed: 'READY',
    vegan: seed.vegan ?? true,
    noGluten: seed.noGluten ?? true,
    noSugar: seed.noSugar ?? true,
  };

  const response = await request.post(endpoint('/products'), { data: payload });
  if (!response.ok()) {
    throw new Error(`Failed to create seed product: ${response.status()} ${await response.text()}`);
  }

  const body = (await response.json()) as { id: number };
  return body.id;
}

export async function createDishSeed(
  request: APIRequestContext,
  seed: DishSeed
): Promise<number> {
  const payload = {
    name: seed.name,
    photos: [],
    caloriesPerPortion: 120,
    proteinsPerPortion: 20,
    fatsPerPortion: 30,
    carbsPerPortion: 40,
    portionSize: 100,
    category: 'SALAD',
    vegan: true,
    noGluten: true,
    noSugar: true,
    ingredients: [
      {
        productId: seed.productId,
        quantityGrams: seed.quantityGrams ?? 100,
      },
    ],
  };

  const response = await request.post(endpoint('/dishes'), { data: payload });
  if (!response.ok()) {
    throw new Error(`Failed to create seed dish: ${response.status()} ${await response.text()}`);
  }

  const body = (await response.json()) as { id: number };
  return body.id;
}

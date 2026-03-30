export const ProductCategory = {
  FROZEN: 'Замороженный',
  MEAT: 'Мясной',
  VEGETABLES: 'Овощи',
  GREENS: 'Зелень',
  SPICES: 'Специи',
  GRAINS: 'Крупы',
  CANNED: 'Консервы',
  LIQUID: 'Жидкость',
  SWEETS: 'Сладости',
} as const;

export type ProductCategory = typeof ProductCategory[keyof typeof ProductCategory];

export const CookingNeed = {
  READY_TO_EAT: 'Готовый к употреблению',
  SEMI_FINISHED: 'Полуфабрикат',
  REQUIRES_COOKING: 'Требует приготовления',
} as const;

export type CookingNeed = typeof CookingNeed[keyof typeof CookingNeed];

export const DishCategory = {
  DESSERT: 'Десерт',
  FIRST: 'Первое',
  SECOND: 'Второе',
  DRINK: 'Напиток',
  SALAD: 'Салат',
  SOUP: 'Суп',
  SNACK: 'Перекус',
} as const;

export type DishCategory = typeof DishCategory[keyof typeof DishCategory];

export interface Product {
  id: number;
  name: string;
  photos: string[];
  caloriesPer100g: number;
  proteinsPer100g: number;
  fatsPer100g: number;
  carbsPer100g: number;
  compositionText: string | null;
  category: ProductCategory;
  cookingNeed: CookingNeed;
  vegan: boolean;
  noGluten: boolean;
  noSugar: boolean;
  createdAt: string;
  updatedAt: string | null;
}

export interface DishIngredient {
  productId: number;
  productName: string;
  quantityGrams: number;
}

export interface DishIngredientResponse {
  productId: number;
  productName: string;
  quantityGrams: number;
}

export interface Dish {
  id: number;
  name: string;
  photos: string[];
  caloriesPerPortion: number;
  proteinsPerPortion: number;
  fatsPerPortion: number;
  carbsPerPortion: number;
  portionSize: number;
  category: DishCategory;
  vegan: boolean;
  noGluten: boolean;
  noSugar: boolean;
  createdAt: string;
  updatedAt: string | null;
  ingredients: DishIngredientResponse[];
}

export interface CreateProductRequest {
  name: string;
  photos: string[];
  caloriesPer100g: number;
  proteinsPer100g: number;
  fatsPer100g: number;
  carbsPer100g: number;
  compositionText: string | null;
  category: ProductCategory;
  cookingNeed: CookingNeed;
  vegan: boolean;
  noGluten: boolean;
  noSugar: boolean;
}

export interface CreateDishRequest {
  name: string;
  photos: string[];
  caloriesPerPortion: number;
  proteinsPerPortion: number;
  fatsPerPortion: number;
  carbsPerPortion: number;
  portionSize: number;
  category: DishCategory;
  vegan: boolean;
  noGluten: boolean;
  noSugar: boolean;
  ingredients: Array<{
    productId: number;
    quantityGrams: number;
  }>;
}

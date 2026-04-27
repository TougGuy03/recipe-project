import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useDishes } from '../../hooks/useDishes';
import { useProducts } from '../../hooks/useProducts';
import type {
  CreateDishRequest,
  Dish,
  DishIngredient,
  Product,
} from '../../types';
import {
  DishCategory,
} from '../../types';
import { Loading, ErrorMessage, SuccessMessage } from '../shared/Messages';

const MACRO_KEYWORDS = [
  { keyword: "!\u0434\u0435\u0441\u0435\u0440\u0442", category: DishCategory.DESSERT },
  { keyword: "!\u043f\u0435\u0440\u0432\u043e\u0435", category: DishCategory.FIRST },
  { keyword: "!\u0432\u0442\u043e\u0440\u043e\u0435", category: DishCategory.SECOND },
  { keyword: "!\u043d\u0430\u043f\u0438\u0442\u043e\u043a", category: DishCategory.DRINK },
  { keyword: "!\u0441\u0430\u043b\u0430\u0442", category: DishCategory.SALAD },
  { keyword: "!\u0441\u0443\u043f", category: DishCategory.SOUP },
  { keyword: "!\u043f\u0435\u0440\u0435\u043a\u0443\u0441", category: DishCategory.SNACK },
];

const escapeRegExp = (value: string): string =>
  value.replace(/[.*+?^${}()|[\]\\]/g, '\$&');

interface DishFormData extends Omit<CreateDishRequest, 'ingredients' | 'category'> {
  category: DishCategory | '';
  ingredients: DishIngredient[];
}

const normalizeIngredients = (ingredients: DishIngredient[]): DishIngredient[] => {
  const byProductId = new Map<number, DishIngredient>();

  ingredients.forEach((ingredient) => {
    const quantity = Number(ingredient.quantityGrams || 0);
    if (quantity <= 0) {
      return;
    }

    const existing = byProductId.get(ingredient.productId);
    if (existing) {
      byProductId.set(ingredient.productId, {
        ...existing,
        quantityGrams: Math.round((existing.quantityGrams + quantity) * 1000) / 1000,
      });
      return;
    }

    byProductId.set(ingredient.productId, {
      productId: ingredient.productId,
      productName: ingredient.productName,
      quantityGrams: quantity,
    });
  });

  return Array.from(byProductId.values());
};

const formatDateTime = (value: string): string => {
  return new Date(value).toLocaleString();
};

export const DishForm: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { loading, error, fetchDish, createDish, updateDish } = useDishes();
  const { products, fetchProducts } = useProducts();
  const [success, setSuccess] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [auditInfo, setAuditInfo] = useState<Pick<Dish, 'createdAt' | 'updatedAt'> | null>(null);
  const [formData, setFormData] = useState<DishFormData>({
    name: '',
    photos: [],
    caloriesPerPortion: 0,
    proteinsPerPortion: 0,
    fatsPerPortion: 0,
    carbsPerPortion: 0,
    portionSize: 100,
    category: '',
    vegan: false,
    noGluten: false,
    noSugar: false,
    ingredients: [],
  });
  const wasEdited = Boolean(
    auditInfo?.updatedAt &&
      new Date(auditInfo.updatedAt).getTime() !== new Date(auditInfo.createdAt).getTime()
  );

  const [selectedProductId, setSelectedProductId] = useState<number | ''>('');
  const [selectedQuantity, setSelectedQuantity] = useState('100');

  // Track which flags are available based on ingredients
  const [availableFlags, setAvailableFlags] = useState({
    vegan: true,
    noGluten: true,
    noSugar: true,
  });

  useEffect(() => {
    fetchProducts();
    if (id) {
      const load = async () => {
        try {
          const dish = await fetchDish(parseInt(id));
          setAuditInfo({
            createdAt: dish.createdAt,
            updatedAt: dish.updatedAt,
          });
          setFormData({
            name: dish.name,
            photos: dish.photos,
            caloriesPerPortion: dish.caloriesPerPortion,
            proteinsPerPortion: dish.proteinsPerPortion,
            fatsPerPortion: dish.fatsPerPortion,
            carbsPerPortion: dish.carbsPerPortion,
            portionSize: dish.portionSize,
            category: dish.category,
            vegan: dish.vegan,
            noGluten: dish.noGluten,
            noSugar: dish.noSugar,
            ingredients: normalizeIngredients(
              dish.ingredients.map((ing) => ({
                productId: ing.productId,
                productName: ing.productName,
                quantityGrams: ing.quantityGrams,
              }))
            ),
          });
        } catch (err) {
          console.error('Failed to load dish:', err);
        }
      };
      load();
    }
  }, [id, fetchDish, fetchProducts]);

  // Update available flags whenever ingredients change
  useEffect(() => {
    if (formData.ingredients.length === 0) {
      setAvailableFlags({
        vegan: true,
        noGluten: true,
        noSugar: true,
      });
      return;
    }

    const ingredientProducts = formData.ingredients
      .map((ing) => products.find((p) => p.id === ing.productId))
      .filter((p) => p !== undefined) as Product[];

    const newAvailableFlags = {
      vegan: ingredientProducts.every((p) => p.vegan),
      noGluten: ingredientProducts.every((p) => p.noGluten),
      noSugar: ingredientProducts.every((p) => p.noSugar),
    };

    setAvailableFlags(newAvailableFlags);

    // Remove flags that are no longer available
    setFormData((prev) => ({
      ...prev,
      vegan: prev.vegan && newAvailableFlags.vegan,
      noGluten: prev.noGluten && newAvailableFlags.noGluten,
      noSugar: prev.noSugar && newAvailableFlags.noSugar,
    }));
  }, [formData.ingredients, products]);

  const calculateNutrition = () => {
    const ingredientProducts = formData.ingredients
      .map((ing) => ({
        ingredient: ing,
        product: products.find((p) => p.id === ing.productId),
      }))
      .filter((item) => item.product !== undefined);

    let calories = 0;
    let proteins = 0;
    let fats = 0;
    let carbs = 0;
    let totalQuantity = 0;

    ingredientProducts.forEach(({ ingredient, product }) => {
      if (product) {
        const quantity = Number(ingredient.quantityGrams || 0);
        if (quantity <= 0) {
          return;
        }
        totalQuantity += quantity;
        calories += (product.caloriesPer100g * quantity) / 100;
        proteins += (product.proteinsPer100g * quantity) / 100;
        fats += (product.fatsPer100g * quantity) / 100;
        carbs += (product.carbsPer100g * quantity) / 100;
      }
    });

    if (totalQuantity <= 0) {
      return {
        calories: 0,
        proteins: 0,
        fats: 0,
        carbs: 0,
      };
    }

    const portionSize = Number(formData.portionSize || 0);
    const scale = portionSize > 0 ? portionSize / totalQuantity : 0;

    return {
      calories: Math.round(calories * scale * 10) / 10,
      proteins: Math.round(proteins * scale * 10) / 10,
      fats: Math.round(fats * scale * 10) / 10,
      carbs: Math.round(carbs * scale * 10) / 10,
    };
  };

  const extractMacroInfo = (name: string): { cleanedName: string; category: DishCategory | null } => {
    const lowerName = name.toLowerCase();
    let firstCategory: DishCategory | null = null;
    let firstIndex = Number.MAX_SAFE_INTEGER;

    for (const { keyword, category } of MACRO_KEYWORDS) {
      const idx = lowerName.indexOf(keyword.toLowerCase());
      if (idx >= 0 && idx < firstIndex) {
        firstIndex = idx;
        firstCategory = category;
      }
    }

    let cleanedName = name;
    for (const { keyword } of MACRO_KEYWORDS) {
      cleanedName = cleanedName.replace(new RegExp(escapeRegExp(keyword), 'gi'), ' ');
    }
    cleanedName = cleanedName.replace(/\s+/g, ' ').trim();

    return { cleanedName, category: firstCategory };
  };

  const detectCategoryFromName = (name: string): DishCategory | null =>
    extractMacroInfo(name).category;

  const handleNameChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newName = e.target.value;
    setFormData((prev) => {
      const updated = { ...prev, name: newName };
      const detectedCategory = detectCategoryFromName(newName);
      if (detectedCategory) {
        updated.category = detectedCategory;
      }
      return updated;
    });
  };

  const handleAddIngredient = () => {
    if (selectedProductId === '') return;

    const quantity = parseFloat(selectedQuantity);
    if (isNaN(quantity) || quantity <= 0) {
      setFormError('Quantity must be a positive number');
      return;
    }
    setFormError(null);

    const newIngredient: DishIngredient = {
      productId: selectedProductId as number,
      productName: products.find((p) => p.id === selectedProductId)?.name || '',
      quantityGrams: quantity,
    };

    setFormData((prev) => ({
      ...prev,
      ingredients: normalizeIngredients([...prev.ingredients, newIngredient]),
    }));

    setSelectedProductId('');
    setSelectedQuantity('100');

    // Auto-update nutrition
    setTimeout(() => {
      handleAutoCalculate();
    }, 0);
  };

  const handleRemoveIngredient = (index: number) => {
    setFormData((prev) => ({
      ...prev,
      ingredients: prev.ingredients.filter((_, i) => i !== index),
    }));

    // Auto-update nutrition
    setTimeout(() => {
      handleAutoCalculate();
    }, 0);
  };

  const handleAutoCalculate = () => {
    const nutrition = calculateNutrition();
    setFormData((prev) => ({
      ...prev,
      caloriesPerPortion: nutrition.calories,
      proteinsPerPortion: nutrition.proteins,
      fatsPerPortion: nutrition.fats,
      carbsPerPortion: nutrition.carbs,
    }));
  };

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    const { name, value, type } = e.target as HTMLInputElement;

    if (type === 'checkbox') {
      const { checked } = e.target as HTMLInputElement;
      setFormData({
        ...formData,
        [name]: checked,
      });
    } else if (
      [
        'caloriesPerPortion',
        'proteinsPerPortion',
        'fatsPerPortion',
        'carbsPerPortion',
        'portionSize',
      ].includes(name)
    ) {
      setFormData({
        ...formData,
        [name]: value === '' ? 0 : (parseFloat(value) || 0),
      });
    } else {
      setFormData({
        ...formData,
        [name]: value,
      });
    }
  };

  const handlePhotoFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = e.target.files;
    if (!files) return;

    for (let i = 0; i < files.length && formData.photos.length < 5; i++) {
      const reader = new FileReader();
      reader.onload = (event) => {
        const dataUrl = event.target?.result as string;
        setFormData((prev) => ({
          ...prev,
          photos: [...prev.photos, dataUrl].slice(0, 5),
        }));
      };
      reader.readAsDataURL(files[i]);
    }
  };

  const handlePhotoUrlAdd = (url: string) => {
    if (url.trim() && formData.photos.length < 5) {
      setFormData((prev) => ({
        ...prev,
        photos: [...prev.photos, url],
      }));
    }
  };

  const handlePhotoRemove = (index: number) => {
    setFormData((prev) => ({
      ...prev,
      photos: prev.photos.filter((_, i) => i !== index),
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSuccess(false);
    setFormError(null);

    const normalizedIngredients = normalizeIngredients(formData.ingredients);
    const macroInfo = extractMacroInfo(formData.name);
    const finalCategory = formData.category || macroInfo.category;
    const portionSize = Number(formData.portionSize || 0);

    if (normalizedIngredients.length === 0) {
      setFormError('Please add at least one ingredient');
      return;
    }
    if (!finalCategory) {
      setFormError('Please select a category or add a category macro in the dish name');
      return;
    }
    if (portionSize <= 0) {
      setFormError('Portion size must be greater than 0.');
      return;
    }
    if (
      formData.proteinsPerPortion > portionSize ||
      formData.fatsPerPortion > portionSize ||
      formData.carbsPerPortion > portionSize
    ) {
      setFormError('Proteins, fats and carbs must each be <= portion size.');
      return;
    }
    if (
      formData.proteinsPerPortion +
        formData.fatsPerPortion +
        formData.carbsPerPortion >
      portionSize
    ) {
      setFormError('Sum of proteins, fats and carbs must be <= portion size.');
      return;
    }

    try {
      const dataToSend: CreateDishRequest = {
        ...formData,
        name: macroInfo.cleanedName,
        category: finalCategory,
        ingredients: normalizedIngredients.map((ing) => ({
          productId: ing.productId,
          quantityGrams: ing.quantityGrams,
        })),
      };

      if (id) {
        await updateDish(parseInt(id), dataToSend);
      } else {
        await createDish(dataToSend);
      }
      setSuccess(true);
      setTimeout(() => {
        navigate('/dishes');
      }, 1500);
    } catch (err) {
      console.error('Form submission error:', err);
    }
  };

  if (loading && id) {
    return <Loading message="Loading dish..." />;
  }

  return (
    <div className="p-6 max-w-4xl mx-auto">
      <h1 className="text-3xl font-bold mb-6">
        {id ? 'Edit Dish' : 'Create Dish'}
      </h1>

      {error && <ErrorMessage message={error} />}
      {formError && <ErrorMessage message={formError} />}
      {success && <SuccessMessage message="Dish saved successfully!" />}
      {id && auditInfo && (
        <div className="bg-gray-50 border border-gray-200 rounded p-4 mb-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-2 text-sm">
            <div>
              <span className="text-gray-600">Дата создания:</span>{' '}
              <span>{formatDateTime(auditInfo.createdAt)}</span>
            </div>
            {wasEdited && (
              <div>
                <span className="text-gray-600">Дата редактирования:</span>{' '}
                <span>{formatDateTime(auditInfo.updatedAt as string)}</span>
              </div>
            )}
          </div>
        </div>
      )}

      <form data-testid="dish-form" onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-6">
        {/* Basic Info Section */}
        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-4">Basic Information</h2>

          <div className="mb-4">
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Name *
            </label>
            <input
              data-testid="dish-name"
              type="text"
              name="name"
              value={formData.name}
              onChange={handleNameChange}
              required
              minLength={2}
              placeholder="Например: Паста Карбонара !второе"
              className="w-full border rounded px-3 py-2"
            />
            <p className="text-xs text-gray-500 mt-1">
              Используйте !десерт, !первое, !второе, !напиток, !салат, !суп, !перекус для автоподстановки категории
            </p>
          </div>

          <div className="mb-6">
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Photos ({formData.photos.length}/5)
            </label>

            <div className="grid grid-cols-3 gap-3 mb-3">
              {formData.photos.map((photo, index) => (
                <div key={index} className="relative group">
                  <img
                    src={photo}
                    alt={`Photo ${index + 1}`}
                    className="w-full h-24 object-cover rounded border"
                  />
                  <button
                    type="button"
                    onClick={() => handlePhotoRemove(index)}
                    className="absolute top-1 right-1 bg-red-500 hover:bg-red-700 text-white rounded-full p-1 opacity-0 group-hover:opacity-100 transition"
                    title="Remove photo"
                  >
                    ✕
                  </button>
                </div>
              ))}
            </div>

            {formData.photos.length < 5 && (
              <div className="flex gap-2">
                <div className="flex-1">
                  <input
                    data-testid="dish-photo-file-input"
                    type="file"
                    multiple
                    accept="image/*"
                    onChange={handlePhotoFileUpload}
                    className="border rounded px-3 py-2 w-full text-sm"
                  />
                </div>
              </div>
            )}

            {formData.photos.length < 5 && (
              <div className="mt-2 flex gap-2">
                <input
                  data-testid="dish-photo-url"
                  type="text"
                  placeholder="Or paste image URL..."
                  onKeyPress={(e) => {
                    if (e.key === 'Enter') {
                      const input = e.currentTarget;
                      handlePhotoUrlAdd(input.value);
                      input.value = '';
                    }
                  }}
                  className="flex-1 border rounded px-3 py-2 text-sm"
                />
                <button
                  data-testid="dish-photo-add-url"
                  type="button"
                  onClick={(e) => {
                    const input = (e.currentTarget.previousSibling as HTMLInputElement);
                    handlePhotoUrlAdd(input.value);
                    input.value = '';
                  }}
                  className="bg-blue-500 hover:bg-blue-700 text-white px-4 py-2 rounded text-sm"
                >
                  Add URL
                </button>
              </div>
            )}
          </div>

          <div className="grid grid-cols-2 gap-4 mb-4">
            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Category *
              </label>
              <select
                data-testid="dish-category"
                name="category"
                value={formData.category}
                onChange={handleChange}
                className="w-full border rounded px-3 py-2"
              >
                <option value="">No category (use macro from name)</option>
                {Object.values(DishCategory).map((cat) => (
                  <option key={cat} value={cat}>
                    {cat}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Portion Size (g) *
              </label>
              <input
                data-testid="dish-portion"
                type="text"
                inputMode="decimal"
                name="portionSize"
                value={formData.portionSize}
                onChange={handleChange}
                required
                placeholder="100"
                className="w-full border rounded px-3 py-2"
              />
            </div>
          </div>
        </div>

        {/* Ingredients Section */}
        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-4">Ingredients</h2>

          <div className="flex gap-2 mb-4">
            <select
              data-testid="ingredient-product"
              value={selectedProductId}
              onChange={(e) => setSelectedProductId(e.target.value ? parseInt(e.target.value) : '')}
              className="flex-1 border rounded px-3 py-2"
            >
              <option value="">Select a product...</option>
              {products.map((product) => (
                <option key={product.id} value={product.id}>
                  {product.name}
                </option>
              ))}
            </select>

            <input
              data-testid="ingredient-amount"
              type="text"
              inputMode="decimal"
              placeholder="Quantity (g)"
              value={selectedQuantity}
              onChange={(e) => setSelectedQuantity(e.target.value)}
              className="w-24 border rounded px-3 py-2"
            />

            <button
              data-testid="add-ingredient-button"
              type="button"
              onClick={handleAddIngredient}
              className="bg-green-500 hover:bg-green-700 text-white font-bold py-2 px-4 rounded"
            >
              Add
            </button>
          </div>

          <div className="bg-gray-50 rounded p-4">
            {formData.ingredients.length === 0 ? (
              <p className="text-gray-500 text-center py-4">No ingredients added yet</p>
            ) : (
              <ul className="space-y-2">
                {formData.ingredients.map((ing, index) => (
                  <li
                    key={index}
                    className="flex justify-between items-center bg-white p-3 rounded border"
                  >
                    <span>
                      {ing.productName} - {ing.quantityGrams}g
                    </span>
                    <button
                      type="button"
                      onClick={() => handleRemoveIngredient(index)}
                      className="text-red-500 hover:text-red-700 font-bold"
                    >
                      ×
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </div>

          <button
            data-testid="dish-auto-calculate"
            type="button"
            onClick={handleAutoCalculate}
            className="mt-4 bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
          >
            Auto-Calculate Nutrition
          </button>
        </div>

        {/* Nutrition Section */}
        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-4">Nutrition (per portion)</h2>

          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Calories *
              </label>
              <input
                data-testid="dish-calories"
                type="text"
                inputMode="decimal"
                name="caloriesPerPortion"
                value={formData.caloriesPerPortion}
                onChange={handleChange}
                required
                placeholder="0.0"
                className="w-full border rounded px-3 py-2"
              />
            </div>

            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Proteins (g) *
              </label>
              <input
                data-testid="dish-proteins"
                type="text"
                inputMode="decimal"
                name="proteinsPerPortion"
                value={formData.proteinsPerPortion}
                onChange={handleChange}
                required
                placeholder="0.0"
                className="w-full border rounded px-3 py-2"
              />
            </div>

            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Fats (g) *
              </label>
              <input
                data-testid="dish-fats"
                type="text"
                inputMode="decimal"
                name="fatsPerPortion"
                value={formData.fatsPerPortion}
                onChange={handleChange}
                required
                min="0"
                step="0.1"
                className="w-full border rounded px-3 py-2"
              />
            </div>

            <div>
              <label className="block text-gray-700 text-sm font-bold mb-2">
                Carbs (g) *
              </label>
              <input
                data-testid="dish-carbs"
                type="text"
                inputMode="decimal"
                name="carbsPerPortion"
                value={formData.carbsPerPortion}
                onChange={handleChange}
                required
                placeholder="0.0"
                className="w-full border rounded px-3 py-2"
              />
            </div>
          </div>
        </div>

        {/* Flags Section */}
        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-4">Flags</h2>
          <div className="flex gap-4">
            <label className="flex items-center">
              <input
                data-testid="dish-vegan"
                type="checkbox"
                name="vegan"
                checked={formData.vegan}
                onChange={handleChange}
                disabled={!availableFlags.vegan}
                className="mr-2 disabled:opacity-50 disabled:cursor-not-allowed"
              />
              <span className={!availableFlags.vegan ? 'text-gray-400' : ''}>
                Vegan {!availableFlags.vegan && '(not available)'}
              </span>
            </label>
            <label className="flex items-center">
              <input
                data-testid="dish-no-gluten"
                type="checkbox"
                name="noGluten"
                checked={formData.noGluten}
                onChange={handleChange}
                disabled={!availableFlags.noGluten}
                className="mr-2 disabled:opacity-50 disabled:cursor-not-allowed"
              />
              <span className={!availableFlags.noGluten ? 'text-gray-400' : ''}>
                No Gluten {!availableFlags.noGluten && '(not available)'}
              </span>
            </label>
            <label className="flex items-center">
              <input
                data-testid="dish-no-sugar"
                type="checkbox"
                name="noSugar"
                checked={formData.noSugar}
                onChange={handleChange}
                disabled={!availableFlags.noSugar}
                className="mr-2 disabled:opacity-50 disabled:cursor-not-allowed"
              />
              <span className={!availableFlags.noSugar ? 'text-gray-400' : ''}>
                No Sugar {!availableFlags.noSugar && '(not available)'}
              </span>
            </label>
          </div>
        </div>

        <div className="flex gap-4">
          <button
            data-testid="dish-submit"
            type="submit"
            className="flex-1 bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
          >
            {id ? 'Update Dish' : 'Create Dish'}
          </button>
          <button
            data-testid="dish-cancel"
            type="button"
            onClick={() => navigate('/dishes')}
            className="flex-1 bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-4 rounded"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  );
};



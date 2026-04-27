import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useProducts } from '../../hooks/useProducts';
import type { CreateProductRequest, Product } from '../../types';
import { ProductCategory, CookingNeed } from '../../types';
import { Loading, ErrorMessage, SuccessMessage } from '../shared/Messages';

const formatDateTime = (value: string): string => {
  return new Date(value).toLocaleString();
};

export const ProductForm: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { loading, error, fetchProduct, createProduct, updateProduct } = useProducts();
  const [success, setSuccess] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [auditInfo, setAuditInfo] = useState<Pick<Product, 'createdAt' | 'updatedAt'> | null>(null);
  const [formData, setFormData] = useState<CreateProductRequest>({
    name: '',
    photos: [],
    caloriesPer100g: 0,
    proteinsPer100g: 0,
    fatsPer100g: 0,
    carbsPer100g: 0,
    compositionText: null,
    category: ProductCategory.VEGETABLES,
    cookingNeed: CookingNeed.READY_TO_EAT,
    vegan: false,
    noGluten: false,
    noSugar: false,
  });
  const wasEdited = Boolean(
    auditInfo?.updatedAt &&
      new Date(auditInfo.updatedAt).getTime() !== new Date(auditInfo.createdAt).getTime()
  );

  useEffect(() => {
    if (id) {
      const load = async () => {
        try {
          const product = await fetchProduct(parseInt(id));
          setAuditInfo({
            createdAt: product.createdAt,
            updatedAt: product.updatedAt,
          });
          setFormData({
            name: product.name,
            photos: product.photos,
            caloriesPer100g: product.caloriesPer100g,
            proteinsPer100g: product.proteinsPer100g,
            fatsPer100g: product.fatsPer100g,
            carbsPer100g: product.carbsPer100g,
            compositionText: product.compositionText,
            category: product.category,
            cookingNeed: product.cookingNeed,
            vegan: product.vegan,
            noGluten: product.noGluten,
            noSugar: product.noSugar,
          });
        } catch (err) {
          console.error('Failed to load product:', err);
        }
      };
      load();
    }
  }, [id, fetchProduct]);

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
    } else if (['caloriesPer100g', 'proteinsPer100g', 'fatsPer100g', 'carbsPer100g'].includes(name)) {
      setFormData({
        ...formData,
        [name]: parseFloat(value) || 0,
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

    const newPhotos = [...formData.photos];
    for (let i = 0; i < files.length && newPhotos.length < 5; i++) {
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

    const proteins = Number(formData.proteinsPer100g || 0);
    const fats = Number(formData.fatsPer100g || 0);
    const carbs = Number(formData.carbsPer100g || 0);

    if (proteins > 100 || fats > 100 || carbs > 100) {
      setFormError('Proteins, fats and carbs must each be <= 100.');
      return;
    }
    if (proteins + fats + carbs > 100) {
      setFormError('Sum of proteins, fats and carbs must be <= 100.');
      return;
    }

    try {
      if (id) {
        await updateProduct(parseInt(id), formData);
      } else {
        await createProduct(formData);
      }
      setSuccess(true);
      setTimeout(() => {
        navigate('/products');
      }, 1500);
    } catch (err) {
      console.error('Form submission error:', err);
    }
  };

  if (loading && id) {
    return <Loading message="Loading product..." />;
  }

  return (
    <div className="p-6 max-w-2xl mx-auto">
      <h1 className="text-3xl font-bold mb-6">
        {id ? 'Edit Product' : 'Create Product'}
      </h1>

      {error && <ErrorMessage message={error} />}
      {formError && <ErrorMessage message={formError} />}
      {success && <SuccessMessage message="Product saved successfully!" />}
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

      <form data-testid="product-form" onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-6">
        <div className="mb-4">
          <label className="block text-gray-700 text-sm font-bold mb-2">
            Name *
          </label>
          <input
            data-testid="product-name"
            type="text"
            name="name"
            value={formData.name}
            onChange={handleChange}
            required
            minLength={2}
            className="w-full border rounded px-3 py-2"
          />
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
                  data-testid="product-photo-file-input"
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
                data-testid="product-photo-url"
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
                data-testid="product-photo-add-url"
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

        <div className="mb-4">
          <label className="block text-gray-700 text-sm font-bold mb-2">
            Composition Text
          </label>
          <textarea
            data-testid="product-composition"
            name="compositionText"
            value={formData.compositionText || ''}
            onChange={handleChange}
            className="w-full border rounded px-3 py-2 h-24"
          />
        </div>

        <div className="grid grid-cols-2 gap-4 mb-4">
          <div>
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Category *
            </label>
            <select
              data-testid="product-category"
              name="category"
              value={formData.category}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
            >
              {Object.values(ProductCategory).map((cat) => (
                <option key={cat} value={cat}>
                  {cat}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Cooking Need *
            </label>
            <select
              data-testid="product-cooking-need"
              name="cookingNeed"
              value={formData.cookingNeed}
              onChange={handleChange}
              required
              className="w-full border rounded px-3 py-2"
            >
              {Object.values(CookingNeed).map((need) => (
                <option key={need} value={need}>
                  {need}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
          <div>
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Calories (per 100g) *
            </label>
            <input
              data-testid="product-kcal"
              type="text"
              inputMode="decimal"
              name="caloriesPer100g"
              value={formData.caloriesPer100g}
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
              data-testid="product-protein"
              type="text"
              inputMode="decimal"
              name="proteinsPer100g"
              value={formData.proteinsPer100g}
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
              data-testid="product-fat"
              type="text"
              inputMode="decimal"
              name="fatsPer100g"
              value={formData.fatsPer100g}
              onChange={handleChange}
              required
              placeholder="0.0"
              className="w-full border rounded px-3 py-2"
            />
          </div>

          <div>
            <label className="block text-gray-700 text-sm font-bold mb-2">
              Carbs (g) *
            </label>
            <input
              data-testid="product-carbs"
              type="text"
              inputMode="decimal"
              name="carbsPer100g"
              value={formData.carbsPer100g}
              onChange={handleChange}
              required
              placeholder="0.0"
              className="w-full border rounded px-3 py-2"
            />
          </div>
        </div>

        <div className="mb-4">
          <label className="block text-gray-700 text-sm font-bold mb-2">
            Flags
          </label>
          <div className="flex gap-4">
            <label className="flex items-center">
              <input
                data-testid="product-vegan"
                type="checkbox"
                name="vegan"
                checked={formData.vegan}
                onChange={handleChange}
                className="mr-2"
              />
              Vegan
            </label>
            <label className="flex items-center">
              <input
                data-testid="product-no-gluten"
                type="checkbox"
                name="noGluten"
                checked={formData.noGluten}
                onChange={handleChange}
                className="mr-2"
              />
              No Gluten
            </label>
            <label className="flex items-center">
              <input
                data-testid="product-no-sugar"
                type="checkbox"
                name="noSugar"
                checked={formData.noSugar}
                onChange={handleChange}
                className="mr-2"
              />
              No Sugar
            </label>
          </div>
        </div>

        <div className="flex gap-4">
          <button
            data-testid="product-submit"
            type="submit"
            className="flex-1 bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
          >
            {id ? 'Update Product' : 'Create Product'}
          </button>
          <button
            data-testid="product-cancel"
            type="button"
            onClick={() => navigate('/products')}
            className="flex-1 bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-4 rounded"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  );
};

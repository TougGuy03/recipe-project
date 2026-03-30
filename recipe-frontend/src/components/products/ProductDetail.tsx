import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useProducts } from '../../hooks/useProducts';
import type { Product } from '../../types';
import { Loading, ErrorMessage } from '../shared/Messages';

const formatDateTime = (value: string | null): string => {
  if (!value) {
    return 'Not edited yet';
  }
  return new Date(value).toLocaleString();
};

export const ProductDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { loading, error, fetchProduct } = useProducts();
  const [product, setProduct] = useState<Product | null>(null);

  useEffect(() => {
    const load = async () => {
      try {
        if (id) {
          const data = await fetchProduct(parseInt(id));
          setProduct(data);
        }
      } catch (err) {
        console.error('Failed to load product:', err);
      }
    };
    load();
  }, [id, fetchProduct]);

  if (loading) {
    return <Loading message="Loading product..." />;
  }

  if (error) {
    return <ErrorMessage message={error} />;
  }

  if (!product) {
    return <div className="p-6 text-center text-gray-500">Product not found</div>;
  }

  return (
    <div className="p-6 max-w-4xl mx-auto">
      <button
        onClick={() => navigate('/products')}
        className="text-blue-500 hover:text-blue-700 mb-6"
      >
        ← Back to Products
      </button>

      <div className="bg-white rounded-lg shadow p-8">
        {product.photos && product.photos.length > 0 && (
          <img
            src={product.photos[0]}
            alt={product.name}
            className="w-full h-96 object-cover rounded mb-6"
          />
        )}

        <h1 className="text-4xl font-bold mb-4">{product.name}</h1>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mb-6">
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Calories</div>
            <div className="text-2xl font-bold">{product.caloriesPer100g} kcal</div>
            <div className="text-xs text-gray-500">per 100g</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Proteins</div>
            <div className="text-2xl font-bold">{product.proteinsPer100g}g</div>
            <div className="text-xs text-gray-500">per 100g</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Fats</div>
            <div className="text-2xl font-bold">{product.fatsPer100g}g</div>
            <div className="text-xs text-gray-500">per 100g</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Carbs</div>
            <div className="text-2xl font-bold">{product.carbsPer100g}g</div>
            <div className="text-xs text-gray-500">per 100g</div>
          </div>
        </div>

        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-2">Details</h2>
          <dl className="grid grid-cols-2 gap-4">
            <div>
              <dt className="font-semibold text-gray-600">Category</dt>
              <dd>{product.category}</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Cooking Need</dt>
              <dd>{product.cookingNeed}</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Created At</dt>
              <dd>{formatDateTime(product.createdAt)}</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Updated At</dt>
              <dd>{formatDateTime(product.updatedAt)}</dd>
            </div>
            {product.compositionText && (
              <div className="col-span-2">
                <dt className="font-semibold text-gray-600">Composition</dt>
                <dd>{product.compositionText}</dd>
              </div>
            )}
          </dl>
        </div>

        <div className="mb-6 flex gap-2 flex-wrap">
          {product.vegan && (
            <span className="bg-green-100 text-green-800 px-3 py-1 rounded">
              Vegan
            </span>
          )}
          {product.noGluten && (
            <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded">
              No Gluten
            </span>
          )}
          {product.noSugar && (
            <span className="bg-yellow-100 text-yellow-800 px-3 py-1 rounded">
              No Sugar
            </span>
          )}
        </div>

        <div className="flex gap-4">
          <button
            onClick={() => navigate(`/products/${product.id}/edit`)}
            className="bg-yellow-500 hover:bg-yellow-700 text-white font-bold py-2 px-6 rounded"
          >
            Edit
          </button>
          <button
            onClick={() => navigate('/products')}
            className="bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-6 rounded"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
};

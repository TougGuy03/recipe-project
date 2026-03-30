import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDishes } from '../../hooks/useDishes';
import type { Dish } from '../../types';
import { Loading, ErrorMessage } from '../shared/Messages';

const formatDateTime = (value: string | null): string => {
  if (!value) {
    return 'Not edited yet';
  }
  return new Date(value).toLocaleString();
};

export const DishDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { loading, error, fetchDish } = useDishes();
  const [dish, setDish] = useState<Dish | null>(null);

  useEffect(() => {
    const load = async () => {
      try {
        if (id) {
          const data = await fetchDish(parseInt(id));
          setDish(data);
        }
      } catch (err) {
        console.error('Failed to load dish:', err);
      }
    };
    load();
  }, [id, fetchDish]);

  if (loading) {
    return <Loading message="Loading dish..." />;
  }

  if (error) {
    return <ErrorMessage message={error} />;
  }

  if (!dish) {
    return <div className="p-6 text-center text-gray-500">Dish not found</div>;
  }

  return (
    <div className="p-6 max-w-4xl mx-auto">
      <button
        onClick={() => navigate('/dishes')}
        className="text-blue-500 hover:text-blue-700 mb-6"
      >
        ← Back to Dishes
      </button>

      <div className="bg-white rounded-lg shadow p-8">
        {dish.photos && dish.photos.length > 0 && (
          <img
            src={dish.photos[0]}
            alt={dish.name}
            className="w-full h-96 object-cover rounded mb-6"
          />
        )}

        <h1 className="text-4xl font-bold mb-4">{dish.name}</h1>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mb-6">
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Calories</div>
            <div className="text-2xl font-bold">{dish.caloriesPerPortion} kcal</div>
            <div className="text-xs text-gray-500">per portion</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Proteins</div>
            <div className="text-2xl font-bold">{dish.proteinsPerPortion}g</div>
            <div className="text-xs text-gray-500">per portion</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Fats</div>
            <div className="text-2xl font-bold">{dish.fatsPerPortion}g</div>
            <div className="text-xs text-gray-500">per portion</div>
          </div>
          <div className="bg-gray-100 p-4 rounded">
            <div className="text-gray-600 text-sm">Carbs</div>
            <div className="text-2xl font-bold">{dish.carbsPerPortion}g</div>
            <div className="text-xs text-gray-500">per portion</div>
          </div>
        </div>

        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-2">Details</h2>
          <dl className="grid grid-cols-2 gap-4">
            <div>
              <dt className="font-semibold text-gray-600">Category</dt>
              <dd>{dish.category}</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Portion Size</dt>
              <dd>{dish.portionSize}g</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Created At</dt>
              <dd>{formatDateTime(dish.createdAt)}</dd>
            </div>
            <div>
              <dt className="font-semibold text-gray-600">Updated At</dt>
              <dd>{formatDateTime(dish.updatedAt)}</dd>
            </div>
          </dl>
        </div>

        <div className="mb-6 flex gap-2 flex-wrap">
          {dish.vegan && (
            <span className="bg-green-100 text-green-800 px-3 py-1 rounded">
              Vegan
            </span>
          )}
          {dish.noGluten && (
            <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded">
              No Gluten
            </span>
          )}
          {dish.noSugar && (
            <span className="bg-yellow-100 text-yellow-800 px-3 py-1 rounded">
              No Sugar
            </span>
          )}
        </div>

        <div className="mb-6">
          <h2 className="text-xl font-semibold mb-4">Ingredients</h2>
          <div className="grid gap-2">
            {dish.ingredients && dish.ingredients.length > 0 ? (
              dish.ingredients.map((ingredient: any, index: number) => (
                <div
                  key={index}
                  className="flex justify-between items-center bg-gray-50 p-3 rounded border"
                >
                  <span>{ingredient.productName}</span>
                  <span className="font-semibold">{ingredient.quantityGrams}g</span>
                </div>
              ))
            ) : (
              <p className="text-gray-500">No ingredients</p>
            )}
          </div>
        </div>

        <div className="flex gap-4">
          <button
            onClick={() => navigate(`/dishes/${dish.id}/edit`)}
            className="bg-yellow-500 hover:bg-yellow-700 text-white font-bold py-2 px-6 rounded"
          >
            Edit
          </button>
          <button
            onClick={() => navigate('/dishes')}
            className="bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-6 rounded"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
};

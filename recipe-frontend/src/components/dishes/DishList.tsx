import { useState, useEffect, useMemo } from 'react';
import { Link } from 'react-router-dom';
import { useDishes } from '../../hooks/useDishes';
import type { Dish } from '../../types';
import { DishCategory } from '../../types';
import { Loading, ErrorMessage } from '../shared/Messages';

export const DishList: React.FC = () => {
  const { dishes, loading, error, fetchDishes, deleteDish } = useDishes();
  const [filters, setFilters] = useState({
    category: undefined as DishCategory | undefined,
    vegan: undefined as boolean | undefined,
    noGluten: undefined as boolean | undefined,
    noSugar: undefined as boolean | undefined,
    search: '',
    sortBy: 'name',
    sortDir: 'asc' as 'asc' | 'desc',
  });

  useEffect(() => {
    fetchDishes(filters);
  }, []);

  const sortedDishes = useMemo(() => {
    const direction = filters.sortDir === 'asc' ? 1 : -1;
    return [...dishes].sort((a, b) => {
      switch (filters.sortBy) {
        case 'calories':
          return (a.caloriesPerPortion - b.caloriesPerPortion) * direction;
        case 'proteins':
          return (a.proteinsPerPortion - b.proteinsPerPortion) * direction;
        case 'fats':
          return (a.fatsPerPortion - b.fatsPerPortion) * direction;
        case 'carbs':
          return (a.carbsPerPortion - b.carbsPerPortion) * direction;
        case 'portion':
          return (a.portionSize - b.portionSize) * direction;
        case 'name':
        default:
          return a.name.localeCompare(b.name) * direction;
      }
    });
  }, [dishes, filters.sortBy, filters.sortDir]);

  const handleFilterChange = async (nextFilters = filters) => {
    try {
      await fetchDishes(nextFilters);
    } catch (err) {
      console.error('Failed to fetch dishes:', err);
    }
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this dish?')) {
      try {
        await deleteDish(id);
        await fetchDishes(filters);
      } catch (err) {
        console.error('Failed to delete dish:', err);
      }
    }
  };

  return (
    <div className="p-6">
      <div className="mb-6">
        <h1 className="text-3xl font-bold mb-6">Dishes</h1>
        <Link
          data-testid="dish-create-link"
          to="/dishes/create"
          className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
        >
          Create Dish
        </Link>
      </div>

      {error && <ErrorMessage message={error} />}

      {/* Filters */}
      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <h2 className="text-lg font-semibold mb-4">Filters</h2>
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <input
            type="text"
            placeholder="Search by name..."
            value={filters.search}
            onChange={(e) => {
              setFilters({ ...filters, search: e.target.value });
            }}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                e.preventDefault();
                handleFilterChange({ ...filters, search: e.currentTarget.value });
              }
            }}
            onBlur={(e) => handleFilterChange({ ...filters, search: e.target.value })}
            className="border rounded px-3 py-2"
          />

          <select
            value={filters.category || ''}
            onChange={(e) => {
              const nextFilters = {
                ...filters,
                category: (e.target.value as DishCategory) || undefined,
              };
              setFilters(nextFilters);
              handleFilterChange(nextFilters);
            }}
            className="border rounded px-3 py-2"
          >
            <option value="">All Categories</option>
            {Object.values(DishCategory).map((cat) => (
              <option key={cat} value={cat}>
                {cat}
              </option>
            ))}
          </select>

          <select
            value={filters.sortBy}
            onChange={(e) => {
              const nextFilters = {
                ...filters,
                sortBy: e.target.value,
              };
              setFilters(nextFilters);
              handleFilterChange(nextFilters);
            }}
            className="border rounded px-3 py-2"
          >
            <option value="name">Sort by Name</option>
            <option value="calories">Sort by Calories</option>
            <option value="proteins">Sort by Proteins</option>
            <option value="fats">Sort by Fats</option>
            <option value="carbs">Sort by Carbs</option>
            <option value="portion">Sort by Portion Size</option>
          </select>

          <select
            value={filters.sortDir}
            onChange={(e) => {
              const nextFilters = {
                ...filters,
                sortDir: e.target.value as 'asc' | 'desc',
              };
              setFilters(nextFilters);
              handleFilterChange(nextFilters);
            }}
            className="border rounded px-3 py-2"
          >
            <option value="asc">Ascending</option>
            <option value="desc">Descending</option>
          </select>
        </div>

        <div className="mt-4 flex gap-4">
          <label className="flex items-center">
            <input
              type="checkbox"
              checked={filters.vegan === true}
              onChange={(e) => {
                const nextFilters = {
                  ...filters,
                  vegan: e.target.checked ? true : undefined,
                };
                setFilters(nextFilters);
                handleFilterChange(nextFilters);
              }}
              className="mr-2"
            />
            Vegan
          </label>
          <label className="flex items-center">
            <input
              type="checkbox"
              checked={filters.noGluten === true}
              onChange={(e) => {
                const nextFilters = {
                  ...filters,
                  noGluten: e.target.checked ? true : undefined,
                };
                setFilters(nextFilters);
                handleFilterChange(nextFilters);
              }}
              className="mr-2"
            />
            No Gluten
          </label>
          <label className="flex items-center">
            <input
              type="checkbox"
              checked={filters.noSugar === true}
              onChange={(e) => {
                const nextFilters = {
                  ...filters,
                  noSugar: e.target.checked ? true : undefined,
                };
                setFilters(nextFilters);
                handleFilterChange(nextFilters);
              }}
              className="mr-2"
            />
            No Sugar
          </label>
        </div>
      </div>

      {/* Dishes List */}
      {loading ? (
        <Loading message="Loading dishes..." />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {sortedDishes.map((dish) => (
            <DishCard
              key={dish.id}
              dish={dish}
              onDelete={() => handleDelete(dish.id)}
            />
          ))}
        </div>
      )}

      {!loading && dishes.length === 0 && (
        <div className="text-center text-gray-500 py-8">
          No dishes found
        </div>
      )}
    </div>
  );
};

interface DishCardProps {
  dish: Dish;
  onDelete: () => void;
}

const DishCard: React.FC<DishCardProps> = ({ dish, onDelete }) => {
  return (
    <div data-testid={`dish-card-${dish.id}`} className="bg-white rounded-lg shadow p-6">
      {dish.photos && dish.photos.length > 0 && (
        <img
          src={dish.photos[0]}
          alt={dish.name}
          className="w-full h-48 object-cover rounded mb-4"
        />
      )}
      <h3 data-testid="dish-card-name" className="text-xl font-semibold mb-2">{dish.name}</h3>
      <p className="text-gray-600 mb-4">{dish.category}</p>

      <div className="grid grid-cols-2 gap-2 mb-4 text-sm">
        <div>
          <span className="font-semibold">Calories:</span>{' '}
          {dish.caloriesPerPortion} kcal
        </div>
        <div>
          <span className="font-semibold">Portion:</span> {dish.portionSize}g
        </div>
        <div>
          <span className="font-semibold">Proteins:</span>{' '}
          {dish.proteinsPerPortion}g
        </div>
        <div>
          <span className="font-semibold">Fats:</span> {dish.fatsPerPortion}g
        </div>
      </div>

      <div className="flex gap-2 mb-4 flex-wrap">
        {dish.vegan && (
          <span className="bg-green-100 text-green-800 text-xs px-2 py-1 rounded">
            Vegan
          </span>
        )}
        {dish.noGluten && (
          <span className="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded">
            No Gluten
          </span>
        )}
        {dish.noSugar && (
          <span className="bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded">
            No Sugar
          </span>
        )}
      </div>

      <div className="flex gap-2">
        <Link
          data-testid="dish-details"
          to={`/dishes/${dish.id}`}
          className="flex-1 bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded text-center"
        >
          View
        </Link>
        <Link
          data-testid="dish-edit"
          to={`/dishes/${dish.id}/edit`}
          className="flex-1 bg-yellow-500 hover:bg-yellow-700 text-white font-bold py-2 px-4 rounded text-center"
        >
          Edit
        </Link>
        <button
          data-testid="dish-delete"
          onClick={onDelete}
          className="flex-1 bg-red-500 hover:bg-red-700 text-white font-bold py-2 px-4 rounded"
        >
          Delete
        </button>
      </div>
    </div>
  );
};

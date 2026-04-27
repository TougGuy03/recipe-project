import { useState, useEffect, useMemo } from 'react';
import { Link } from 'react-router-dom';
import { useProducts } from '../../hooks/useProducts';
import type { Product } from '../../types';
import { ProductCategory, CookingNeed } from '../../types';
import { Loading, ErrorMessage } from '../shared/Messages';

export const ProductList: React.FC = () => {
  const { products, loading, error, fetchProducts, deleteProduct } = useProducts();
  const [filters, setFilters] = useState({
    category: undefined as ProductCategory | undefined,
    cookingNeed: undefined as CookingNeed | undefined,
    vegan: undefined as boolean | undefined,
    noGluten: undefined as boolean | undefined,
    noSugar: undefined as boolean | undefined,
    search: '',
    sortBy: 'name',
    sortDir: 'asc' as 'asc' | 'desc',
  });

  useEffect(() => {
    fetchProducts(filters);
  }, []);

  const sortedProducts = useMemo(() => {
    const direction = filters.sortDir === 'asc' ? 1 : -1;
    return [...products].sort((a, b) => {
      switch (filters.sortBy) {
        case 'calories':
          return (a.caloriesPer100g - b.caloriesPer100g) * direction;
        case 'proteins':
          return (a.proteinsPer100g - b.proteinsPer100g) * direction;
        case 'fats':
          return (a.fatsPer100g - b.fatsPer100g) * direction;
        case 'carbs':
          return (a.carbsPer100g - b.carbsPer100g) * direction;
        case 'name':
        default:
          return a.name.localeCompare(b.name) * direction;
      }
    });
  }, [products, filters.sortBy, filters.sortDir]);

  const handleFilterChange = async (nextFilters = filters) => {
    try {
      await fetchProducts(nextFilters);
    } catch (err) {
      console.error('Failed to fetch products:', err);
    }
  };

  const handleDelete = async (id: number) => {
    if (window.confirm('Are you sure you want to delete this product?')) {
      try {
        await deleteProduct(id);
        await fetchProducts(filters);
      } catch (err) {
        console.error('Failed to delete product:', err);
      }
    }
  };

  return (
    <div className="p-6">
      <div className="mb-6">
        <h1 className="text-3xl font-bold mb-6">Products</h1>
        <Link
          data-testid="product-create-link"
          to="/products/create"
          className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded"
        >
          Create Product
        </Link>
      </div>

      {error && <ErrorMessage message={error} />}

      {/* Filters */}
      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <h2 className="text-lg font-semibold mb-4">Filters</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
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
                category: (e.target.value as ProductCategory) || undefined,
              };
              setFilters(nextFilters);
              handleFilterChange(nextFilters);
            }}
            className="border rounded px-3 py-2"
          >
            <option value="">All Categories</option>
            {Object.values(ProductCategory).map((cat) => (
              <option key={cat} value={cat}>
                {cat}
              </option>
            ))}
          </select>

          <select
            value={filters.cookingNeed || ''}
            onChange={(e) => {
              const nextFilters = {
                ...filters,
                cookingNeed: (e.target.value as CookingNeed) || undefined,
              };
              setFilters(nextFilters);
              handleFilterChange(nextFilters);
            }}
            className="border rounded px-3 py-2"
          >
            <option value="">All Cooking Needs</option>
            {Object.values(CookingNeed).map((need) => (
              <option key={need} value={need}>
                {need}
              </option>
            ))}
          </select>

          <select
            value={filters.sortBy}
            onChange={(e) => {
              const nextFilters = { ...filters, sortBy: e.target.value };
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

      {/* Products List */}
      {loading ? (
        <Loading message="Loading products..." />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {sortedProducts.map((product) => (
            <ProductCard
              key={product.id}
              product={product}
              onDelete={() => handleDelete(product.id)}
            />
          ))}
        </div>
      )}

      {!loading && products.length === 0 && (
        <div className="text-center text-gray-500 py-8">
          No products found
        </div>
      )}
    </div>
  );
};

interface ProductCardProps {
  product: Product;
  onDelete: () => void;
}

const ProductCard: React.FC<ProductCardProps> = ({ product, onDelete }) => {
  return (
    <div data-testid={`product-card-${product.id}`} className="bg-white rounded-lg shadow p-6">
      {product.photos && product.photos.length > 0 && (
        <img
          src={product.photos[0]}
          alt={product.name}
          className="w-full h-48 object-cover rounded mb-4"
        />
      )}
      <h3 data-testid="product-card-name" className="text-xl font-semibold mb-2">{product.name}</h3>
      <p className="text-gray-600 mb-4">{product.category}</p>

      <div className="grid grid-cols-2 gap-2 mb-4 text-sm">
        <div>
          <span className="font-semibold">Calories:</span> {product.caloriesPer100g}
          kcal
        </div>
        <div>
          <span className="font-semibold">Proteins:</span>{' '}
          {product.proteinsPer100g}g
        </div>
        <div>
          <span className="font-semibold">Fats:</span> {product.fatsPer100g}g
        </div>
        <div>
          <span className="font-semibold">Carbs:</span> {product.carbsPer100g}g
        </div>
      </div>

      <div className="flex gap-2 mb-4 flex-wrap">
        {product.vegan && (
          <span className="bg-green-100 text-green-800 text-xs px-2 py-1 rounded">
            Vegan
          </span>
        )}
        {product.noGluten && (
          <span className="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded">
            No Gluten
          </span>
        )}
        {product.noSugar && (
          <span className="bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded">
            No Sugar
          </span>
        )}
      </div>

      <div className="flex gap-2">
        <Link
          data-testid="product-details"
          to={`/products/${product.id}`}
          className="flex-1 bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded text-center"
        >
          View
        </Link>
        <Link
          data-testid="product-edit"
          to={`/products/${product.id}/edit`}
          className="flex-1 bg-yellow-500 hover:bg-yellow-700 text-white font-bold py-2 px-4 rounded text-center"
        >
          Edit
        </Link>
        <button
          data-testid="product-delete"
          onClick={onDelete}
          className="flex-1 bg-red-500 hover:bg-red-700 text-white font-bold py-2 px-4 rounded"
        >
          Delete
        </button>
      </div>
    </div>
  );
};

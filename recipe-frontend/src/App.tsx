import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import { ProductList } from './components/products/ProductList';
import { ProductForm } from './components/products/ProductForm';
import { ProductDetail } from './components/products/ProductDetail';
import { DishList } from './components/dishes/DishList';
import { DishForm } from './components/dishes/DishForm';
import { DishDetail } from './components/dishes/DishDetail';
import './App.css';

function App() {
  return (
    <Router>
      <div className="min-h-screen bg-gray-100">
        <nav className="bg-white shadow-md">
          <div className="max-w-6xl mx-auto px-6 py-4 flex justify-between items-center">
            <Link to="/" className="text-2xl font-bold text-blue-600">
              Recipe Book
            </Link>
            <div className="flex gap-6">
              <Link to="/products" className="text-gray-700 hover:text-blue-600 font-semibold">
                Products
              </Link>
              <Link to="/dishes" className="text-gray-700 hover:text-blue-600 font-semibold">
                Dishes
              </Link>
            </div>
          </div>
        </nav>

        <main>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/products" element={<ProductList />} />
            <Route path="/products/create" element={<ProductForm />} />
            <Route path="/products/:id" element={<ProductDetail />} />
            <Route path="/products/:id/edit" element={<ProductForm />} />
            <Route path="/dishes" element={<DishList />} />
            <Route path="/dishes/create" element={<DishForm />} />
            <Route path="/dishes/:id" element={<DishDetail />} />
            <Route path="/dishes/:id/edit" element={<DishForm />} />
          </Routes>
        </main>

        <footer className="bg-gray-800 text-white py-6 mt-12">
          <div className="max-w-6xl mx-auto text-center">
            <p>&copy; 2026 Recipe Book. All rights reserved.</p>
          </div>
        </footer>
      </div>
    </Router>
  );
}

const HomePage: React.FC = () => {
  return (
    <div className="max-w-6xl mx-auto px-6 py-12">
      <div className="bg-white rounded-lg shadow-lg p-12 text-center">
        <h1 className="text-4xl font-bold mb-6">Welcome to Recipe Book</h1>
        <p className="text-xl text-gray-600 mb-8">
          Manage your products and dishes with nutritional information
        </p>
        <div className="flex gap-6 justify-center">
          <Link
            to="/products"
            className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-3 px-6 rounded"
          >
            Manage Products
          </Link>
          <Link
            to="/dishes"
            className="bg-green-500 hover:bg-green-700 text-white font-bold py-3 px-6 rounded"
          >
            Manage Dishes
          </Link>
        </div>
      </div>
    </div>
  );
};

export default App;

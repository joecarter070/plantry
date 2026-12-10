import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import MealsPage from './pages/MealsPage';
import PlannerPage from './pages/PlannerPage';
import GroceryListPage from './pages/GroceryListPage';
import PantryPage from './pages/PantryPage';

/** Defines the application's routes, including the Demo 4 pantry page. */
export default function App() {
    return (
        <BrowserRouter>
            <Navbar />
            <main style={{ padding: '1rem' }}>
                <Routes>
                    <Route path="/" element={<Navigate to="/meals" replace />} />
                    <Route path="/login" element={<LoginPage />} />
                    <Route path="/meals" element={<MealsPage />} />
                    <Route path="/planner" element={<PlannerPage />} />
                    <Route path="/grocery-list" element={<GroceryListPage />} />
                    {/* Demo 4: inventory management route. */}
                    <Route path="/pantry" element={<PantryPage />} />
                </Routes>
            </main>
        </BrowserRouter>
    );
}

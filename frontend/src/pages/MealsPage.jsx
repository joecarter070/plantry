
import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';
import MealForm from '../components/MealForm';
import MealCard from '../components/MealCard';

export default function MealsPage() {
    const [meals, setMeals] = useState([]);
    const [ingredients, setIngredients] = useState([]);
    const [showMealForm, setShowMealForm] = useState(false);
    const [editingMeal, setEditingMeal] = useState(null);
    const [isSaving, setIsSaving] = useState(false);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const [ingredientForm, setIngredientForm] = useState({
        name: '',
        caloriesPer100g: '',
        proteinPer100g: '',
        carbsPer100g: '',
        fatPer100g: ''
    });

    const loadData = async () => {
        setLoading(true);
        setError('');

        try {
            const [mealResponse, ingredientResponse] =
                await Promise.all([
                    axiosClient.get('/meals'),
                    axiosClient.get('/ingredients')
                ]);

            setMeals(mealResponse.data);
            setIngredients(ingredientResponse.data);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to load meals and ingredients.'
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleIngredientChange = (event) => {
        const { name, value } = event.target;

        setIngredientForm(previous => ({
            ...previous,
            [name]: value
        }));
    };

    const handleAddIngredient = async (event) => {
        event.preventDefault();
        setError('');
        setSuccess('');

        const nutritionFields = [
            'caloriesPer100g',
            'proteinPer100g',
            'carbsPer100g',
            'fatPer100g'
        ];

        const hasInvalidValue = nutritionFields.some(field => {
            const value = ingredientForm[field];

            return value === '' ||
                !Number.isFinite(Number(value)) ||
                Number(value) < 0;
        });

        if (!ingredientForm.name.trim() || hasInvalidValue) {
            setError(
                'Enter an ingredient name and valid non-negative nutrition values.'
            );
            return;
        }

        try {
            const payload = {
                name: ingredientForm.name.trim(),
                caloriesPer100g: Number(ingredientForm.caloriesPer100g),
                proteinPer100g: Number(ingredientForm.proteinPer100g),
                carbsPer100g: Number(ingredientForm.carbsPer100g),
                fatPer100g: Number(ingredientForm.fatPer100g)
            };

            await axiosClient.post('/ingredients', payload);

            setIngredientForm({
                name: '',
                caloriesPer100g: '',
                proteinPer100g: '',
                carbsPer100g: '',
                fatPer100g: ''
            });

            setSuccess('Ingredient added successfully!');
            await loadData();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to add ingredient.'
            );
        }
    };

    const handleSaveMeal = async (mealData) => {
        setIsSaving(true);
        setError('');
        setSuccess('');

        try {
            if (editingMeal) {
                await axiosClient.put(
                    `/meals/${editingMeal.id}`,
                    mealData
                );

                setSuccess('Meal updated successfully!');
            } else {
                await axiosClient.post('/meals', mealData);

                setSuccess('Meal created successfully!');
            }

            setShowMealForm(false);
            setEditingMeal(null);

            await loadData();
        } catch (err) {
            throw new Error(
                err.response?.data?.message ||
                'Unable to save meal.'
            );
        } finally {
            setIsSaving(false);
        }
    };

    const handleEditMeal = (meal) => {
        setEditingMeal(meal);
        setShowMealForm(true);
        setError('');
        setSuccess('');
    };

    const handleDeleteMeal = async (mealId) => {
        const confirmed = window.confirm(
            'Are you sure you want to delete this meal?'
        );

        if (!confirmed) return;

        setError('');
        setSuccess('');

        try {
            await axiosClient.delete(`/meals/${mealId}`);

            setSuccess('Meal deleted successfully!');
            await loadData();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to delete meal.'
            );
        }
    };

    const openNewMealForm = () => {
        setEditingMeal(null);
        setShowMealForm(true);
        setError('');
        setSuccess('');
    };

    const closeMealForm = () => {
        setShowMealForm(false);
        setEditingMeal(null);
    };

    const styles = {
        page: {
            padding: '25px',
            maxWidth: '1000px',
            margin: '0 auto'
        },
        section: {
            background: '#202b3a',
            padding: '22px',
            borderRadius: '10px',
            margin: '20px 0',
            textAlign: 'left'
        },
        field: {
            display: 'block',
            width: '100%',
            padding: '10px',
            margin: '6px 0 14px',
            boxSizing: 'border-box',
            borderRadius: '5px'
        },
        button: {
            padding: '10px 16px',
            margin: '5px',
            cursor: 'pointer',
            borderRadius: '5px'
        },
        grid: {
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))',
            gap: '12px'
        }
    };

    return (
        <main style={styles.page}>
            <h1>Meal Management</h1>

            <p>
                Create meals, manage ingredients, and track
                nutritional information.
            </p>

            {error && (
                <p style={{ color: '#ff7777' }}>{error}</p>
            )}

            {success && (
                <p style={{ color: '#7ee2a8' }}>{success}</p>
            )}

            <section style={styles.section}>
                <h2>Ingredient Catalogue</h2>

                <p>
                    Add ingredients with their nutritional values
                    per 100 grams.
                </p>

                <form onSubmit={handleAddIngredient}>
                    <label htmlFor="ingredientName">
                        Ingredient Name
                    </label>

                    <input
                        id="ingredientName"
                        name="name"
                        value={ingredientForm.name}
                        onChange={handleIngredientChange}
                        placeholder="Example: Chicken Breast"
                        style={styles.field}
                        required
                    />

                    <div style={styles.grid}>
                        <div>
                            <label htmlFor="ingredientCalories">
                                Calories (kcal)
                            </label>
                            <input
                                id="ingredientCalories"
                                name="caloriesPer100g"
                                type="number"
                                min="0"
                                step="any"
                                value={ingredientForm.caloriesPer100g}
                                onChange={handleIngredientChange}
                                style={styles.field}
                                required
                            />
                        </div>

                        <div>
                            <label htmlFor="ingredientProtein">
                                Protein (g)
                            </label>
                            <input
                                id="ingredientProtein"
                                name="proteinPer100g"
                                type="number"
                                min="0"
                                step="any"
                                value={ingredientForm.proteinPer100g}
                                onChange={handleIngredientChange}
                                style={styles.field}
                                required
                            />
                        </div>

                        <div>
                            <label htmlFor="ingredientCarbs">
                                Carbohydrates (g)
                            </label>
                            <input
                                id="ingredientCarbs"
                                name="carbsPer100g"
                                type="number"
                                min="0"
                                step="any"
                                value={ingredientForm.carbsPer100g}
                                onChange={handleIngredientChange}
                                style={styles.field}
                                required
                            />
                        </div>

                        <div>
                            <label htmlFor="ingredientFat">
                                Fat (g)
                            </label>
                            <input
                                id="ingredientFat"
                                name="fatPer100g"
                                type="number"
                                min="0"
                                step="any"
                                value={ingredientForm.fatPer100g}
                                onChange={handleIngredientChange}
                                style={styles.field}
                                required
                            />
                        </div>
                    </div>

                    <button type="submit" style={styles.button}>
                        Add Ingredient
                    </button>
                </form>

                <h3>Available Ingredients ({ingredients.length})</h3>

                {ingredients.length === 0 ? (
                    <p>No ingredients have been added yet.</p>
                ) : (
                    <ul>
                        {ingredients.map(ingredient => (
                            <li key={ingredient.id}>
                                <strong>{ingredient.name}</strong>
                                {' — '}
                                {ingredient.caloriesPer100g} kcal per 100 g
                            </li>
                        ))}
                    </ul>
                )}
            </section>

            <section style={styles.section}>
                <h2>My Meals</h2>

                <button
                    type="button"
                    onClick={openNewMealForm}
                    style={styles.button}
                >
                    + Create New Meal
                </button>

                {showMealForm && (
                    <MealForm
                        availableIngredients={ingredients}
                        initialMeal={editingMeal}
                        onSubmit={handleSaveMeal}
                        onCancel={closeMealForm}
                        isSaving={isSaving}
                    />
                )}

                {loading ? (
                    <p>Loading meals...</p>
                ) : meals.length === 0 ? (
                    <p>
                        You haven't created any meals yet.
                        Add ingredients above, then create your first meal!
                    </p>
                ) : (
                    meals.map(meal => (
                        <MealCard
                            key={meal.id}
                            meal={meal}
                            onEdit={handleEditMeal}
                            onDelete={handleDeleteMeal}
                        />
                    ))
                )}
            </section>
        </main>
    );
}

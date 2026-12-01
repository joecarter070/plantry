
import { useEffect, useState } from 'react';

export default function MealForm({
    availableIngredients = [],
    initialMeal = null,
    onSubmit,
    onCancel,
    isSaving = false
}) {
    const [name, setName] = useState('');
    const [servings, setServings] = useState(1);
    const [selectedIngredient, setSelectedIngredient] = useState('');
    const [quantity, setQuantity] = useState('');
    const [ingredients, setIngredients] = useState([]);
    const [error, setError] = useState('');

    useEffect(() => {
        if (initialMeal) {
            setName(initialMeal.name || '');
            setServings(initialMeal.servings || 1);
            setIngredients(initialMeal.ingredients || []);
        } else {
            setName('');
            setServings(1);
            setIngredients([]);
        }
    }, [initialMeal]);

    const addIngredient = () => {
        setError('');

        const ingredient = availableIngredients.find(
            item => item.id === selectedIngredient
        );

        if (!ingredient) {
            setError('Please select an ingredient.');
            return;
        }

        const grams = Number(quantity);

        if (!Number.isFinite(grams) || grams <= 0) {
            setError('Please enter a valid quantity in grams.');
            return;
        }

        const existing = ingredients.find(
            item => item.ingredientId === ingredient.id
        );

        if (existing) {
            setError('This ingredient has already been added.');
            return;
        }

        setIngredients([
            ...ingredients,
            {
                ingredientId: ingredient.id,
                ingredientName: ingredient.name,
                quantityGrams: grams
            }
        ]);

        setSelectedIngredient('');
        setQuantity('');
    };

    const removeIngredient = (ingredientId) => {
        setIngredients(
            ingredients.filter(
                item => item.ingredientId !== ingredientId
            )
        );
    };

    const calculateNutrition = () => {
        return ingredients.reduce(
            (totals, mealIngredient) => {
                const ingredient = availableIngredients.find(
                    item => item.id === mealIngredient.ingredientId
                );

                if (!ingredient) return totals;

                const multiplier =
                    mealIngredient.quantityGrams / 100;

                totals.calories +=
                    (ingredient.caloriesPer100g || 0) * multiplier;

                totals.protein +=
                    (ingredient.proteinPer100g || 0) * multiplier;

                totals.carbs +=
                    (ingredient.carbsPer100g || 0) * multiplier;

                totals.fat +=
                    (ingredient.fatPer100g || 0) * multiplier;

                return totals;
            },
            {
                calories: 0,
                protein: 0,
                carbs: 0,
                fat: 0
            }
        );
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError('');

        if (!name.trim()) {
            setError('Please enter a meal name.');
            return;
        }

        if (!Number.isInteger(Number(servings)) || Number(servings) < 1) {
            setError('Servings must be at least 1.');
            return;
        }

        if (ingredients.length === 0) {
            setError('Please add at least one ingredient.');
            return;
        }

        if (!onSubmit) {
            setError('Meal submission is not configured yet.');
            return;
        }

        try {
            await onSubmit({
                name: name.trim(),
                servings: Number(servings),
                ingredients
            });
        } catch (err) {
            setError(
                err.response?.data?.message ||
                err.message ||
                'Unable to save meal.'
            );
        }
    };

    const nutrition = calculateNutrition();

    const styles = {
        container: {
            background: '#202b3a',
            padding: '24px',
            borderRadius: '10px',
            margin: '20px auto',
            maxWidth: '650px',
            textAlign: 'left'
        },
        field: {
            display: 'block',
            width: '100%',
            padding: '10px',
            marginTop: '6px',
            marginBottom: '16px',
            boxSizing: 'border-box',
            borderRadius: '5px',
            border: '1px solid #777',
            background: '#fff',
            color: '#222'
        },
        button: {
            padding: '9px 16px',
            margin: '5px',
            borderRadius: '5px',
            cursor: 'pointer'
        }
    };

    return (
        <div style={styles.container}>
            <h2>{initialMeal ? 'Edit Meal' : 'Create a Meal'}</h2>

            <form onSubmit={handleSubmit}>
                <label htmlFor="mealName">Meal Name</label>
                <input
                    id="mealName"
                    type="text"
                    value={name}
                    onChange={e => setName(e.target.value)}
                    placeholder="Example: Chicken Salad"
                    style={styles.field}
                    required
                />

                <label htmlFor="servings">Number of Servings</label>
                <input
                    id="servings"
                    type="number"
                    min="1"
                    step="1"
                    value={servings}
                    onChange={e => setServings(e.target.value)}
                    style={styles.field}
                    required
                />

                <h3>Add Ingredients</h3>

                {availableIngredients.length === 0 && (
                    <p>
                        No ingredients are available yet.
                        An ingredient catalogue will need to be set up
                        before you can add ingredients to meals.
                    </p>
                )}

                <label htmlFor="ingredient">Ingredient</label>
                <select
                    id="ingredient"
                    value={selectedIngredient}
                    onChange={e => setSelectedIngredient(e.target.value)}
                    style={styles.field}
                >
                    <option value="">Select an ingredient</option>
                    {availableIngredients.map(ingredient => (
                        <option
                            key={ingredient.id}
                            value={ingredient.id}
                        >
                            {ingredient.name}
                        </option>
                    ))}
                </select>

                <label htmlFor="quantity">Quantity (grams)</label>
                <input
                    id="quantity"
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={quantity}
                    onChange={e => setQuantity(e.target.value)}
                    placeholder="Enter grams"
                    style={styles.field}
                />

                <button
                    type="button"
                    style={styles.button}
                    onClick={addIngredient}
                    disabled={availableIngredients.length === 0}
                >
                    Add Ingredient
                </button>

                <h3>Meal Ingredients</h3>

                {ingredients.length === 0 ? (
                    <p>No ingredients added yet.</p>
                ) : (
                    <ul>
                        {ingredients.map(item => (
                            <li key={item.ingredientId}>
                                {item.ingredientName} — {item.quantityGrams} g

                                <button
                                    type="button"
                                    style={styles.button}
                                    onClick={() =>
                                        removeIngredient(item.ingredientId)
                                    }
                                >
                                    Remove
                                </button>
                            </li>
                        ))}
                    </ul>
                )}

                <h3>Estimated Nutrition</h3>

                <p>Calories: {nutrition.calories.toFixed(2)} kcal</p>
                <p>Protein: {nutrition.protein.toFixed(2)} g</p>
                <p>Carbohydrates: {nutrition.carbs.toFixed(2)} g</p>
                <p>Fat: {nutrition.fat.toFixed(2)} g</p>

                {error && (
                    <p style={{ color: '#ff7777' }}>
                        {error}
                    </p>
                )}

                <div>
                    <button
                        type="submit"
                        style={styles.button}
                        disabled={isSaving}
                    >
                        {isSaving ? 'Saving...' : 'Save Meal'}
                    </button>

                    {onCancel && (
                        <button
                            type="button"
                            style={styles.button}
                            onClick={onCancel}
                        >
                            Cancel
                        </button>
                    )}
                </div>
            </form>
        </div>
    );
}


export default function MealCard({ meal, onEdit, onDelete }) {
    if (!meal) return null;

    return (
        <div
            style={{
                background: '#202b3a',
                padding: '20px',
                borderRadius: '10px',
                margin: '15px 0',
                textAlign: 'left'
            }}
        >
            <h3>{meal.name}</h3>

            <p>Servings: {meal.servings}</p>

            <h4>Ingredients</h4>

            {meal.ingredients && meal.ingredients.length > 0 ? (
                <ul>
                    {meal.ingredients.map((ingredient, index) => (
                        <li key={ingredient.ingredientId || index}>
                            {ingredient.ingredientName} — {ingredient.quantityGrams} g
                        </li>
                    ))}
                </ul>
            ) : (
                <p>No ingredients listed.</p>
            )}

            <h4>Nutrition</h4>

            <p>
                Calories: {(meal.totalCalories || 0).toFixed(2)} kcal
            </p>

            <p>
                Protein: {(meal.totalProtein || 0).toFixed(2)} g
            </p>

            <p>
                Carbohydrates: {(meal.totalCarbs || 0).toFixed(2)} g
            </p>

            <p>
                Fat: {(meal.totalFat || 0).toFixed(2)} g
            </p>

            <div style={{ marginTop: '15px' }}>
                <button
                    type="button"
                    onClick={() => onEdit && onEdit(meal)}
                    style={{ marginRight: '10px', padding: '8px 14px' }}
                >
                    Edit
                </button>

                <button
                    type="button"
                    onClick={() => onDelete && onDelete(meal.id)}
                    style={{ padding: '8px 14px' }}
                >
                    Delete
                </button>
            </div>
        </div>
    );
}

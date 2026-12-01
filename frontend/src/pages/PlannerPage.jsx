
import { useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

export default function PlannerPage() {
    const [mealPlans, setMealPlans] = useState([]);
    const [meals, setMeals] = useState([]);
    const [selectedPlanId, setSelectedPlanId] = useState('');

    const [planName, setPlanName] = useState('');
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');

    const [selectedMealId, setSelectedMealId] = useState('');
    const [scheduledDate, setScheduledDate] = useState('');
    const [mealSlot, setMealSlot] = useState('Breakfast');

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    useEffect(() => {
        loadData();
    }, []);

    async function loadData() {
        setLoading(true);
        setError('');

        try {
            const [plansResponse, mealsResponse] = await Promise.all([
                axiosClient.get('/meal-plans'),
                axiosClient.get('/meals')
            ]);

            const plans = plansResponse.data || [];

            setMealPlans(plans);
            setMeals(mealsResponse.data || []);

            if (plans.length > 0) {
                setSelectedPlanId(currentId =>
                    plans.some(plan => plan.id === currentId)
                        ? currentId
                        : plans[0].id
                );
            }
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to load meal plans and saved meals.'
            );
        } finally {
            setLoading(false);
        }
    }

    async function handleCreatePlan(event) {
        event.preventDefault();
        setError('');
        setMessage('');

        if (!planName.trim() || !startDate || !endDate) {
            setError('Please complete all meal plan fields.');
            return;
        }

        if (endDate < startDate) {
            setError('The end date cannot be before the start date.');
            return;
        }

        setSaving(true);

        try {
            const response = await axiosClient.post('/meal-plans', {
                name: planName.trim(),
                startDate,
                endDate
            });

            const newPlan = response.data;

            setMealPlans(previous => [...previous, newPlan]);
            setSelectedPlanId(newPlan.id);
            setPlanName('');
            setStartDate('');
            setEndDate('');
            setMessage('Meal plan created successfully!');
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to create the meal plan.'
            );
        } finally {
            setSaving(false);
        }
    }

    async function handleScheduleMeal(event) {
        event.preventDefault();
        setError('');
        setMessage('');

        const selectedPlan = mealPlans.find(
            plan => plan.id === selectedPlanId
        );

        if (!selectedPlan || !selectedMealId || !scheduledDate) {
            setError('Please select a plan, meal, and date.');
            return;
        }

        if (
            scheduledDate < selectedPlan.startDate ||
            scheduledDate > selectedPlan.endDate
        ) {
            setError('Choose a date within the selected meal plan.');
            return;
        }

        setSaving(true);

        try {
            await axiosClient.post(
                `/meal-plans/${selectedPlanId}/meals`,
                {
                    mealId: selectedMealId,
                    date: scheduledDate,
                    mealSlot
                }
            );

            setMessage('Meal scheduled successfully!');
            setSelectedMealId('');
            await loadData();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to schedule this meal. Check whether that time slot is already occupied.'
            );
        } finally {
            setSaving(false);
        }
    }

    async function handleRemoveMeal(plannedMeal) {
        const confirmed = window.confirm(
            'Are you sure you want to remove this scheduled meal?'
        );

        if (!confirmed) return;

        setError('');
        setMessage('');

        try {
            await axiosClient.delete(
                `/meal-plans/${selectedPlanId}/meals`,
                {
                    params: {
                        mealId: plannedMeal.mealId,
                        date: plannedMeal.date,
                        mealSlot: plannedMeal.mealSlot
                    }
                }
            );

            setMessage('Scheduled meal removed successfully!');
            await loadData();
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to remove the scheduled meal.'
            );
        }
    }

    const selectedPlan = mealPlans.find(
        plan => plan.id === selectedPlanId
    );

    function getMealName(mealId) {
        const meal = meals.find(item => item.id === mealId);
        return meal ? meal.name : 'Meal not found';
    }

    function formatDate(dateString) {
        return new Date(`${dateString}T00:00:00`).toLocaleDateString(
            undefined,
            {
                weekday: 'long',
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            }
        );
    }

    const sortedScheduledMeals = selectedPlan
        ? [...(selectedPlan.plannedMeals || [])].sort((a, b) => {
            const dateComparison = a.date.localeCompare(b.date);
            if (dateComparison !== 0) return dateComparison;

            const slots = ['Breakfast', 'Lunch', 'Dinner', 'Snack'];
            return slots.indexOf(a.mealSlot) - slots.indexOf(b.mealSlot);
        })
        : [];

    return (
        <main style={{ maxWidth: '1000px', margin: '0 auto', padding: '30px 20px' }}>
            <header style={{ textAlign: 'center', marginBottom: '30px' }}>
                <h1>Meal Planner</h1>
                <p>Organize your meals and plan your week ahead.</p>
            </header>

            {error && (
                <p role="alert" style={{ color: '#ff7777' }}>
                    {error}
                </p>
            )}

            {message && (
                <p role="status" style={{ color: '#72d99a' }}>
                    {message}
                </p>
            )}

            {loading ? (
                <p>Loading your meal plans...</p>
            ) : (
                <>
                    <section style={sectionStyle}>
                        <h2>Create a Meal Plan</h2>
                        <p>Create a plan for a week or any date range.</p>

                        <form onSubmit={handleCreatePlan}>
                            <label style={labelStyle}>
                                Plan Name
                                <input
                                    style={inputStyle}
                                    type="text"
                                    value={planName}
                                    onChange={e => setPlanName(e.target.value)}
                                    placeholder="Example: Weekly Meal Plan"
                                    required
                                />
                            </label>

                            <div style={gridStyle}>
                                <label style={labelStyle}>
                                    Start Date
                                    <input
                                        style={inputStyle}
                                        type="date"
                                        value={startDate}
                                        onChange={e => setStartDate(e.target.value)}
                                        required
                                    />
                                </label>

                                <label style={labelStyle}>
                                    End Date
                                    <input
                                        style={inputStyle}
                                        type="date"
                                        min={startDate || undefined}
                                        value={endDate}
                                        onChange={e => setEndDate(e.target.value)}
                                        required
                                    />
                                </label>
                            </div>

                            <button type="submit" disabled={saving}>
                                {saving ? 'Creating...' : 'Create Meal Plan'}
                            </button>
                        </form>
                    </section>

                    <section style={sectionStyle}>
                        <h2>My Meal Plans</h2>

                        {mealPlans.length === 0 ? (
                            <p>You haven't created a meal plan yet.</p>
                        ) : (
                            <label style={labelStyle}>
                                Select a Meal Plan
                                <select
                                    style={inputStyle}
                                    value={selectedPlanId}
                                    onChange={e => setSelectedPlanId(e.target.value)}
                                >
                                    {mealPlans.map(plan => (
                                        <option key={plan.id} value={plan.id}>
                                            {plan.name} ({plan.startDate} to {plan.endDate})
                                        </option>
                                    ))}
                                </select>
                            </label>
                        )}
                    </section>

                    {selectedPlan && (
                        <>
                            <section style={sectionStyle}>
                                <h2>Schedule a Meal</h2>

                                {meals.length === 0 ? (
                                    <p>Create a meal in the Meals section before scheduling it.</p>
                                ) : (
                                    <form onSubmit={handleScheduleMeal}>
                                        <label style={labelStyle}>
                                            Select a Meal
                                            <select
                                                style={inputStyle}
                                                value={selectedMealId}
                                                onChange={e => setSelectedMealId(e.target.value)}
                                                required
                                            >
                                                <option value="">Choose a meal</option>
                                                {meals.map(meal => (
                                                    <option key={meal.id} value={meal.id}>
                                                        {meal.name}
                                                    </option>
                                                ))}
                                            </select>
                                        </label>

                                        <div style={gridStyle}>
                                            <label style={labelStyle}>
                                                Date
                                                <input
                                                    style={inputStyle}
                                                    type="date"
                                                    min={selectedPlan.startDate}
                                                    max={selectedPlan.endDate}
                                                    value={scheduledDate}
                                                    onChange={e => setScheduledDate(e.target.value)}
                                                    required
                                                />
                                            </label>

                                            <label style={labelStyle}>
                                                Meal Time
                                                <select
                                                    style={inputStyle}
                                                    value={mealSlot}
                                                    onChange={e => setMealSlot(e.target.value)}
                                                >
                                                    <option>Breakfast</option>
                                                    <option>Lunch</option>
                                                    <option>Dinner</option>
                                                    <option>Snack</option>
                                                </select>
                                            </label>
                                        </div>

                                        <button type="submit" disabled={saving}>
                                            {saving ? 'Scheduling...' : 'Schedule Meal'}
                                        </button>
                                    </form>
                                )}
                            </section>

                            <section style={sectionStyle}>
                                <h2>Scheduled Meals</h2>

                                {sortedScheduledMeals.length === 0 ? (
                                    <p>No meals have been scheduled in this plan yet.</p>
                                ) : (
                                    sortedScheduledMeals.map((plannedMeal, index) => (
                                        <article
                                            key={`${plannedMeal.date}-${plannedMeal.mealSlot}-${plannedMeal.mealId}-${index}`}
                                            style={mealItemStyle}
                                        >
                                            <h3>{formatDate(plannedMeal.date)}</h3>
                                            <p><strong>{plannedMeal.mealSlot}:</strong> {getMealName(plannedMeal.mealId)}</p>
                                            <button
                                                type="button"
                                                onClick={() => handleRemoveMeal(plannedMeal)}
                                            >
                                                Remove
                                            </button>
                                        </article>
                                    ))
                                )}
                            </section>
                        </>
                    )}
                </>
            )}
        </main>
    );
}

const sectionStyle = {
    background: '#202e3e',
    padding: '25px',
    borderRadius: '10px',
    marginBottom: '25px'
};

const labelStyle = {
    display: 'block',
    marginBottom: '15px'
};

const inputStyle = {
    display: 'block',
    width: '100%',
    boxSizing: 'border-box',
    padding: '12px',
    marginTop: '8px',
    borderRadius: '5px',
    fontSize: '15px'
};

const gridStyle = {
    display: 'grid',
    gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
    gap: '15px'
};

const mealItemStyle = {
    borderBottom: '1px solid #526174',
    padding: '12px 0',
    marginBottom: '10px'
};


/*
 * [Demo 3]
 * GroceryListPage.jsx
 *
 * Provides the main interface for generating, viewing,
 * updating, and deleting grocery lists.
 *
 * Grocery lists are generated from saved meal plans.
 * Ingredient aggregation is handled by the Spring Boot
 * backend, while this page manages the user interface
 * and communication with the REST API.
 */

import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axiosClient from '../api/axiosClient';
import GroceryChecklist from '../components/GroceryChecklist';

/**
 * Displays the grocery list management page.
 *
 * @returns {JSX.Element} Grocery list management interface.
 */
export default function GroceryListPage() {

    // Stores the user's available meal plans.
    const [mealPlans, setMealPlans] = useState([]);

    // Stores all previously generated grocery lists.
    const [groceryLists, setGroceryLists] = useState([]);

    // Identifier of the meal plan selected for generation.
    const [selectedMealPlanId, setSelectedMealPlanId] = useState('');

    // Identifier of the grocery list currently being displayed.
    const [selectedGroceryListId, setSelectedGroceryListId] =
        useState('');

    // Indicates whether the initial data is being retrieved.
    const [loading, setLoading] = useState(true);

    // Prevents multiple operations from being performed at once.
    const [processing, setProcessing] = useState(false);

    // Stores error and success messages displayed to the user.
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    // Tracks whether the backend rejected the user's session.
    const [authenticationRequired, setAuthenticationRequired] =
        useState(false);

    // Retrieves the currently selected grocery list from state.
    const selectedGroceryList = groceryLists.find(
        (list) => list.id === selectedGroceryListId
    );

    // Extracts grocery items from the selected list.
    const groceryItems = selectedGroceryList?.items ?? [];

    // Calculates the number of items marked as purchased.
    const purchasedCount = groceryItems.filter(
        (item) => item.purchased
    ).length;

    // Calculates shopping progress as a percentage.
    const completionPercentage = groceryItems.length > 0
        ? Math.round(
            (purchasedCount / groceryItems.length) * 100
        )
        : 0;

    /**
     * Processes errors returned by the backend.
     *
     * @param {Error} err Error returned by Axios.
     * @param {string} fallbackMessage Default error message.
     */
    const handleApiError = (err, fallbackMessage) => {

        const status = err.response?.status;

        // Handle expired or missing authentication sessions.
        if (status === 401) {
            setAuthenticationRequired(true);
            setError('You must be logged in to manage grocery lists.');
            setGroceryLists([]);
            setMealPlans([]);
            setSelectedGroceryListId('');
            setSelectedMealPlanId('');
            return;
        }

        // Handle requests for resources owned by another user.
        if (status === 403) {
            setError('You do not have permission to access this resource.');
            return;
        }

        // Handle missing meals, meal plans, or grocery lists.
        if (status === 404) {
            setError('The requested resource could not be found.');
            return;
        }

        // Display the backend message when one is available.
        setError(
            err.response?.data?.message || fallbackMessage
        );
    };

    /**
     * Loads the user's meal plans and grocery lists when
     * the page is first opened.
     *
     * Both requests are executed concurrently to reduce
     * the initial loading time.
     */
    useEffect(() => {

        const controller = new AbortController();

        const loadPageData = async () => {

            setLoading(true);
            setError('');

            try {

                // Retrieve available meal plans and saved lists.
                const [mealPlanResponse, groceryListResponse] =
                    await Promise.all([
                        axiosClient.get('/meal-plans', {
                            withCredentials: true,
                            signal: controller.signal
                        }),

                        axiosClient.get('/grocery-lists', {
                            withCredentials: true,
                            signal: controller.signal
                        })
                    ]);

                const loadedMealPlans = mealPlanResponse.data;
                const loadedGroceryLists = groceryListResponse.data;

                // Store the retrieved data in the component state.
                setMealPlans(loadedMealPlans);
                setGroceryLists(loadedGroceryLists);

                // Select the first available meal plan by default.
                if (loadedMealPlans.length > 0) {
                    setSelectedMealPlanId(
                        loadedMealPlans[0].id
                    );
                }

                // Display the first saved grocery list, if available.
                if (loadedGroceryLists.length > 0) {
                    setSelectedGroceryListId(
                        loadedGroceryLists[0].id
                    );
                }

            } catch (err) {

                // Ignore requests cancelled during page navigation.
                if (err.code !== 'ERR_CANCELED') {
                    handleApiError(
                        err,
                        'Unable to load meal plans and grocery lists.'
                    );
                }

            } finally {

                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        };

        loadPageData();

        // Cancel pending requests when the component is unmounted.
        return () => controller.abort();

    }, []);

    /**
     * Generates a new grocery list from the selected meal plan.
     *
     * The backend retrieves the scheduled meals, combines
     * duplicate ingredients, and saves the resulting list.
     *
     * @param {React.FormEvent} event Form submission event.
     */
    const handleGenerateGroceryList = async (event) => {

        // Prevent the form from refreshing the page.
        event.preventDefault();

        setError('');
        setSuccess('');

        // Ensure that a meal plan has been selected.
        if (!selectedMealPlanId) {
            setError('Please select a meal plan.');
            return;
        }

        setProcessing(true);

        try {

            // Send the generation request to the backend.
            const response = await axiosClient.post(
                `/grocery-lists/generate/${
                    encodeURIComponent(selectedMealPlanId)
                }`,
                null,
                { withCredentials: true }
            );

            const newGroceryList = response.data;

            // Add the newly generated list to the saved lists.
            setGroceryLists((previousLists) => [
                newGroceryList,
                ...previousLists
            ]);

            // Automatically display the newly generated list.
            setSelectedGroceryListId(newGroceryList.id);

            setSuccess('Grocery list generated successfully.');

        } catch (err) {

            handleApiError(
                err,
                'Unable to generate the grocery list.'
            );

        } finally {

            setProcessing(false);
        }
    };

    /**
     * Toggles the purchase status of an individual ingredient.
     *
     * The updated grocery list is returned by the backend
     * and replaces the corresponding list in the local state.
     *
     * @param {string} ingredientId Identifier of the grocery item.
     */
    const handleTogglePurchased = async (ingredientId) => {

        if (!selectedGroceryListId || processing) {
            return;
        }

        setError('');
        setSuccess('');
        setProcessing(true);

        try {

            // Request a purchase-status update from the backend.
            const response = await axiosClient.patch(
                `/grocery-lists/${
                    encodeURIComponent(selectedGroceryListId)
                }/items/${
                    encodeURIComponent(ingredientId)
                }/toggle`,
                null,
                { withCredentials: true }
            );

            const updatedGroceryList = response.data;

            // Replace the old list with the updated server response.
            setGroceryLists((previousLists) =>
                previousLists.map((list) =>
                    list.id === updatedGroceryList.id
                        ? updatedGroceryList
                        : list
                )
            );

        } catch (err) {

            handleApiError(
                err,
                'Unable to update the grocery item.'
            );

        } finally {

            setProcessing(false);
        }
    };

    /**
     * Deletes the currently selected grocery list.
     *
     * The user is asked to confirm before the grocery list
     * is permanently removed from the database.
     */
    const handleDeleteGroceryList = async () => {

        if (!selectedGroceryListId || processing) {
            return;
        }

        // Prevent accidental deletion.
        const confirmed = window.confirm(
            'Are you sure you want to delete this grocery list?'
        );

        if (!confirmed) {
            return;
        }

        setError('');
        setSuccess('');
        setProcessing(true);

        try {

            // Delete the selected grocery list from MongoDB.
            await axiosClient.delete(
                `/grocery-lists/${
                    encodeURIComponent(selectedGroceryListId)
                }`,
                { withCredentials: true }
            );

            // Remove the deleted grocery list from local state.
            const remainingLists = groceryLists.filter(
                (list) => list.id !== selectedGroceryListId
            );

            setGroceryLists(remainingLists);

            // Select another list if one is available.
            setSelectedGroceryListId(
                remainingLists.length > 0
                    ? remainingLists[0].id
                    : ''
            );

            setSuccess('Grocery list deleted successfully.');

        } catch (err) {

            handleApiError(
                err,
                'Unable to delete the grocery list.'
            );

        } finally {

            setProcessing(false);
        }
    };

    /**
     * Returns a readable label for a meal plan.
     *
     * Uses the meal plan's name or date range when available.
     * Otherwise, displays its unique identifier.
     *
     * @param {Object} mealPlan Meal plan object.
     * @returns {string} Display label.
     */
    const getMealPlanLabel = (mealPlan) => {

        if (mealPlan.name) {
            return mealPlan.name;
        }

        if (mealPlan.startDate && mealPlan.endDate) {
            return `${mealPlan.startDate} - ${mealPlan.endDate}`;
        }

        return `Meal Plan (${mealPlan.id})`;
    };

    /**
     * Returns a display label for a saved grocery list.
     *
     * @param {Object} groceryList Grocery list object.
     * @returns {string} Grocery list display label.
     */
    const getGroceryListLabel = (groceryList) => {

        const associatedPlan = mealPlans.find(
            (plan) => plan.id === groceryList.mealPlanId
        );

        const planLabel = associatedPlan
            ? getMealPlanLabel(associatedPlan)
            : 'Meal Plan';

        const itemCount = groceryList.items?.length ?? 0;

        // Include part of the list ID to distinguish multiple
        // grocery lists generated from the same meal plan.
        return `${planLabel} - ${itemCount} items (${
            groceryList.id.slice(-6)
        })`;
    };

    // Display a loading message while retrieving initial data.
    if (loading) {
        return (
            <div>
                <h2>Grocery Lists</h2>
                <p>Loading grocery lists...</p>
            </div>
        );
    }

    // Ask the user to authenticate if their session is invalid.
    if (authenticationRequired) {
        return (
            <div>
                <h2>Grocery Lists</h2>
                <p role="alert">{error}</p>
                <Link to="/login">Log in to Plantry</Link>
            </div>
        );
    }

    return (

        <div className="grocery-list-page">

            <h2>Grocery Lists</h2>

            <p>
                Generate and manage grocery lists based on
                your planned meals.
            </p>

            {/* Display error messages returned by the API. */}
            {error && (
                <p role="alert" style={{ color: 'red' }}>
                    {error}
                </p>
            )}

            {/* Display confirmation of successful operations. */}
            {success && (
                <p role="status" style={{ color: 'green' }}>
                    {success}
                </p>
            )}

            {/* Grocery list generation section. */}
            <section className="grocery-list-generation">

                <h3>Generate Grocery List</h3>

                {mealPlans.length === 0 ? (

                    <p>
                        No meal plans are available.
                        Visit the <Link to="/planner">
                        meal planner
                    </Link> to create one.
                    </p>

                ) : (

                    <form onSubmit={handleGenerateGroceryList}>

                        <label htmlFor="meal-plan">
                            Select a meal plan:
                        </label>

                        <select
                            id="meal-plan"
                            value={selectedMealPlanId}
                            onChange={(event) =>
                                setSelectedMealPlanId(
                                    event.target.value
                                )
                            }
                            disabled={processing}
                            required
                        >

                            <option value="">
                                Select a meal plan
                            </option>

                            {mealPlans.map((mealPlan) => (
                                <option
                                    key={mealPlan.id}
                                    value={mealPlan.id}
                                >
                                    {getMealPlanLabel(mealPlan)}
                                </option>
                            ))}

                        </select>

                        <button
                            type="submit"
                            disabled={
                                processing || !selectedMealPlanId
                            }
                        >
                            Generate Grocery List
                        </button>

                    </form>
                )}

            </section>

            <hr />

            {/* Previously generated grocery lists. */}
            <section className="saved-grocery-lists">

                <h3>Saved Grocery Lists</h3>

                {groceryLists.length === 0 ? (

                    <p>
                        You have not generated any grocery lists.
                    </p>

                ) : (

                    <>

                        <label htmlFor="grocery-list">
                            Select a grocery list:
                        </label>

                        <select
                            id="grocery-list"
                            value={selectedGroceryListId}
                            onChange={(event) => {

                                setSelectedGroceryListId(
                                    event.target.value
                                );

                                // Clear messages from previous operations.
                                setError('');
                                setSuccess('');
                            }}
                            disabled={processing}
                        >

                            {groceryLists.map((list) => (

                                <option
                                    key={list.id}
                                    value={list.id}
                                >
                                    {getGroceryListLabel(list)}
                                </option>

                            ))}

                        </select>

                        <button
                            type="button"
                            onClick={handleDeleteGroceryList}
                            disabled={
                                processing || !selectedGroceryListId
                            }
                            style={{ color: 'red' }}
                        >
                            Delete Grocery List
                        </button>

                    </>
                )}

            </section>

            {/* Display the currently selected grocery list. */}
            {selectedGroceryList && (

                <section className="grocery-list-details">

                    <h3>Shopping Checklist</h3>

                    {/* Display the user's shopping progress. */}
                    <p>
                        {purchasedCount} of {groceryItems.length}
                        {' '}items purchased
                    </p>

                    <progress
                        value={completionPercentage}
                        max={100}
                        aria-label="Shopping completion"
                    />

                    <p>{completionPercentage}% complete</p>

                    {groceryItems.length === 0 ? (

                        <p>
                            There are no ingredients in this grocery list.
                        </p>

                    ) : (

                        /*
                         * Delegate checklist rendering to the reusable
                         * GroceryChecklist component.
                         */
                        <GroceryChecklist
                            items={groceryItems}
                            onTogglePurchased={handleTogglePurchased}
                            disabled={processing}
                        />
                    )}

                    {/* Display a message when shopping is complete. */}
                    {groceryItems.length > 0 &&
                        purchasedCount === groceryItems.length && (

                            <p role="status" style={{ color: 'green' }}>
                                All grocery items have been purchased!
                            </p>
                        )}

                </section>
            )}

        </div>
    );
}

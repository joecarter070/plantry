import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axiosClient from '../api/axiosClient';

/** [Demo 4] Displays and manages the authenticated user's pantry inventory. */
export default function PantryPage() {
    const [ingredients, setIngredients] = useState([]);
    const [items, setItems] = useState([]);
    const [ingredientId, setIngredientId] = useState('');
    const [quantity, setQuantity] = useState('');
    const [loading, setLoading] = useState(true);
    const [processing, setProcessing] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');
    const [unauthorized, setUnauthorized] = useState(false);

    /** Clears private state on expired sessions and displays API errors. */
    function handleError(err, fallback) {
        if (err.response?.status === 401) {
            setUnauthorized(true);
            setItems([]);
            setIngredientId('');
            setQuantity('');
            setError('Please log in to manage your pantry.');
        } else {
            setError(err.response?.data?.message || fallback);
        }
    }

    // Retrieve the catalogue and the current user's inventory in parallel.
    useEffect(() => {
        const controller = new AbortController();
        async function load() {
            try {
                const [catalogue, pantry] = await Promise.all([
                    axiosClient.get('/ingredients', { signal: controller.signal }),
                    axiosClient.get('/pantry', { signal: controller.signal })
                ]);
                if (!controller.signal.aborted) {
                    setIngredients(catalogue.data);
                    setItems(pantry.data);
                }
            } catch (err) {
                if (!controller.signal.aborted) handleError(err, 'Unable to load pantry inventory.');
            } finally {
                if (!controller.signal.aborted) setLoading(false);
            }
        }
        load();
        return () => controller.abort();
    }, []);

    /** @param {string} id ingredient selected for editing */
    function selectIngredient(id) {
        setIngredientId(id);
        const existing = items.find(item => item.ingredientId === id);
        setQuantity(existing ? String(existing.quantityGrams) : '');
        setError('');
        setSuccess('');
    }

    /** Submits the total current quantity, not an increment. */
    async function saveInventory(event) {
        event.preventDefault();
        if (processing) return;
        setError('');
        setSuccess('');
        const amount = Number(quantity);
        if (!ingredientId || quantity.trim() === '' || !Number.isFinite(amount) || amount < 0) {
            setError('Choose an ingredient and enter a valid non-negative quantity.');
            return;
        }
        setProcessing(true);
        try {
            const { data } = await axiosClient.put(`/pantry/${encodeURIComponent(ingredientId)}`, {
                quantityGrams: amount
            });
            // Replace the existing record with the server-confirmed inventory.
            setItems(previous => [...previous.filter(item => item.ingredientId !== data.ingredientId), data]);
            setIngredientId('');
            setQuantity('');
            setSuccess('Pantry inventory updated.');
        } catch (err) {
            handleError(err, 'Unable to save pantry inventory.');
        } finally {
            setProcessing(false);
        }
    }

    /** @param {string} id ingredient to remove from inventory */
    async function removeInventory(id) {
        if (processing || !window.confirm('Remove this ingredient from your pantry?')) return;
        setProcessing(true);
        setError('');
        setSuccess('');
        try {
            await axiosClient.delete(`/pantry/${encodeURIComponent(id)}`);
            setItems(previous => previous.filter(item => item.ingredientId !== id));
            if (ingredientId === id) {
                setIngredientId('');
                setQuantity('');
            }
            setSuccess('Ingredient removed from pantry.');
        } catch (err) {
            handleError(err, 'Unable to remove pantry ingredient.');
        } finally {
            setProcessing(false);
        }
    }

    if (loading) return <p>Loading pantry inventory...</p>;
    if (unauthorized) return <section><p role="alert">{error}</p><Link to="/login">Log in</Link></section>;

    return (
        <div className="pantry-page">
            <h2>My Pantry</h2>
            <p>Record ingredients you already have at home. Available stock is subtracted from new grocery lists.</p>
            {error && <p role="alert" style={{ color: 'red' }}>{error}</p>}
            {success && <p role="status" style={{ color: 'green' }}>{success}</p>}
            <section>
                <h3>Add or Update Ingredient</h3>
                <form onSubmit={saveInventory} style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem', alignItems: 'center' }}>
                    <label htmlFor="pantry-ingredient">Ingredient:</label>
                    <select id="pantry-ingredient" value={ingredientId}
                            onChange={event => selectIngredient(event.target.value)} disabled={processing} required>
                        <option value="">Select an ingredient</option>
                        {ingredients.map(ingredient => (
                            <option key={ingredient.id} value={ingredient.id}>{ingredient.name}</option>
                        ))}
                    </select>
                    <label htmlFor="pantry-quantity">Available quantity (grams):</label>
                    <input id="pantry-quantity" type="number" min="0" step="any" value={quantity}
                           onChange={event => setQuantity(event.target.value)} disabled={processing} required />
                    <button type="submit" disabled={processing || !ingredientId}>Save Inventory</button>
                </form>
                <p>Enter the total amount currently available, including any newly purchased stock.</p>
            </section>
            <hr />
            <section>
                <h3>Current Pantry Inventory</h3>
                {items.length === 0 ? <p>Your pantry is currently empty.</p> : (
                    <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                        <thead><tr><th scope="col">Ingredient</th><th scope="col">Available</th><th scope="col">Actions</th></tr></thead>
                        <tbody>
                        {/* Each ingredient has one inventory record for this user. */}
                        {items.map(item => (
                            <tr key={item.ingredientId} style={{ borderBottom: '1px solid #ddd' }}>
                                <td>{item.ingredientName}</td>
                                <td>{Number(item.quantityGrams).toLocaleString('en-CA', { maximumFractionDigits: 3 })} g</td>
                                <td>
                                    <button type="button" disabled={processing} onClick={() => selectIngredient(item.ingredientId)}>Edit</button>{' '}
                                    <button type="button" disabled={processing} onClick={() => removeInventory(item.ingredientId)}>Remove</button>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </section>
            <p><Link to="/grocery-list">Go to Grocery Lists</Link></p>
        </div>
    );
}

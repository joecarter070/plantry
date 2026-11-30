
/*
 * [Demo 3]
 * GroceryChecklist.jsx
 *
 * Reusable component responsible for displaying grocery
 * items, their required quantities, and purchase statuses.
 *
 * Purchase status updates are delegated to GroceryListPage,
 * which communicates with the Spring Boot REST API.
 */

import React from 'react';

/**
 * Displays an interactive checklist of grocery items.
 *
 * Each grocery item contains an ingredient identifier,
 * ingredient name, required quantity in grams, and
 * purchase status.
 *
 * @param {Object} props Component properties.
 * @param {Array<Object>} props.items Grocery items to display.
 * @param {Function} props.onTogglePurchased Callback used to
 *        update an item's purchase status.
 * @param {boolean} props.disabled Indicates whether checklist
 *        interactions should be disabled during API requests.
 * @returns {JSX.Element} Grocery checklist interface.
 */
export default function GroceryChecklist({
                                             items = [],
                                             onTogglePurchased,
                                             disabled = false
                                         }) {

    /**
     * Formats an ingredient quantity for display.
     *
     * Quantities are rounded to a maximum of two decimal
     * places to avoid displaying unnecessary decimal digits.
     *
     * @param {number} quantity Ingredient quantity in grams.
     * @returns {string} Formatted quantity with its unit.
     */
    const formatQuantity = (quantity) => {

        return `${Number(quantity).toLocaleString('en-CA', {
            maximumFractionDigits: 2
        })} g`;
    };

    /**
     * Handles changes to an ingredient's purchase status.
     *
     * The actual status update is performed by the parent
     * component through the backend REST API.
     *
     * @param {string} ingredientId Unique ingredient identifier.
     */
    const handleTogglePurchased = (ingredientId) => {

        // Prevent interactions while an API request is active.
        if (disabled) {
            return;
        }

        // Notify the parent component of the requested update.
        onTogglePurchased(ingredientId);
    };

    // Display an appropriate message when the list is empty.
    if (items.length === 0) {
        return (
            <p className="grocery-checklist-empty">
                There are no items in this grocery list.
            </p>
        );
    }

    return (
        <div className="grocery-checklist">

            {/* Display grocery items in a structured checklist. */}
            <table
                className="grocery-checklist-table"
                style={{
                    width: '100%',
                    borderCollapse: 'collapse'
                }}
            >

                {/* Grocery checklist column headings. */}
                <thead>
                <tr>
                    <th scope="col">Purchased</th>
                    <th scope="col">Ingredient</th>
                    <th scope="col">Quantity Required</th>
                    <th scope="col">Status</th>
                </tr>
                </thead>

                <tbody>

                {/* Render each aggregated grocery item. */}
                {items.map((item) => (

                    <tr
                        key={item.ingredientId}
                        className={
                            item.purchased
                                ? 'grocery-item-purchased'
                                : 'grocery-item-pending'
                        }
                        style={{
                            borderBottom: '1px solid #ddd',
                            opacity: item.purchased ? 0.6 : 1
                        }}
                    >

                        {/* Purchase status checkbox. */}
                        <td style={{
                            padding: '12px',
                            textAlign: 'center'
                        }}>
                            <input
                                type="checkbox"
                                checked={item.purchased}
                                disabled={disabled}
                                onChange={() =>
                                    handleTogglePurchased(
                                        item.ingredientId
                                    )
                                }
                                aria-label={
                                    `Mark ${item.ingredientName} as ${
                                        item.purchased
                                            ? 'not purchased'
                                            : 'purchased'
                                    }`
                                }
                            />
                        </td>

                        {/* Ingredient name with visual feedback. */}
                        <td style={{
                            padding: '12px',
                            textDecoration: item.purchased
                                ? 'line-through'
                                : 'none'
                        }}>
                            {item.ingredientName}
                        </td>

                        {/* Combined ingredient quantity. */}
                        <td style={{
                            padding: '12px',
                            textAlign: 'center'
                        }}>
                            {formatQuantity(
                                item.quantityGrams
                            )}
                        </td>

                        {/* Human-readable purchase status. */}
                        <td style={{
                            padding: '12px',
                            textAlign: 'center',
                            color: item.purchased
                                ? '#15803d'
                                : 'inherit'
                        }}>
                            {item.purchased
                                ? 'Purchased'
                                : 'Pending'}
                        </td>

                    </tr>
                ))}

                </tbody>

            </table>

            {/* Inform the user when an update is in progress. */}
            {disabled && (
                <p role="status">
                    Updating grocery list...
                </p>
            )}

        </div>
    );
}

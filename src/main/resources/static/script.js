
const API_URL = "/api/products";

let allProducts = [];
let csrfToken = null;
let csrfHeaderName = null;

const productForm = document.getElementById("productForm");
const productTable = document.getElementById("productTable");
const searchInput = document.getElementById("searchInput");
const categoryFilter = document.getElementById("categoryFilter");

document.addEventListener("DOMContentLoaded", loadProducts);

// 1. Get CSRF token from Spring Security
async function getCsrfToken() {
    const response = await fetch("/api/auth/csrf", {
        credentials: "same-origin"
    });

    if (!response.ok) {
        throw new Error("Unable to get security token");
    }

    const data = await response.json();

    csrfToken = data.token;
    csrfHeaderName = data.headerName;
}

// 2. Common API request function
async function apiFetch(url, options = {}) {

    const method = (options.method || "GET").toUpperCase();

    if (["POST", "PUT", "DELETE", "PATCH"].includes(method)) {

        if (!csrfToken) {
            await getCsrfToken();
        }

        options.headers = {
            ...options.headers,
            [csrfHeaderName]: csrfToken
        };
    }

    return fetch(url, {
        ...options,
        credentials: "same-origin"
    });
}

// 3. Load all products from Java backend
async function loadProducts() {
    try {
        const response = await apiFetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load products");
        }

        allProducts = await response.json();

        updateCategoryFilter();
        await updateDashboard();
        await updateCategorySummary();
        await searchProducts();

    } catch (error) {
        console.error("Loading error:", error);
        alert("Unable to load products. Please check the backend.");
    }
}

// 4. Update category dropdown
function updateCategoryFilter() {

    const selectedCategory = categoryFilter.value;

    const categories = [
        ...new Set(
            allProducts
                .map(product => product.category)
                .filter(category => category)
        )
    ];

    categoryFilter.innerHTML =
        '<option value="">All Categories</option>';

    categories.forEach(category => {

        const option = document.createElement("option");

        option.value = category;
        option.textContent = category;

        categoryFilter.appendChild(option);
    });

    if (categories.includes(selectedCategory)) {
        categoryFilter.value = selectedCategory;
    }
}

// 5. Search and filter products
async function searchProducts() {

    const searchText = searchInput.value.trim();
    const selectedCategory = categoryFilter.value;

    try {

        let products;

        // Both search and category filter
        if (searchText !== "" && selectedCategory !== "") {

            const response = await apiFetch(
                `${API_URL}/search?name=${encodeURIComponent(searchText)}&category=${encodeURIComponent(selectedCategory)}`
            );

            if (!response.ok) {
                throw new Error("Unable to search and filter products");
            }

            products = await response.json();

        }

        // Search only
        else if (searchText !== "") {

            const response = await apiFetch(
                `${API_URL}/search?name=${encodeURIComponent(searchText)}`
            );

            if (!response.ok) {
                throw new Error("Unable to search products");
            }

            products = await response.json();

        }

        // Category filter only
        else if (selectedCategory !== "") {

            const response = await apiFetch(
                `${API_URL}/filter?category=${encodeURIComponent(selectedCategory)}`
            );

            if (!response.ok) {
                throw new Error("Unable to filter products");
            }

            products = await response.json();

        }

        // No search or filter
        else {
            products = allProducts;
        }

        displayProducts(products);

    } catch (error) {

        console.error("Search and filter error:", error);

        productTable.innerHTML =
            '<tr><td colspan="7">Unable to load products.</td></tr>';
    }
}

searchInput.addEventListener("input", searchProducts);
categoryFilter.addEventListener("change", searchProducts);

// 6. Display products in table
function displayProducts(products) {

    productTable.innerHTML = "";

    if (!products || products.length === 0) {

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = 7;
        cell.textContent = "No products found.";

        row.appendChild(cell);
        productTable.appendChild(row);

        return;
    }

    products.forEach(product => {

        const isLowStock =
            Number(product.quantity) <=
            Number(product.lowStockThreshold);

        const row = document.createElement("tr");

        const values = [
            product.id,
            product.name,
            product.category,
            product.quantity,
            "₹" + Number(product.price).toFixed(2)
        ];

        values.forEach(value => {

            const cell = document.createElement("td");

            cell.textContent = value;
            row.appendChild(cell);
        });

        // Stock status
        const statusCell = document.createElement("td");

        statusCell.textContent =
            isLowStock ? "Low Stock" : "In Stock";

        statusCell.className =
            isLowStock ? "low-stock" : "in-stock";

        row.appendChild(statusCell);

        // Action buttons
        const actionCell = document.createElement("td");

        const editButton = document.createElement("button");

        editButton.textContent = "Edit";
        editButton.className = "action-btn";
        editButton.onclick = () => editProduct(product);

        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.className = "action-btn delete-btn";
        deleteButton.onclick = () => deleteProduct(product.id);

        actionCell.appendChild(editButton);
        actionCell.appendChild(deleteButton);

        row.appendChild(actionCell);

        productTable.appendChild(row);
    });
}

// 7. Update dashboard
async function updateDashboard() {

    try {

        const response = await apiFetch(`${API_URL}/dashboard`);

        if (!response.ok) {
            throw new Error("Unable to load dashboard data");
        }

        const data = await response.json();

        document.getElementById("totalProducts").textContent =
            data.totalProducts;

        document.getElementById("totalStock").textContent =
            data.totalStock;

        document.getElementById("lowStock").textContent =
            data.lowStock;

        document.getElementById("inventoryValue").textContent =
            "₹" + Number(data.inventoryValue).toFixed(2);

    } catch (error) {
        console.error("Dashboard error:", error);
    }
}

// 8. Update category-wise stock summary
async function updateCategorySummary() {

    const summary = document.getElementById("categorySummary");

    try {

        const response = await apiFetch(`${API_URL}/category-summary`);

        if (!response.ok) {
            throw new Error("Unable to load category summary");
        }

        const categories = await response.json();

        summary.innerHTML = "";

        categories.forEach(item => {

            const element = document.createElement("p");

            element.textContent =
                item.category + ": " + item.totalStock + " items";

            element.style.padding = "10px";
            element.style.marginBottom = "5px";
            element.style.background = "#eff6ff";
            element.style.borderRadius = "6px";

            summary.appendChild(element);
        });

        if (categories.length === 0) {
            summary.textContent = "No products available.";
        }

    } catch (error) {

        console.error("Category summary error:", error);
        summary.textContent = "Unable to load category summary.";
    }
}

// 9. Add or update product
productForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const id = document.getElementById("productId").value;

    const product = {
        name: document.getElementById("name").value,
        category: document.getElementById("category").value,
        quantity: Number(document.getElementById("quantity").value),
        price: Number(document.getElementById("price").value),
        lowStockThreshold:
            Number(document.getElementById("threshold").value)
    };

    const url = id
        ? `${API_URL}/${id}`
        : API_URL;

    const method = id ? "PUT" : "POST";

    try {

        const response = await apiFetch(url, {
            method: method,
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(product)
        });

        if (!response.ok) {
            throw new Error("Unable to save product");
        }

        alert(
            id
                ? "Product updated successfully!"
                : "Product added successfully!"
        );

        resetForm();

        await loadProducts();

    } catch (error) {

        alert(error.message);
        console.error(error);
    }
});

// 10. Edit product
function editProduct(product) {

    document.getElementById("productId").value = product.id;
    document.getElementById("name").value = product.name;
    document.getElementById("category").value = product.category;
    document.getElementById("quantity").value = product.quantity;
    document.getElementById("price").value = product.price;

    document.getElementById("threshold").value =
        product.lowStockThreshold;

    document.getElementById("formTitle").textContent =
        "Edit Product";

    document.getElementById("submitBtn").textContent =
        "Update Product";

    document.getElementById("cancelBtn").hidden = false;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}

// 11. Delete product
async function deleteProduct(id) {

    const confirmed = confirm(
        "Are you sure you want to delete this product?"
    );

    if (!confirmed) {
        return;
    }

    try {

        const response = await apiFetch(
            `${API_URL}/${id}`,
            { method: "DELETE" }
        );

        if (!response.ok) {
            throw new Error("Unable to delete product");
        }

        alert("Product deleted successfully!");

        await loadProducts();

    } catch (error) {

        alert(error.message);
        console.error(error);
    }
}

// 12. Reset form
function resetForm() {

    productForm.reset();

    document.getElementById("productId").value = "";

    document.getElementById("formTitle").textContent =
        "Add New Product";

    document.getElementById("submitBtn").textContent =
        "Add Product";

    document.getElementById("cancelBtn").hidden = true;
}

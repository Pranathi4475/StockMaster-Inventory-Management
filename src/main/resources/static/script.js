
const API_URL = "/api/products";
let allProducts = [];

const productForm = document.getElementById("productForm");
const productTable = document.getElementById("productTable");
const searchInput = document.getElementById("searchInput");
const categoryFilter = document.getElementById("categoryFilter");

document.addEventListener("DOMContentLoaded", loadProducts);

// 1. Load products from backend
async function loadProducts() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load products");
        }

        allProducts = await response.json();

        updateCategoryFilter();
        displayProducts(allProducts);
        updateDashboard(allProducts);
        updateCategorySummary(allProducts);

    } catch (error) {
        alert("Unable to load products. Please check the backend.");
        console.error(error);
    }
}

// 2. Update category dropdown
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

// 3. Search and filter products
function filterProducts() {
    const searchText = searchInput.value.toLowerCase();
    const selectedCategory = categoryFilter.value;

    const filteredProducts = allProducts.filter(product => {
        const matchesName =
            product.name.toLowerCase().includes(searchText);

        const matchesCategory =
            selectedCategory === "" ||
            product.category === selectedCategory;

        return matchesName && matchesCategory;
    });

    displayProducts(filteredProducts);
}

searchInput.addEventListener("input", filterProducts);
categoryFilter.addEventListener("change", filterProducts);

// 4. Display products in table
function displayProducts(products) {
    productTable.innerHTML = "";

    if (products.length === 0) {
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

        const statusCell = document.createElement("td");

        statusCell.textContent =
            isLowStock ? "Low Stock" : "In Stock";

        statusCell.className =
            isLowStock ? "low-stock" : "in-stock";

        row.appendChild(statusCell);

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

// 5. Update dashboard
function updateDashboard(products) {
    document.getElementById("totalProducts").textContent =
        products.length;

    const totalQuantity = products.reduce(
        (sum, product) =>
            sum + Number(product.quantity || 0),
        0
    );

    document.getElementById("totalStock").textContent =
        totalQuantity;

    const lowStockCount = products.filter(
        product =>
            Number(product.quantity) <=
            Number(product.lowStockThreshold)
    ).length;

    document.getElementById("lowStock").textContent =
        lowStockCount;

    const totalValue = products.reduce(
        (sum, product) =>
            sum +
            (Number(product.quantity || 0) *
             Number(product.price || 0)),
        0
    );

    document.getElementById("inventoryValue").textContent =
        "₹" + totalValue.toFixed(2);
}

// 6. Category-wise stock summary
function updateCategorySummary(products) {
    const summary = document.getElementById("categorySummary");

    const categories = {};

    products.forEach(product => {
        const category = product.category;

        categories[category] =
            (categories[category] || 0) +
            Number(product.quantity || 0);
    });

    summary.innerHTML = "";

    for (const category in categories) {
        const item = document.createElement("p");

        item.textContent =
            category + ": " + categories[category] + " items";

        item.style.padding = "10px";
        item.style.marginBottom = "5px";
        item.style.background = "#eff6ff";
        item.style.borderRadius = "6px";

        summary.appendChild(item);
    }

    if (Object.keys(categories).length === 0) {
        summary.textContent = "No products available.";
    }
}

// 7. Add or update product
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
        const response = await fetch(url, {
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
        filterProducts();

    } catch (error) {
        alert(error.message);
        console.error(error);
    }
});

// 8. Edit product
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

// 9. Delete product
async function deleteProduct(id) {
    const confirmed = confirm(
        "Are you sure you want to delete this product?"
    );

    if (!confirmed) return;

    try {
        const response = await fetch(
            `${API_URL}/${id}`,
            { method: "DELETE" }
        );

        if (!response.ok) {
            throw new Error("Unable to delete product");
        }

        alert("Product deleted successfully!");

        await loadProducts();
        filterProducts();

    } catch (error) {
        alert(error.message);
        console.error(error);
    }
}

// 10. Reset form
function resetForm() {
    productForm.reset();

    document.getElementById("productId").value = "";

    document.getElementById("formTitle").textContent =
        "Add New Product";

    document.getElementById("submitBtn").textContent =
        "Add Product";

    document.getElementById("cancelBtn").hidden = true;
}

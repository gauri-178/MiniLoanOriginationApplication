
document.getElementById("registerForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    const data = new URLSearchParams(new FormData(this));

    try {
        const response = await fetch("/api/customers/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data
        });

        const result = await response.json();

        document.getElementById("registerMessage").textContent =
            result.message;

        if (response.ok) {
            this.reset();
        }
    } catch (error) {
        document.getElementById("registerMessage").textContent =
            "Unable to connect to server.";
    }
});


document.getElementById("searchForm").addEventListener("submit", async function(e) {
    e.preventDefault();

    const data = new URLSearchParams(new FormData(this));

    try {
        const response = await fetch("/api/customers/search", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data
        });

        const result = await response.json();

        const output = document.getElementById("searchResult");

        if (!response.ok) {
            output.textContent = result.message;
            return;
        }

        output.innerHTML = `
            <h3>Customer Found</h3>
            <p>Customer ID: ${result.customerId}</p>
            <p>Name: ${escapeHTML(result.name)}</p>
            <p>DOB: ${escapeHTML(result.dob)}</p>
            <p>Mobile: ${escapeHTML(result.mobile)}</p>
            <p>Address: ${escapeHTML(result.address)}</p>
            <p>KYC: ${escapeHTML(result.kyc)}</p>
        `;
    } catch (error) {
        document.getElementById("searchResult").textContent =
            "Unable to connect to server.";
    }
});

function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

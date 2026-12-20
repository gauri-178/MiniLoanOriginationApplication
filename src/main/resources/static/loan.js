
document.getElementById("loanForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const form = new FormData(this);
    const data = new URLSearchParams(form);

    const result = document.getElementById("loanResult");
    result.innerHTML = "Processing application...";

    try {
        const response = await fetch("/api/loans/create", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data
        });

        const answer = await response.json();

        if (!response.ok) {
            result.innerHTML = `<p>${answer.message}</p>`;
            return;
        }

        result.innerHTML = `
            <h3>${answer.message}</h3>
            <p>Application ID: ${answer.applicationId}</p>
            <p>Application Number: ${answer.applicationNumber}</p>
            <p>Status: ${answer.status}</p>
            <p>Proposed EMI: ₹${answer.emi}</p>
            <p>FOIR: ${answer.foir}%</p>
            <p>Eligibility: ${answer.reason}</p>
        `;

        this.reset();

    } catch (error) {
        result.innerHTML = "<p>Unable to connect to the server.</p>";
    }
});


document.getElementById("reviewForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const form = new FormData(this);
    const data = new URLSearchParams(form);

    const decision = document.getElementById("decision").value;
    const reason = document.getElementById("reason").value.trim();
    const result = document.getElementById("reviewResult");

    if (decision === "REJECTED" && !reason) {
        result.textContent = "Please enter a reason for rejection.";
        return;
    }

    result.textContent = "Submitting decision...";

    try {
        const response = await fetch("/api/loans/review", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: data
        });

        const answer = await response.json();

        result.textContent = answer.message;

        if (response.ok) {
            this.reset();
        }

    } catch (error) {
        result.textContent = "Unable to connect to the server.";
    }
});

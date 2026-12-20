document.getElementById("disbursementForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const data = new URLSearchParams();

        data.append("applicationId",
            document.getElementById("applicationId").value);

        data.append("performedBy",
            document.getElementById("performedBy").value);

        const result = document.getElementById("result");

        try {
            const response = await fetch("/api/loans/disburse", {
                method: "POST",
                body: data
            });

            const output = await response.json();

            result.textContent = output.message;
            result.style.color = response.ok ? "green" : "red";

        } catch (error) {
            result.textContent = "Unable to connect to the server.";
            result.style.color = "red";
        }
    });
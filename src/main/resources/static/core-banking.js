
async function loadRecords() {

    const message = document.getElementById("message");
    const tbody = document.getElementById("recordsBody");

    message.textContent = "Loading records...";
    tbody.innerHTML = "";

    try {
        const response = await fetch("/api/core-banking");
        const records = await response.json();

        if (!response.ok) {
            throw new Error(records.message);
        }

        if (records.length === 0) {
            message.textContent = "No disbursed loan records found.";
            return;
        }

        message.textContent = records.length + " record(s) found.";

        records.forEach(record => {

            const row = document.createElement("tr");

            const values = [
                record.applicationId,
                record.customerId,
                record.customerName,
                record.address,
                record.dob,
                record.kyc,
                record.approvedAmount,
                record.disbursedAmount,
                record.disbursedDate
            ];

            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value ?? "";
                row.appendChild(cell);
            });

            tbody.appendChild(row);
        });

    } catch (error) {
        message.textContent = "Unable to load Core Banking records.";
    }
}

loadRecords();

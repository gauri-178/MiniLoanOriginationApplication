
async function loadReports() {
    const message = document.getElementById("message");

    try {
        const response = await fetch("/api/reports/summary");

        if (!response.ok) {
            throw new Error("Unable to fetch reports");
        }

        const data = await response.json();

        document.getElementById("totalCustomers").textContent =
            data.totalCustomers;

        document.getElementById("totalApplications").textContent =
            data.totalApplications;

        document.getElementById("approvedLoans").textContent =
            data.approvedLoans;

        document.getElementById("rejectedLoans").textContent =
            data.rejectedLoans;

        document.getElementById("disbursedLoans").textContent =
            data.disbursedLoans;

        document.getElementById("totalDisbursedAmount").textContent =
            "₹" + Number(data.totalDisbursedAmount).toLocaleString("en-IN");

        message.textContent = "Reports loaded successfully.";

    } catch (error) {
        message.textContent =
            "Error loading reports. Please check the server and API.";
        console.error(error);
    }
}

loadReports();

(() => {
    const canvas = document.getElementById("economics-chart");
    if (!canvas || typeof Chart === "undefined") return;

    const labels = [
        canvas.dataset.discounts,
        canvas.dataset.rewards,
        canvas.dataset.hosting,
        canvas.dataset.activation
    ];
    const planned = canvas.dataset.planned.split(",").map(Number);
    const spent = canvas.dataset.spent.split(",").map(Number);

    new Chart(canvas, {
        type: "bar",
        data: {
            labels,
            datasets: [
                { label: canvas.dataset.plannedLabel, data: planned, backgroundColor: "#176b45" },
                { label: canvas.dataset.spentLabel, data: spent, backgroundColor: "#d6a64f" }
            ]
        },
        options: {
            responsive: true,
            plugins: { legend: { position: "bottom" } },
            scales: { y: { beginAtZero: true, ticks: { callback: value => `₹${value}` } } }
        }
    });
})();

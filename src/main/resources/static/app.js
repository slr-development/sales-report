async function loadStock() {

    const res = await fetch("/api/reports/stock");
    const data = await res.json();

    let html = "";

    let currentDiv = null;
    let subO = 0, subR = 0, subI = 0, subC = 0;
    let totO = 0, totR = 0, totI = 0, totC = 0;

    data.forEach((r, idx) => {

        if (currentDiv !== null && currentDiv !== r.divCode) {
            html += `
                <tr class="subtotal">
                    <td colspan="2" class="text-center fw-bold">Subtotal – ${currentDiv}</td>
                    <td class="text-center">${subO.toFixed(2)}</td>
                    <td class="text-center">${subR.toFixed(2)}</td>
                    <td class="text-center">${subI.toFixed(2)}</td>
                    <td class="text-center">${subC.toFixed(2)}</td>
                </tr>`;
            subO = subR = subI = subC = 0;
        }

        currentDiv = r.divCode;

        const o = r.openingQty ?? 0;
        const rc = r.receiptQty ?? 0;
        const isd = r.issuedQty ?? 0;
        const cl = r.closingQty ?? 0;

        html += `
            <tr>
                <td class="text-center">${r.divCode}</td>
                <td class="text-right">${r.itemName}</td>
                <td class="text-center">${o}</td>
                <td class="text-center">${rc}</td>
                <td class="text-center">${isd}</td>
                <td class="text-center">${cl}</td>
            </tr>`;

        subO += o; subR += rc; subI += isd; subC += cl;
        totO += o; totR += rc; totI += isd; totC += cl;

        if (idx === data.length - 1) {
            html += `
                <tr class="subtotal">
                    <td colspan="2" class="text-center fw-bold">Subtotal – ${currentDiv}</td>
                    <td class="text-center">${subO.toFixed(2)}</td>
                    <td class="text-center">${subR.toFixed(2)}</td>
                    <td class="text-center">${subI.toFixed(2)}</td>
                    <td class="text-center">${subC.toFixed(2)}</td>
                </tr>`;
        }
    });

    html += `
        <tr class="grand-total">
            <td colspan="2" class="text-center fw-bold">GRAND TOTAL</td>
            <td class="text-center">${totO.toFixed(2)}</td>
            <td class="text-center">${totR.toFixed(2)}</td>
            <td class="text-center">${totI.toFixed(2)}</td>
            <td class="text-center">${totC.toFixed(2)}</td>
        </tr>`;

    document.getElementById("stockTable").innerHTML = html;
}


loadStock();

async function loadSales() {
    let from = document.getElementById("fromDate").value;
    let to = document.getElementById("toDate").value;


    console.log("Fetching sales from", from, "to", to);

    try {
        const tbody = document.getElementById("salesTable");
        tbody.innerHTML = '依靠<td colspan="8" class="text-center"><div class="loader"></div>依靠</div>';

        const res = await fetch(
            `/api/reports/sales-pending?fromDate=${from}&toDate=${to}`
        );

        if (!res.ok) {
            throw new Error("Sales API error");
        }

        const data = await res.json();
        console.log("Sales API data:", data);

        let html = "";

        // HANDLE EMPTY RESULT
        if (!data || data.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="8" class="text-center fw-bold">
                        No records found
                    </td>
                </tr>
            `;
            return;
        }

        let currentDiv = null;
        let subO = 0, subE = 0, subB = 0;
        let totO = 0, totE = 0, totB = 0;

        data.forEach((r, idx) => {
            if (currentDiv !== null && currentDiv !== r.divCode) {
                html += `
                    <tr class="subtotal">
                        <td colspan="5" class="text-center fw-bold">
                            Subtotal – ${currentDiv}
                        </td>
                        <td class="text-center">${subO.toFixed(2)}</td>
                        <td class="text-center">${subE.toFixed(2)}</td>
                        <td class="text-center">${subB.toFixed(2)}</td>
                    </tr>`;
                subO = subE = subB = 0;
            }

            currentDiv = r.divCode;

            // SAFER FIELD NAMES
            const oq = r.orderQty ?? 0;
            const eq = r.executedQty ?? r.executedInQty ?? 0;
            const bq = r.balanceQty ?? r.balanceInQty ?? 0;

            html += `
                <tr>
                    <td class="text-center">${r.divCode || '-'}</td>
                    <td class="text-center">${r.customerName || '-'}</td>
                    <td class="text-center">${r.orderNo || '-'}</td>
                    <td class="text-center">${r.orderDate || '-'}</td>
                    <td class="text-center">${r.itemName || '-'}</td>
                    <td class="text-center">${oq}</td>
                    <td class="text-center">${eq}</td>
                    <td class="text-center">${bq}</td>
                </tr>`;

            subO += oq; subE += eq; subB += bq;
            totO += oq; totE += eq; totB += bq;

            if (idx === data.length - 1) {
                html += `
                    <tr class="subtotal">
                        <td colspan="5" class="text-center fw-bold">
                            Subtotal – ${currentDiv}
                        </td>
                        <td class="text-center">${subO.toFixed(2)}</td>
                        <td class="text-center">${subE.toFixed(2)}</td>
                        <td class="text-center">${subB.toFixed(2)}</td>
                    </tr>`;
            }
        });

        html += `
            <tr class="grand-total">
                <td colspan="5" class="text-center fw-bold">GRAND TOTAL</td>
                <td class="text-center">${totO.toFixed(2)}</td>
                <td class="text-center">${totE.toFixed(2)}</td>
                <td class="text-center">${totB.toFixed(2)}</td>
            </tr>`;

        tbody.innerHTML = html;

    } catch (error) {
        console.error("Error loading sales:", error);
        document.getElementById("salesTable").innerHTML = `
            <tr>
                <td colspan="8" class="text-center text-danger">
                    Error loading data. Please try again.
                </td>
            </tr>
        `;
    }
}

// ✅ Helper function to format date as YYYY-MM-DD
function formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

// ✅ Add this to your window.onload or DOMContentLoaded
document.addEventListener("DOMContentLoaded", function() {
    // Set default dates for Sales Pending
    const today = new Date();
    const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1);

    const fromInput = document.getElementById("fromDate");
    const toInput = document.getElementById("toDate");

    if (fromInput && toInput) {
        fromInput.value = formatDate(firstDayOfMonth);
        toInput.value = formatDate(today);
    }

    // Load the data
    loadSales();
})
/* Billwise Aging Report*/
async function loadAging() {

    try {
        const res = await fetch("/api/reports/aging");

        if (!res.ok) {
            alert("Aging API error");
            return;
        }

        const data = await res.json();
        const tbody = document.getElementById("agingTable");

        // ✅ EMPTY DATA
        if (!data || data.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="13" class="text-center fw-bold">
                        No records found
                    </td>
                </tr>`;
            return;
        }

        // ✅ SORT BY CUSTOMER (IMPORTANT)
        data.sort((a, b) =>
            (a.customerName || "").localeCompare(b.customerName || "")
        );

        let html = "";

        let currentCustomer = null;

        let subLedger = 0, sub0 = 0, sub11 = 0, sub21 = 0, sub31 = 0;
        let totLedger = 0, tot0 = 0, tot11 = 0, tot21 = 0, tot31 = 0;

        data.forEach((r, idx) => {

            const cust = r.customerName || "N.A.";

            // ✅ CUSTOMER CHANGE → PRINT SUBTOTAL
            if (currentCustomer !== null && currentCustomer !== cust) {
                html += getSubtotalRow(currentCustomer, subLedger, sub0, sub11, sub21, sub31);
                subLedger = sub0 = sub11 = sub21 = sub31 = 0;
            }

            currentCustomer = cust;

            // ✅ SAFE NUMBERS
            const ledger = Number(r.ledgerBalance) || 0;
            const d0 = Number(r.days0To10) || 0;
            const d11 = Number(r.days11To20) || 0;
            const d21 = Number(r.days21To30) || 0;
            const d31 = Number(r.days31Above) || 0;

            html += `
                <tr>
                    <td class="text-center">${r.divCode || ""}</td>
                    <td>${cust}</td>
                    <td>${r.agentName || ""}</td>
                    <td class="text-center">${r.vrno || ""}</td>
                    <td class="text-center">${r.vrdate || ""}</td>
                    <td class="text-center">${r.dueDate || ""}</td>
                    <td class="text-center">${r.creditDays || ""}</td>
                    <td class="text-center">${r.overDueDays || ""}</td>
                    <td class="text-center">${ledger.toFixed(2)}</td>
                    <td class="text-center">${d0.toFixed(2)}</td>
                    <td class="text-center">${d11.toFixed(2)}</td>
                    <td class="text-center">${d21.toFixed(2)}</td>
                    <td class="text-center">${d31.toFixed(2)}</td>
                </tr>`;

            // ✅ SUBTOTAL
            subLedger += ledger;
            sub0 += d0;
            sub11 += d11;
            sub21 += d21;
            sub31 += d31;

            // ✅ GRAND TOTAL
            totLedger += ledger;
            tot0 += d0;
            tot11 += d11;
            tot21 += d21;
            tot31 += d31;

            // ✅ LAST ROW SUBTOTAL
            if (idx === data.length - 1) {
                html += getSubtotalRow(currentCustomer, subLedger, sub0, sub11, sub21, sub31);
            }
        });

        // ✅ GRAND TOTAL
        html += `
            <tr class="grand-total">
                <td colspan="8" class="text-center fw-bold">GRAND TOTAL</td>
                <td class="text-center">${totLedger.toFixed(2)}</td>
                <td class="text-center">${tot0.toFixed(2)}</td>
                <td class="text-center">${tot11.toFixed(2)}</td>
                <td class="text-center">${tot21.toFixed(2)}</td>
                <td class="text-center">${tot31.toFixed(2)}</td>
            </tr>`;

        tbody.innerHTML = html;

    } catch (e) {
        console.error("Aging Error:", e);
        alert("Error loading aging report");
    }
}


/* ✅ SUBTOTAL ROW (CUSTOMER BASED) */
function getSubtotalRow(customer, l, d0, d11, d21, d31) {
    return `
        <tr class="subtotal">
            <td colspan="8" class="text-center fw-bold">
                Subtotal – ${customer}
            </td>
            <td class="text-center">${l.toFixed(2)}</td>
            <td class="text-center">${d0.toFixed(2)}</td>
            <td class="text-center">${d11.toFixed(2)}</td>
            <td class="text-center">${d21.toFixed(2)}</td>
            <td class="text-center">${d31.toFixed(2)}</td>
        </tr>`;
}
loadAging();

function exportTableToExcel(tableId, fileName) {

    const table = document.getElementById(tableId);

    if (!table || table.rows.length === 0) {
        alert("No data to export");
        return;
    }

    // Clone table with header
    let exportTable = document.createElement("table");

    const header = table.closest("table").querySelector("thead").cloneNode(true);
    exportTable.appendChild(header);

    exportTable.appendChild(table.cloneNode(true));

    const wb = XLSX.utils.book_new();
    const ws = XLSX.utils.table_to_sheet(exportTable);

    XLSX.utils.book_append_sheet(wb, ws, "Report");

    XLSX.writeFile(wb, fileName + ".xlsx");
}
// ================== STOCK ==================
function exportStock() {
    exportTableToExcel("stockTable", "Stock_Report");
}


// ================== SALES ==================
function exportSales() {
    exportTableToExcel("salesTable", "Sales_Pending_Report");
}


// ================== AGING ==================
function exportAgingToExcel() {
    exportTableToExcel("agingTable", "Customer_Aging_Report");
}



/* ================================
   Customer Aging Summary Report
   (NO SUBTOTALS)
================================ */

async function loadAgingSum() {

    const tbody = document.getElementById("agingSumTable");
    if (!tbody) return;

    const res = await fetch("/api/reports/agingsum");
    if (!res.ok) return;

    const data = await res.json();

    if (!data || data.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="10" class="text-center fw-bold">
                    No records found
                </td>
            </tr>`;
        return;
    }

    let html = "";
    let totLedger = 0, totDue = 0, totNotDue = 0;
    let tot0 = 0, tot11 = 0, tot21 = 0, tot31 = 0;

    data.forEach(r => {

        const ledger = Number(r.ledgerBalance) || 0;
        const due = Number(r.dueAmount) || 0;
        const notDue = Number(r.notDueAmount) || 0;

        const d0 = Number(r.days0To10) || 0;
        const d11 = Number(r.days11To20) || 0;
        const d21 = Number(r.days21To30) || 0;
        const d31 = Number(r.days31Above) || 0;

        html += `
            <tr>
                <td class="text-center">${r.divCode}</td>
                <td>${r.customerName}</td>
                <td>${r.agentName}</td>
                <td class="text-end">${ledger.toFixed(2)}</td>
                <td class="text-end">${due.toFixed(2)}</td>
                <td class="text-end">${notDue.toFixed(2)}</td>
                <td class="text-end">${d0.toFixed(2)}</td>
                <td class="text-end">${d11.toFixed(2)}</td>
                <td class="text-end">${d21.toFixed(2)}</td>
                <td class="text-end">${d31.toFixed(2)}</td>
            </tr>`;

        totLedger += ledger;
        totDue += due;
        totNotDue += notDue;
        tot0 += d0;
        tot11 += d11;
        tot21 += d21;
        tot31 += d31;
    });

    html += `
        <tr class="grand-total">
            <td colspan="3" class="text-center fw-bold">GRAND TOTAL</td>
            <td class="text-end fw-bold">${totLedger.toFixed(2)}</td>
            <td class="text-end fw-bold">${totDue.toFixed(2)}</td>
            <td class="text-end fw-bold">${totNotDue.toFixed(2)}</td>
            <td class="text-end fw-bold">${tot0.toFixed(2)}</td>
            <td class="text-end fw-bold">${tot11.toFixed(2)}</td>
            <td class="text-end fw-bold">${tot21.toFixed(2)}</td>
            <td class="text-end fw-bold">${tot31.toFixed(2)}</td>
        </tr>`;

    tbody.innerHTML = html;
}
``
/* ================================
   LOAD WHEN TAB IS SHOWN
   + LOAD IF ALREADY ACTIVE ✅
================================ */
document.addEventListener("DOMContentLoaded", () => {

    const agingSumTab = document.querySelector('a[href="#agingsum"]');

    if (!agingSumTab) return;

    // ✅ Correct Bootstrap event
    agingSumTab.addEventListener("shown.bs.tab", () => {
        loadAgingSum();
    });

    // ✅ If already active on page load
    if (agingSumTab.classList.contains("active")) {
        loadAgingSum();
    }
});

/* ================================
   LOAD ONLY WHEN TAB IS OPENED
   (IMPORTANT: pill, not tab)
================================ */
document.addEventListener("DOMContentLoaded", () => {

    const agingSumTab = document.querySelector('a[href="#agingsum"]');

    if (agingSumTab) {
        agingSumTab.addEventListener("shown.bs.pill", () => {
            loadAgingSum();
        });
    }
});

function exportTableToExcel(tableId, fileName) {

    const table = document.getElementById(tableId);

    if (!table || table.rows.length === 0) {
        alert("No data to export");
        return;
    }

    // Clone table with header
    let exportTable = document.createElement("table");

    const header = table.closest("table").querySelector("thead").cloneNode(true);
    exportTable.appendChild(header);

    exportTable.appendChild(table.cloneNode(true));

    const wb = XLSX.utils.book_new();
    const ws = XLSX.utils.table_to_sheet(exportTable);

    XLSX.utils.book_append_sheet(wb, ws, "Report");

    XLSX.writeFile(wb, fileName + ".xlsx");
}
// ================== STOCK ==================
function exportStock() {
    exportTableToExcel("stockTable", "Stock_Report");
}


// ================== SALES ==================
function exportSales() {
    exportTableToExcel("salesTable", "Sales_Pending_Report");
}


// ================== AGING ==================
function exportAgingToExcel() {
    exportTableToExcel("agingTable", "Customer_Aging_Report");
}

// ================== AGING ==================
function exportAgingSumToExcel() {
    exportTableToExcel("agingSumTable", "Customer_Aging_Sum_Report");
}

// Load KPI when Sales Summary tab opens
document.querySelector('a[href="#salesSummary"]')
    .addEventListener('shown.bs.tab', function () {

        const fromDate = document.getElementById('salesFromDate').value;
        const toDate   = document.getElementById('salesToDate').value;

        if (!fromDate || !toDate) return;

        fetch(`/sales-summary/kpis?fromDate=${fromDate}&toDate=${toDate}`)
            .then(res => res.json())
            .then(data => {
                document.getElementById('todayQty').innerText =
                    data.todayQty || 0;
                document.getElementById('yesterdayQty').innerText =
                    data.yesterdayQty || 0;
                document.getElementById('monthQty').innerText =
                    data.monthQty || 0;
            });
    });

// Load details on card click

function loadSalesSummaryByDate() {

    const fromDate = document.getElementById('salesFromDate').value;
    const toDate   = document.getElementById('salesToDate').value;

    if (!fromDate || !toDate) {
        alert("Please select From Date and To Date");
        return;
    }

    // ✅ KPI ONLY
    fetch(`/sales-summary/kpis?fromDate=${fromDate}&toDate=${toDate}`)
        .then(res => res.json())
        .then(data => {
            document.getElementById('todayQty').innerText =
                data.todayQty || 0;
            document.getElementById('yesterdayQty').innerText =
                data.yesterdayQty || 0;
            document.getElementById('monthQty').innerText =
                data.monthQty || 0;
        });

    // ✅ CLEAR DETAILS TABLE
    document.getElementById('salesSummaryTable').innerHTML =
        '<tr><td colspan="6" class="text-center">Click a card to view details</td></tr>';
}

function loadSalesSummaryByDate() {

    const fromDate = document.getElementById('salesFromDate').value;
    const toDate   = document.getElementById('salesToDate').value;

    if (!fromDate || !toDate) {
        alert("Please select From Date and To Date");
        return;
    }

    // ✅ KPI
    fetch(`/sales-summary/kpis?fromDate=${fromDate}&toDate=${toDate}`)
        .then(res => {
            if (!res.ok) throw new Error("KPI API failed");
            return res.json();
        })
        .then(data => {
            document.getElementById('todayQty').textContent =
                data.todayQty ?? 0;
            document.getElementById('yesterdayQty').textContent =
                data.yesterdayQty ?? 0;
            document.getElementById('monthQty').textContent =
                data.monthQty ?? 0;
        })
        .catch(err => console.error(err));

    // ✅ DETAILS
    fetch(`/sales-summary/details?fromDate=${fromDate}&toDate=${toDate}`)
        .then(res => res.json())
        .then(data => {

            const tbody = document.getElementById('salesSummaryTable');
            tbody.innerHTML = '';

            if (!data || data.length === 0) {
                tbody.innerHTML =
                    `<tr><td colspan="6" class="text-center">No Data</td></tr>`;
                return;
            }

            let totalQty = 0;

            data.forEach(r => {
                const qty = Number(r.qty) || 0;
                totalQty += qty;

                tbody.innerHTML += `
                    <tr>
                        <td>${r.customerName}</td>
                        <td class="text-center">${r.invoiceNo}</td>
                        <td class="text-center">${r.invoiceDate}</td>
                        <td class="text-center">${r.itemName}</td>
                        <td class="text-center">${r.uom}</td>
                        <td class="text-end">${qty.toFixed(2)}</td>
                    </tr>`;
            });

            document.getElementById("salesSummaryFooter").innerHTML = `
                <tr class="fw-bold table-light">
                    <td colspan="5" class="text-end">TOTAL</td>
                    <td class="text-end">${totalQty.toFixed(2)}</td>
                </tr>`;
        });
}
function loadDetailsByCard(type, cardEl) {
    highlightCard(cardEl);
    let toDate = document.getElementById('salesToDate').value;

    if (!toDate) {
        alert("Please select To Date");
        return;
    }
    showTableLoader()
    let fromDate;
    const d = new Date(toDate);

    if (type === 'TODAY') {
        fromDate = toDate;
    }
    else if (type === 'YESTERDAY') {
        d.setDate(d.getDate() - 1);
        fromDate = d.toISOString().split('T')[0];
        toDate = fromDate;
    }
    else { // ✅ MONTH
        fromDate = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-01`;
    }

    // ✅ LOAD DETAILS ONLY
    fetch(`/sales-summary/details?fromDate=${fromDate}&toDate=${toDate}`)
        .then(res => res.json())
        .then(data => {

            const tbody = document.getElementById('salesSummaryTable');
            tbody.innerHTML = '';

            if (!data || data.length === 0) {
                tbody.innerHTML =
                    '<tr><td colspan="6" class="text-center">No Data</td></tr>';
                return;
            }

            let totalQty = 0;

            data.forEach(r => {

                const qty = Number(r.qty) || 0;
                totalQty += qty;

                tbody.innerHTML += `
        <tr>
            <td>${r.customerName}</td>
            <td>${r.invoiceNo}</td>
            <td>${r.invoiceDate}</td>
            <td>${r.itemName}</td>
            <td>${r.uom}</td>
            <td class="text-end">${qty.toFixed(2)}</td>
        </tr>`;
            });
            document.getElementById("salesSummaryFooter").innerHTML = "";

            document.getElementById("salesSummaryFooter").innerHTML = `
    <tr class="fw-bold table-light">
        <td colspan="5" class="text-end">TOTAL</td>
        <td class="text-end">${totalQty.toFixed(2)}</td>
    </tr>`;
        });
}


function getCurrentMonthRange() {

    const today = new Date();

    // First day of current month
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);

    function formatDate(d) {
        const year = d.getFullYear();
        const month = String(d.getMonth() + 1).padStart(2, '0');
        const day = String(d.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
    }

    return {
        fromDate: formatDate(firstDay),
        toDate: formatDate(today)
    };
}

window.onload = function () {

    const { fromDate, toDate } = getCurrentMonthRange();

    const fromInput = document.getElementById("salesFromDate");
    const toInput = document.getElementById("salesToDate");

    if (fromInput && toInput) {
        fromInput.value = fromDate;
        toInput.value = toDate;
    }

    // load data automatically
    loadSalesSummaryByDate();
};


function clearCardSelection() {
    document.querySelectorAll(".kpi-card")
        .forEach(c => c.classList.remove("active"));
}

function highlightCard(el) {
    clearCardSelection();
    el.classList.add("active");
}
function showTableLoader() {
    document.getElementById("salesSummaryTable").innerHTML =
        `<tr>
            <td colspan="6" class="loader"></td>
         </tr>`;
}
function exportSalesSummary() {
    exportTableToExcel("salesSummaryTable", "Sales_Summary_Report");
}
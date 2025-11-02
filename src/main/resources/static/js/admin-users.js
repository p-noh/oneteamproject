const apiBase = "/api/admin/users";
let currentPage = 0;
const pageSize = 10;

document.addEventListener("DOMContentLoaded", () => {
    loadUsers();

    document.getElementById("searchBtn").addEventListener("click", () => {
        currentPage = 0;
        loadUsers();
    });

    document.getElementById("userFilter").addEventListener("change", () => {
        currentPage = 0;
        loadUsers();
    });

    document.getElementById("applyStatusBtn").addEventListener("click", applyBulkStatus);

    document.getElementById("selectAll").addEventListener("change", (e) => {
        const checked = e.target.checked;
        document.querySelectorAll(".row-check").forEach(cb => cb.checked = checked);
    });
});

async function loadUsers(page = currentPage) {
    const excludeWithdrawal = document.getElementById("userFilter").value;
    const searchType = document.getElementById("searchType").value;
    const keyword = document.getElementById("keyword").value.trim();

    const params = new URLSearchParams();
    if (excludeWithdrawal !== "") params.append("excludeWithdrawal", excludeWithdrawal);
    if (keyword) {
        params.append("searchType", searchType);
        params.append("keyword", keyword);
    }
    params.append("page", page);
    params.append("size", pageSize);

    const res = await fetch(`${apiBase}?${params}`);
    const json = await res.json();

    renderTable(json.data.content);
    renderPagination(json.data.pageNumber, json.data.totalPages);
}

function renderTable(users) {
    const tbody = document.getElementById("userTableBody");
    tbody.innerHTML = "";

    if (!users || users.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" class="empty">회원이 없습니다.</td></tr>`;
        return;
    }

    users.forEach(user => {
        const tr = document.createElement("tr");

        // 상태 클래스 계산
        const statusClass = {
            ACTIVE: 'status-active',
            SUSPENDED: 'status-suspended',
            WITHDRAWN: 'status-withdrawn'
        }[user.userStatus] || '';

        tr.innerHTML = `
            <td><input type="checkbox" class="row-check" data-id="${user.id}"></td>
            <td class="clickable">${user.email}</td>
            <td>${user.userName || "-"}</td>
            <td>${user.nickName || "-"}</td>
            <td><span class="${statusClass}">${user.userStatus}</span></td>
            <td>${user.joinedAt || "-"}</td>
            <td>${user.lastLoginAt || "-"}</td>
        `;

        tr.querySelector(".clickable").addEventListener("click", () => {
            window.location.href = `/admin/users/${user.id}`;
        });

        tbody.appendChild(tr);
    });
}


function renderPagination(pageNumber, totalPages) {
    const container = document.getElementById("pagination");
    container.innerHTML = "";

    if (totalPages <= 1) return;

    const prevBtn = document.createElement("button");
    prevBtn.textContent = "이전";
    prevBtn.disabled = pageNumber === 0;
    prevBtn.addEventListener("click", () => {
        currentPage--;
        loadUsers();
    });

    const nextBtn = document.createElement("button");
    nextBtn.textContent = "다음";
    nextBtn.disabled = pageNumber >= totalPages - 1;
    nextBtn.addEventListener("click", () => {
        currentPage++;
        loadUsers();
    });

    container.append(prevBtn);

    for (let i = 0; i < totalPages; i++) {
        const btn = document.createElement("button");
        btn.textContent = i + 1;
        btn.classList.toggle("active", i === pageNumber);
        btn.addEventListener("click", () => {
            currentPage = i;
            loadUsers();
        });
        container.append(btn);
    }

    container.append(nextBtn);
}

async function applyBulkStatus() {
    const selectedIds = Array.from(document.querySelectorAll(".row-check:checked"))
        .map(cb => parseInt(cb.dataset.id));
    const newStatus = document.getElementById("statusSelect").value;

    if (selectedIds.length === 0) {
        alert("선택된 회원이 없습니다.");
        return;
    }
    if (!newStatus) {
        alert("변경할 상태를 선택하세요.");
        return;
    }

    try{
        const res = await fetch(`${apiBase}/status`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ userIds: selectedIds, status: newStatus })
        });

        const data = await res.json();

        if (!res.ok || !data.success) {
            alert(data.message || "상태 변경 중 오류가 발생했습니다.");
            return;
        }

        alert("상태 변경이 완료되었습니다.");
        loadUsers();

    } catch (err) {
        alert(err.message || "서버 통신 오류가 발생했습니다.");
    }

}

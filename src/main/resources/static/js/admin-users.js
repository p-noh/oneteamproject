const apiBase = "/api/admin/users";
let currentPage = 1;
const pageSize = 10;
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
// ✅ 검색 상태 저장용
let currentSearch = { keyword: "", searchType: "", excludeWithdrawal: "" };

document.addEventListener("DOMContentLoaded", () => {
    loadUsers();

    // 검색 버튼
    document.getElementById("searchBtn").addEventListener("click", () => {
        const keyword = document.getElementById("keyword").value.trim();
        const searchType = document.getElementById("searchType").value;
        const excludeWithdrawal = document.getElementById("userFilter").value;
        currentSearch = { keyword, searchType, excludeWithdrawal };
        loadUsers(1);
    });

    // 회원 상태 필터 변경 시
    document.getElementById("userFilter").addEventListener("change", () => {
        currentSearch.excludeWithdrawal = document.getElementById("userFilter").value;
        loadUsers(1);
    });

    // 일괄 상태 변경 버튼
    document.getElementById("applyStatusBtn").addEventListener("click", applyBulkStatus);

    // 전체선택 체크박스
    document.getElementById("selectAll").addEventListener("change", (e) => {
        const checked = e.target.checked;
        document.querySelectorAll(".row-check").forEach(cb => cb.checked = checked);
    });
});

// --- 유저 목록 로드
async function loadUsers(page = currentPage) {
    currentPage = page;

    const { keyword, searchType, excludeWithdrawal } = currentSearch;
    let url;

    if (keyword) {
        // ✅ 검색 중
        url = `${apiBase}/search?keyword=${encodeURIComponent(keyword)}&searchType=${searchType}`;
    } else {
        // ✅ 기본 목록
        url = `${apiBase}?page=${page}`;
    }

    const params = new URLSearchParams();
    if (excludeWithdrawal !== "") params.append("excludeWithdrawal", excludeWithdrawal);
    params.append("page", page);
    params.append("size", pageSize);

    if (params.toString()) url += `&${params.toString()}`;

    const res = await fetch(url);
    const json = await res.json();
    const data = json.data;

    renderTable(data.content);
    renderPagination(data.page, data.totalPages);
}

// --- 테이블 렌더링
function renderTable(users) {
    const tbody = document.getElementById("userTableBody");
    tbody.innerHTML = "";

    if (!users || users.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" class="empty">회원이 없습니다.</td></tr>`;
        return;
    }

    users.forEach(user => {
        const tr = document.createElement("tr");

        const statusClass = {
            ACTIVE: "status-active",
            SUSPENDED: "status-suspended",
            WITHDRAWN: "status-withdrawn"
        }[user.userStatus] || "";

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

// --- 페이지네이션
function renderPagination(pageNumber, totalPages) {
    const container = document.getElementById("pagination");
    container.innerHTML = "";

    if (totalPages <= 1) return;

    const makeBtn = (label, enabled, onClick, active = false) => {
        const btn = document.createElement("button");
        btn.textContent = label;
        btn.disabled = !enabled;
        if (active) btn.classList.add("active");
        btn.addEventListener("click", onClick);
        return btn;
    };

    const prevBtn = makeBtn("이전", pageNumber > 1, () => loadUsers(pageNumber - 1));
    container.append(prevBtn);

    const maxButtons = 5;
    let startPage = Math.max(1, pageNumber - Math.floor(maxButtons / 2));
    let endPage = Math.min(totalPages, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1)
        startPage = Math.max(1, endPage - maxButtons + 1);

    for (let i = startPage; i <= endPage; i++) {
        container.append(makeBtn(i, true, () => loadUsers(i), i === pageNumber));
    }

    const nextBtn = makeBtn("다음", pageNumber < totalPages, () => loadUsers(pageNumber + 1));
    container.append(nextBtn);
}

// --- 일괄 상태 변경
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

    try {
        const res = await fetch(`${apiBase}/status`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },
            body: JSON.stringify({ userIds: selectedIds, status: newStatus })
        });

        const data = await res.json();

        if (!res.ok || !data.success) {
            alert(data.message || "상태 변경 중 오류가 발생했습니다.");
            return;
        }

        alert("상태 변경이 완료되었습니다.");
        await loadUsers(1); // ✅ 첫 페이지로 리로드
    } catch (err) {
        alert(err.message || "서버 통신 오류가 발생했습니다.");
    }
}

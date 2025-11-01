const userId = document.querySelector(".admin-container")?.dataset.userId;

// ===== 공통: 페이징 호출 시 보정 =====
function pageParam(page) {
    return page < 0 ? 0 : page; // 안정성
}

// ===== 프로필 =====
async function loadProfile() {
    const res = await fetch(`/api/admin/users/${userId}`);
    const json = await res.json();
    const u = json.data;

    document.querySelector("#userName").textContent = u.userName || "-";
    document.querySelector("#nickName").textContent = u.nickName || "-";
    document.querySelector("#email").textContent = u.email || "-";
    document.querySelector("#userStatus").textContent = u.userStatus || "-";
    document.querySelector("#birthDate").textContent = u.birthDate || "-";
    document.querySelector("#joinedAt").textContent = u.joinedAt || "-";
    document.querySelector("#lastLoginAt").textContent = u.lastLoginAt || "-";
    document.querySelector("#profileImage").src = u.profileThumbUrl || "/img/avatar-default.png";
    document.querySelector("#statusSelect").value = u.userStatus || "ACTIVE";
}

// ===== 상태 변경 =====
async function applyStatusChange() {
    const newStatus = document.querySelector("#statusSelect").value;
    const res = await fetch(`/api/admin/users/${userId}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ userStatus: newStatus }),
    });
    if (!res.ok) return alert("상태 변경 실패");
    alert("상태가 변경되었습니다.");
    loadProfile();
}

// ===== 데이터 로드 공용 함수 =====
async function loadPagedData(url, tableSel, pageSel, page = 0) {
    const res = await fetch(`${url}?page=${pageParam(page)}`);
    const json = await res.json();
    const pageData = json.data;
    const tbody = document.querySelector(`${tableSel} tbody`);
    const rows = pageData.content || [];

    if (rows.length === 0) {
        tbody.innerHTML = `<tr><td colspan="5" class="empty">데이터 없음</td></tr>`;
        renderPagination(pageData, pageSel, () => {});
        return;
    }

    const isPost = tableSel.includes("post");
    tbody.innerHTML = rows.map(item => {
        const id = isPost ? item.postId : item.commentId;
        const title = isPost ? item.title : item.commentContent;
        const status = item.deletedAt ? `<span class="status withdrawn">삭제됨</span>` : `<span class="status active">활성</span>`;
        const createdAt = item.createdAt || "-";

        return `<tr>
            <td><input type="checkbox" value="${id}"></td>
            <td>${id}</td>
            <td>${title}</td>
            <td>${status}</td>
            <td>${createdAt}</td>
        </tr>`;
    }).join("");

    renderPagination(pageData, pageSel, isPost ? loadPosts : loadComments);
}

// ===== 페이지네이션 렌더링 =====
function renderPagination(pageData, containerSel, callback) {
    const container = document.querySelector(containerSel);
    container.innerHTML = "";
    if (!pageData || pageData.totalPages <= 1) return;

    const current = pageData.number;
    for (let i = 0; i < pageData.totalPages; i++) {
        const btn = document.createElement("button");
        btn.textContent = i + 1;
        btn.classList.toggle("active", i === current);
        btn.addEventListener("click", () => callback(i));
        container.appendChild(btn);
    }
}

// ===== 개별 로드 =====
function loadPosts(page = 0) {
    loadPagedData(`/api/admin/users/${userId}/posts`, "#postTable", "#postPagination", page);
}
function loadComments(page = 0) {
    loadPagedData(`/api/admin/users/${userId}/comments`, "#commentTable", "#commentPagination", page);
}

// ===== 삭제 로직 =====
async function deleteSelected(type) {
    const tableSel = type === "post" ? "#postTable" : "#commentTable";
    const ids = [...document.querySelectorAll(`${tableSel} input[type=checkbox]:checked`)].map(ch => ch.value);
    if (ids.length === 0) return alert("선택된 항목이 없습니다.");
    if (!confirm("정말 삭제하시겠습니까?")) return;

    const api = type === "post" ? "/api/admin/posts/bulk" : "/api/admin/comments/bulk";
    const res = await fetch(api, {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(ids),
    });
    if (!res.ok) return alert("삭제 실패");
    alert("삭제 완료되었습니다.");
    if (type === "post") loadPosts();
    else loadComments();
}

// ===== 탭 전환 =====
function setupTabs() {
    document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
            btn.classList.add("active");

            document.querySelectorAll(".tab-content").forEach(t => (t.style.display = "none"));
            document.querySelector(`#${btn.dataset.tab}`).style.display = "block";

            if (btn.dataset.tab === "activityTab") loadPosts();
        });
    });

    document.querySelectorAll(".sub-tab-btn").forEach(sub => {
        sub.addEventListener("click", () => {
            document.querySelectorAll(".sub-tab-btn").forEach(s => s.classList.remove("active"));
            sub.classList.add("active");

            document.querySelectorAll(".sub-tab-content").forEach(c => (c.style.display = "none"));
            document.querySelector(`#${sub.dataset.subtab}`).style.display = "block";

            if (sub.dataset.subtab === "postTab") loadPosts();
            else loadComments();
        });
    });
}

// ===== 초기 이벤트 =====
document.addEventListener("DOMContentLoaded", () => {
    loadProfile();
    setupTabs();

    document.querySelector("#applyStatusBtn").addEventListener("click", applyStatusChange);
    document.querySelector("#deletePostsBtn").addEventListener("click", () => deleteSelected("post"));
    document.querySelector("#deleteCommentsBtn").addEventListener("click", () => deleteSelected("comment"));

    // 전체선택
    document.querySelector("#selectAllPosts").addEventListener("change", e => {
        document.querySelectorAll("#postTable tbody input[type=checkbox]").forEach(ch => (ch.checked = e.target.checked));
    });
    document.querySelector("#selectAllComments").addEventListener("change", e => {
        document.querySelectorAll("#commentTable tbody input[type=checkbox]").forEach(ch => (ch.checked = e.target.checked));
    });
});

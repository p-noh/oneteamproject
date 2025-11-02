// ====== 공통 설정 ======
const userApiBase = '/api/admin/users';
const postApiBase = '/api/admin/posts';
const commentApiBase = '/api/admin/comments';
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

// ====== 공용 Fetch ======
async function apiFetch(url, options = {}) {
    const headers = options.headers || {};
    if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;
    headers['Content-Type'] = 'application/json';
    const res = await fetch(url, { ...options, headers });
    if (!res.ok) {
        const text = await res.text();
        throw new Error(text || `HTTP ${res.status}`);
    }
    return res.json();
}

// ====== DOM ======
const userId = document.querySelector('.admin-container')?.dataset.userId;
const profileTab = document.getElementById('profileTab');
const activityTab = document.getElementById('activityTab');
const postTableBody = document.querySelector('#postTable tbody');
const commentTableBody = document.querySelector('#commentTable tbody');
const postPagination = document.getElementById('postPagination');
const commentPagination = document.getElementById('commentPagination');
const deletePostsBtn = document.getElementById('deletePostsBtn');
const deleteCommentsBtn = document.getElementById('deleteCommentsBtn');

// ====== 상태 ======
let currentPosts = [];
let currentComments = [];
let postPage = 1;
let commentPage = 1;
let postTotalPages = 1;
let commentTotalPages = 1;

// ====== 유틸 ======
function formatDate(str) {
    if (!str) return '-';
    const d = new Date(str);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

// ====== 프로필 로드 ======
async function loadProfile() {
    try {
        const res = await apiFetch(`${userApiBase}/${userId}`);
        const u = res.data;

        document.getElementById('userName').textContent = u.userName || '-';
        document.getElementById('nickName').textContent = u.nickName || '-';
        document.getElementById('email').textContent = u.email || '-';
        document.getElementById('userStatus').textContent = u.userStatus || '-';
        document.getElementById('birthDate').textContent = u.birthDate || '-';
        document.getElementById('joinedAt').textContent = u.joinedAt || '-';
        document.getElementById('lastLoginAt').textContent = u.lastLoginAt || '-';
        document.getElementById('profileImage').src = u.profileThumbUrl || '/img/avatar-default.png';
        document.getElementById('statusSelect').value = u.userStatus;
    } catch (err) {
        console.error('프로필 로드 실패:', err);
    }
}

// ====== 상태 변경 ======
async function updateUserStatus() {
    const newStatus = document.getElementById('statusSelect').value;
    try {
        await apiFetch(`${userApiBase}/${userId}`, {
            method: 'PATCH',
            body: JSON.stringify({ userStatus: newStatus }),
        });
        alert('상태가 변경되었습니다.');
        loadProfile();
    } catch (err) {
        console.error('상태 변경 실패:', err);
        alert('상태 변경 중 오류 발생');
    }
}

// ====== 게시글 / 댓글 목록 로드 ======
async function loadPosts(page = 1) {
    try {
        const res = await apiFetch(`${userApiBase}/${userId}/posts?page=${page - 1}`);
        const data = res.data;
        currentPosts = data.content;
        postPage = data.number + 1;
        postTotalPages = data.totalPages;
        renderTable(currentPosts, postTableBody, 'post');
        renderPagination(postPagination, postTotalPages, postPage, loadPosts);
    } catch (err) {
        console.error('게시글 로드 실패:', err);
        postTableBody.innerHTML = `<tr><td colspan="6" style="text-align:center;color:#dc2626;">데이터 로드 실패</td></tr>`;
    }
}

async function loadComments(page = 1) {
    try {
        const res = await apiFetch(`${userApiBase}/${userId}/comments?page=${page - 1}`);
        const data = res.data;
        currentComments = data.content;
        commentPage = data.number + 1;
        commentTotalPages = data.totalPages;
        renderTable(currentComments, commentTableBody, 'comment');
        renderPagination(commentPagination, commentTotalPages, commentPage, loadComments);
    } catch (err) {
        console.error('댓글 로드 실패:', err);
        commentTableBody.innerHTML = `<tr><td colspan="6" style="text-align:center;color:#dc2626;">데이터 로드 실패</td></tr>`;
    }
}

// ====== 테이블 렌더링 ======
function renderTable(list, tbody, type) {
    tbody.innerHTML = '';
    if (!list?.length) {
        tbody.innerHTML = `<tr><td colspan="5">데이터가 없습니다.</td></tr>`;
        return;
    }

    list.forEach(item => {
        const tr = document.createElement('tr');
        const id = type === 'post' ? item.postId : item.commentId;
        const title = type === 'post' ? item.title : item.postTitle;
        const content = type === 'comment' ? item.content : item.content;
        const board = item.boardName || '-';
        const created = formatDate(item.createdAt);
        const deleted = formatDate(item.deletedAt);
        const deletedClass = item.deletedAt ? 'text-deleted' : 'alive';

        if (type === 'post') {
            tr.innerHTML = `
                <td><input type="checkbox" class="rowCheck" value="${id}"></td>
                <td>${board}</td>
                <td class="clickable-title">${title}</td>
                <td>${created}</td>
                <td class="${deletedClass}">${deleted}</td>
            `;
        } else {
            tr.innerHTML = `
                <td><input type="checkbox" class="rowCheck" value="${id}"></td>
                <td class="clickable-title">${title || '-'}</td>
                <td class="clickable-title">${content}</td>
                <td>${created}</td>
                <td class="${deletedClass}">${deleted}</td>
            `;
        }

        // 게시글 제목 클릭 → 게시글 상세로
        tr.querySelector('.clickable-title')?.addEventListener('click', () => {
            window.location.href = `/posts/${item.postId}`;
        });

// 댓글 내용 클릭 → 게시글 상세로
        tr.querySelector('.clickable-content')?.addEventListener('click', () => {
            window.location.href = `/posts/${item.postId}`;
        });

        tbody.appendChild(tr);
    });
}


// ====== 페이지네이션 렌더링 ======
function renderPagination(container, totalPages, currentPage, callback) {
    container.innerHTML = '';
    if (totalPages <= 1) return;

    const maxButtons = 5;
    let start = Math.max(1, currentPage - Math.floor(maxButtons / 2));
    let end = Math.min(totalPages, start + maxButtons - 1);
    if (end - start < maxButtons - 1) start = Math.max(1, end - maxButtons + 1);

    const makeBtn = (label, enabled, onClick, active = false) => {
        const btn = document.createElement('button');
        btn.textContent = label;
        btn.disabled = !enabled;
        btn.onclick = onClick;
        btn.className = active ? 'active' : '';
        /*btn.style.cssText = `
            min-width:30px;
            height:30px;
            border:1px solid #d1d5db;
            border-radius:6px;
            margin:0 2px;
            background:${active ? '#111827' : '#fff'};
            color:${active ? '#fff' : '#374151'};
            cursor:${enabled ? 'pointer' : 'not-allowed'};
        `;*/
        return btn;
    };

    container.appendChild(makeBtn('‹', currentPage > 1, () => callback(currentPage - 1)));
    for (let i = start; i <= end; i++) {
        container.appendChild(makeBtn(i, true, () => callback(i), i === currentPage));
    }
    container.appendChild(makeBtn('›', currentPage < totalPages, () => callback(currentPage + 1)));
}

// ====== 삭제 ======
async function deleteSelected(type) {
    const tableSelector = type === 'post' ? postTableBody : commentTableBody;
    const ids = [...tableSelector.querySelectorAll('.rowCheck:checked')].map(chk => Number(chk.value));
    if (ids.length === 0) return alert('삭제할 항목을 선택하세요.');
    if (!confirm('선택 항목을 삭제하시겠습니까?')) return;

    const api = type === 'post' ? `${postApiBase}/bulk` : `${commentApiBase}/bulk`;
    try {
        await apiFetch(api, { method: 'DELETE', body: JSON.stringify(ids) });
        alert('삭제 완료');
        if (type === 'post') loadPosts();
        else loadComments();
    } catch (err) {
        console.error('삭제 실패:', err);
        alert('삭제 중 오류 발생');
    }
}

// ====== 탭 전환 ======
function setupTabs() {
    // 상위 탭 (프로필 / 활동)
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            document.querySelectorAll('.tab-content').forEach(c => (c.style.display = 'none'));
            document.getElementById(btn.dataset.tab).style.display = 'block';

            if (btn.dataset.tab === 'activityTab') {
                document.querySelectorAll('.sub-tab-btn').forEach(s => s.classList.remove('active'));
                document.querySelector('[data-subtab="postTab"]').classList.add('active');
                document.querySelectorAll('.sub-tab-content').forEach(c => (c.style.display = 'none'));
                document.getElementById('postTab').style.display = 'block';
                loadPosts(); // 게시글 기본 로드
            }
        });
    });

    // 하위 탭 (게시글 / 댓글)
    document.querySelectorAll('.sub-tab-btn').forEach(sub => {
        sub.addEventListener('click', () => {
            document.querySelectorAll('.sub-tab-btn').forEach(s => s.classList.remove('active'));
            sub.classList.add('active');
            document.querySelectorAll('.sub-tab-content').forEach(c => (c.style.display = 'none'));
            document.getElementById(sub.dataset.subtab).style.display = 'block';

            if (sub.dataset.subtab === 'postTab') loadPosts();
            else loadComments();
        });
    });
}

// ====== 초기 실행 ======
document.addEventListener('DOMContentLoaded', () => {
    loadProfile();
    setupTabs();

    document.getElementById('applyStatusBtn')?.addEventListener('click', updateUserStatus);
    deletePostsBtn?.addEventListener('click', () => deleteSelected('post'));
    deleteCommentsBtn?.addEventListener('click', () => deleteSelected('comment'));

    document.getElementById('selectAllPosts')?.addEventListener('change', e => {
        document.querySelectorAll('#postTable .rowCheck').forEach(chk => (chk.checked = e.target.checked));
    });
    document.getElementById('selectAllComments')?.addEventListener('change', e => {
        document.querySelectorAll('#commentTable .rowCheck').forEach(chk => (chk.checked = e.target.checked));
    });
});

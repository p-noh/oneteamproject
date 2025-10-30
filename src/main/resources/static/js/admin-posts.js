const apiBase = '/api/admin/posts';
const boardApi = '/api/admin/boards/list';
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

function apiFetch(url, options = {}) {
    const headers = options.headers || {};
    if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;
    headers['Content-Type'] = 'application/json';
    return fetch(url, { ...options, headers }).then(async res => {
        if (!res.ok) throw new Error(await res.text());
        return res.json();
    });
}

// --- DOM 요소
const boardFilter = document.getElementById('boardFilter');
const deletedFilter = document.getElementById('deletedFilter');
const searchType = document.getElementById('searchType');
const searchKeyword = document.getElementById('searchKeyword');
const searchBtn = document.getElementById('searchBtn');
const tableBody = document.getElementById('postTable');
const selectAll = document.getElementById('selectAll');
const bulkDeleteBtn = document.getElementById('bulkDeleteBtn');

let currentPosts = [];

// --- 날짜 포맷
function formatDate(str) {
    if (!str) return '-';
    const d = new Date(str);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

// --- 게시판 목록 로드
async function loadBoards() {
    try {
        const res = await apiFetch(boardApi);
        const boards = res.data || res;
        boards.forEach(b => {
            const opt = document.createElement('option');
            opt.value = b.boardId;
            opt.textContent = b.boardName;
            boardFilter.appendChild(opt);
        });
    } catch (err) {
        console.error('게시판 목록 로드 실패:', err);
    }
}

// --- 게시글 목록 로드
async function loadPosts() {
    try {
        let url = apiBase;
        const params = [];
        const onlyDeleted = deletedFilter.value;
        const boardId = boardFilter.value;

        if (onlyDeleted) params.push(`onlyDeleted=${onlyDeleted}`);
        if (boardId) params.push(`boardId=${boardId}`);
        if (params.length > 0) url += '?' + params.join('&');

        const res = await apiFetch(url);
        currentPosts = res.data.content;
        renderPosts(currentPosts);
    } catch (err) {
        console.error('게시글 로드 실패:', err);
        tableBody.innerHTML = `<tr><td colspan="6" style="text-align:center; color:#dc2626;">데이터 로드 실패</td></tr>`;
    }
}

// --- 테이블 렌더링
function renderPosts(list) {
    tableBody.innerHTML = '';
    if (!list || list.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="6" style="padding:12px; text-align:center; color:var(--muted);">게시글이 없습니다.</td></tr>`;
        return;
    }

    list.forEach(post => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
      <td style="padding:8px; text-align:center;"><input type="checkbox" class="rowCheck" value="${post.postId}"></td>
      <td style="padding:8px;">${post.boardName}</td>
      <td style="padding:8px; color:#111827; cursor:pointer; text-decoration:underline;">${post.title}</td>
      <td style="padding:8px; color:#2563eb; cursor:pointer; text-decoration:underline;">${post.nickName}</td>
      <td style="padding:8px;">${formatDate(post.createdAt)}</td>
      <td style="padding:8px; color:${post.deletedAt ? '#dc2626' : 'var(--muted)'};">${formatDate(post.deletedAt)}</td>
    `;

        // 제목 클릭 → 게시글 상세로
        tr.children[2].addEventListener('click', () => {
            window.location.href = `/posts/${post.postId}`;
        });

        // 작성자 클릭 → 유저 상세로
        tr.children[3].addEventListener('click', () => {
            window.location.href = `/admin/user-detail/${post.userId}`;
        });

        tableBody.appendChild(tr);
    });
}

// --- 검색
searchBtn.addEventListener('click', async () => {
    const keyword = searchKeyword.value.trim();
    if (!keyword) return loadPosts();

    try {
        const type = searchType.value;
        const onlyDeleted = deletedFilter.value;
        const boardId = boardFilter.value;

        let url = `${apiBase}/search?keyword=${encodeURIComponent(keyword)}&type=${type}`;
        if (onlyDeleted) url += `&onlyDeleted=${onlyDeleted}`;
        if (boardId) url += `&boardId=${boardId}`;

        const res = await apiFetch(url);
        currentPosts = res.data.content;
        renderPosts(currentPosts);
    } catch (err) {
        console.error('검색 실패:', err);
    }
});

// 엔터키로 검색
searchKeyword.addEventListener('keydown', e => {
    if (e.key === 'Enter') {
        e.preventDefault();
        searchBtn.click();
    }
});

// --- 전체 선택
selectAll.addEventListener('change', e => {
    document.querySelectorAll('.rowCheck').forEach(chk => chk.checked = e.target.checked);
});

// --- 다중 삭제
bulkDeleteBtn.addEventListener('click', async () => {
    const selectedIds = [...document.querySelectorAll('.rowCheck:checked')].map(chk => Number(chk.value));
    if (selectedIds.length === 0) return alert('삭제할 게시글을 선택하세요.');
    if (!confirm('선택한 게시글을 삭제하시겠습니까?')) return;

    try {
        await apiFetch(`${apiBase}/bulk`, { method: 'DELETE', body: JSON.stringify(selectedIds) });
        alert('선택한 게시글이 삭제되었습니다.');
        await loadPosts();
    } catch (err) {
        console.error('삭제 실패:', err);
        alert('삭제 중 오류 발생');
    }
});

// --- 필터 변경 시 자동 로드
[boardFilter, deletedFilter].forEach(el => el.addEventListener('change', loadPosts));

// --- 초기 로드
document.addEventListener('DOMContentLoaded', async () => {
    await loadBoards();
    await loadPosts();
});

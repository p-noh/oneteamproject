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
let currentPage = 1;
let totalPages = 1;
let totalElements = 0;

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
            if(b.deletedAt){
                opt.textContent = `${b.boardName} (삭제됨)`;
                opt.style.color = 'red';
            } else{
                opt.textContent = b.boardName;
            }
            boardFilter.appendChild(opt);
        });
    } catch (err) {
        console.error('게시판 목록 로드 실패:', err);
    }
}

// --- 게시글 목록 로드
async function loadPosts(page = 1) {
    try {
        let url = `${apiBase}?page=${page}`;
        const params = [];
        const onlyDeleted = deletedFilter.value;
        const boardId = boardFilter.value;

        if (onlyDeleted) params.push(`onlyDeleted=${onlyDeleted}`);
        if (boardId) params.push(`boardId=${boardId}`);
        if (params.length > 0) url += "&" + params.join("&");

        const res = await apiFetch(url);
        currentPosts = res.data.content;
        currentPage = res.data.page;
        totalPages = res.data.totalPages;
        totalElements = res.data.totalElements;

        renderPosts(currentPosts);
        renderPagination();
    } catch (err) {
        console.error('게시글 로드 실패:', err);
        tableBody.innerHTML = `<tr><td colspan="6" class="error-text">데이터 로드 실패</td></tr>`;
    }
}

// --- 테이블 렌더링
function renderPosts(list) {
    tableBody.innerHTML = '';
    if (!list || list.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="6" class="empty-text">게시글이 없습니다.</td></tr>`;
        return;
    }

    list.forEach(post => {
        const tr = document.createElement('tr');
        const deletedClass = post.deletedAt ? 'text-deleted' : '';

        tr.innerHTML = `
          <td><input type="checkbox" class="rowCheck" value="${post.postId}"></td>
          <td>${post.boardName}</td>
          <td class="clickable-title">${post.title}</td>
          <td class="clickable-author">${post.nickName}</td>
          <td>${formatDate(post.createdAt)}</td>
          <td class="${deletedClass}">${formatDate(post.deletedAt)}</td>
        `;

        // 제목 클릭 → 게시글 상세로
        const titleCell = tr.querySelector('.clickable-title');
        if (titleCell) {
            titleCell.style.cursor = 'pointer';
            titleCell.addEventListener('click', () => {
                window.location.href = `/posts/${post.postId}`;
            });
        }

        // 작성자 클릭 → 유저 상세로
        const authorCell = tr.querySelector('.clickable-author');
        if (authorCell) {
            authorCell.style.cursor = 'pointer';
            authorCell.addEventListener('click', () => {
                window.location.href = `/admin/users/${post.userId}`;
            });
        }

        tableBody.appendChild(tr);
    });
}

// --- 페이징
function renderPagination() {
    const pagination = document.getElementById('pagination');
    const pageInfo = document.getElementById('page-info');
    pagination.innerHTML = '';
    pageInfo.textContent = '';

    if (totalElements === 0) return;

    const startIdx = (currentPage - 1) * 10 + 1;
    const endIdx = Math.min(startIdx + currentPosts.length - 1, totalElements);
    pageInfo.textContent = `${totalElements}개 결과 중 ${startIdx}–${endIdx}번째 표시`;

    const maxButtons = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxButtons / 2));
    let endPage = Math.min(totalPages, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) startPage = Math.max(1, endPage - maxButtons + 1);

    const makeBtn = (label, enabled, onClick, active = false) => {
        const btn = document.createElement('button');
        btn.textContent = label;
        btn.disabled = !enabled;
        btn.onclick = onClick;
        if (active) btn.classList.add('active');
        btn.classList.add('page-btn');
        return btn;
    };

    const addEllipsis = () => {
        const span = document.createElement('span');
        span.textContent = '...';
        span.classList.add('ellipsis');
        pagination.appendChild(span);
    };

    pagination.appendChild(makeBtn('‹', currentPage > 1, () => loadPosts(currentPage - 1)));

    if (startPage > 1) {
        pagination.appendChild(makeBtn('1', true, () => loadPosts(1)));
        if (startPage > 2) addEllipsis();
    }

    for (let i = startPage; i <= endPage; i++) {
        pagination.appendChild(makeBtn(i, true, () => loadPosts(i), i === currentPage));
    }

    if (endPage < totalPages - 1) addEllipsis();
    if (endPage < totalPages) pagination.appendChild(makeBtn(totalPages, true, () => loadPosts(totalPages)));

    pagination.appendChild(makeBtn('›', currentPage < totalPages, () => loadPosts(currentPage + 1)));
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

// --- 엔터키로 검색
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
[boardFilter, deletedFilter].forEach(el => el.addEventListener('change', () => loadPosts(1)));

// --- 초기 로드
document.addEventListener('DOMContentLoaded', async () => {
    await loadBoards();
    await loadPosts();
});

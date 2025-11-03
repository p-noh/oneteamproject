const apiBase = '/api/admin/comments';
const boardApi = '/api/admin/boards/list';
const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;


let currentComments = [];
let currentPage = 1;
let totalPages = 1;
let totalElements = 0;

// ✅ 현재 검색 조건을 전역으로 관리
let currentSearch = { keyword: '', type: '', onlyDeleted: '', boardId: '' };

// --- 날짜 포맷
function formatDate(str) {
    if (!str) return '-';
    return str.split('T')[0];
}

// --- 게시판 목록 로드
async function loadBoards() {
    try {
        const res = await fetch(boardApi);
        const data = await res.json();
        const boards = data.data || data;
        const boardFilter = document.getElementById('boardFilter');
        boards.forEach(b => {
            const opt = document.createElement('option');
            opt.value = b.boardId;
            if (b.deletedAt) {
                opt.textContent = `${b.boardName} (삭제됨)`;
                opt.style.color = 'red';
            } else {
                opt.textContent = b.boardName;
            }
            boardFilter.appendChild(opt);
        });
    } catch (err) {
        console.error('게시판 목록 로드 실패:', err);
    }
}

// --- 댓글 목록 로드 (검색 조건 포함)
async function loadComments(page = 1) {
    try {
        const { keyword, type, onlyDeleted, boardId } = currentSearch;
        let url;

        if (keyword) {
            // ✅ 검색 중일 때는 /search API 사용
            url = `${apiBase}/search?keyword=${encodeURIComponent(keyword)}&type=${type}`;
        } else {
            // ✅ 일반 목록 조회
            url = `${apiBase}?page=${page}`;
        }

        const params = [];
        if (onlyDeleted) params.push(`onlyDeleted=${onlyDeleted}`);
        if (boardId) params.push(`boardId=${boardId}`);
        params.push(`page=${page}`);
        if (params.length) url += '&' + params.join('&');

        const res = await fetch(url);
        const data = await res.json();
        const d = data.data;

        currentComments = d.content;
        currentPage = d.page;
        totalPages = d.totalPages;
        totalElements = d.totalElements;

        renderComments(currentComments);
        renderPagination();
    } catch (err) {
        console.error('댓글 로드 실패:', err);
        const tbody = document.getElementById('commentTable');
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; color:#ef4444;">데이터 로드 실패</td></tr>`;
    }
}

// --- 댓글 렌더링
function renderComments(list) {
    const tbody = document.getElementById('commentTable');
    tbody.innerHTML = '';

    if (!list || list.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; padding:12px;">댓글이 없습니다.</td></tr>`;
        return;
    }

    list.forEach(c => {
        const deletedClass = c.deletedAt ? 'text-deleted' : '';
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td><input type="checkbox" class="rowCheck" value="${c.id}"></td>
            <td class="clickable-title">
                ${c.postTitle || '-'}
                <div class="comment-board">${c.boardName || '-'}</div>
            </td>
            <td class="clickable-content">${c.commentContent || '-'}</td>
            <td class="clickable-author">${c.nickName || '-'}</td>
            <td>${formatDate(c.createdAt)}</td>
            <td class="${deletedClass}">${formatDate(c.deletedAt)}</td>
        `;

        // 클릭 이벤트
        tr.querySelector('.clickable-title')?.addEventListener('click', () => {
            window.location.href = `/posts/${c.postId}`;
        });
        tr.querySelector('.clickable-content')?.addEventListener('click', () => {
            window.location.href = `/posts/${c.postId}`;
        });
        tr.querySelector('.clickable-author')?.addEventListener('click', () => {
            window.location.href = `/admin/users/${c.userId}`;
        });

        tbody.appendChild(tr);
    });
}

// --- 페이징
function renderPagination() {
    const pagination = document.getElementById('pagination');
    const info = document.getElementById('page-info');
    pagination.innerHTML = '';
    info.textContent = '';

    if (totalElements === 0 || totalPages <= 1) return;

    const startIdx = (currentPage - 1) * 10 + 1;
    const endIdx = Math.min(startIdx + currentComments.length - 1, totalElements);
    info.textContent = `${totalElements}개 중 ${startIdx}–${endIdx}번째 댓글`;

    const maxButtons = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxButtons / 2));
    let endPage = Math.min(totalPages, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1)
        startPage = Math.max(1, endPage - maxButtons + 1);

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

    pagination.appendChild(makeBtn('‹', currentPage > 1, () => loadComments(currentPage - 1)));

    if (startPage > 1) {
        pagination.appendChild(makeBtn('1', true, () => loadComments(1)));
        if (startPage > 2) addEllipsis();
    }

    for (let i = startPage; i <= endPage; i++) {
        pagination.appendChild(makeBtn(i, true, () => loadComments(i), i === currentPage));
    }

    if (endPage < totalPages - 1) addEllipsis();
    if (endPage < totalPages)
        pagination.appendChild(makeBtn(totalPages, true, () => loadComments(totalPages)));

    pagination.appendChild(makeBtn('›', currentPage < totalPages, () => loadComments(currentPage + 1)));
}

// --- 검색
document.getElementById('searchBtn').addEventListener('click', async () => {
    const keyword = document.getElementById('searchKeyword').value.trim();
    const type = document.getElementById('searchType').value;
    const onlyDeleted = document.getElementById('deletedFilter').value;
    const boardId = document.getElementById('boardFilter').value;

    // ✅ 검색 조건 저장
    currentSearch = { keyword, type, onlyDeleted, boardId };
    await loadComments(1);
});

// --- 엔터로 검색
document.getElementById('searchKeyword').addEventListener('keydown', e => {
    if (e.key === 'Enter') {
        e.preventDefault();
        document.getElementById('searchBtn').click();
    }
});

// --- 전체 선택
document.getElementById('selectAll').addEventListener('change', e => {
    document.querySelectorAll('.rowCheck').forEach(chk => chk.checked = e.target.checked);
});

// --- 벌크 삭제
document.getElementById('bulkDeleteBtn').addEventListener('click', async () => {
    const ids = [...document.querySelectorAll('.rowCheck:checked')].map(chk => Number(chk.value));
    if (ids.length === 0) return alert('삭제할 댓글을 선택하세요.');
    if (!confirm('선택한 댓글을 삭제하시겠습니까?')) return;

    try {
        await fetch(`${apiBase}/bulk`, {
            method: 'DELETE',
            headers: { 'Content-Type': 'application/json',  [csrfHeader]: csrfToken},
            body: JSON.stringify(ids)
        });
        alert('선택한 댓글이 삭제되었습니다.');
        await loadComments(1); // ✅ 삭제 후 첫 페이지 리로드
    } catch (err) {
        console.error('삭제 실패:', err);
        alert('삭제 중 오류가 발생했습니다.');
    }
});

// --- 필터 변경 시 자동 리로드
['boardFilter', 'deletedFilter'].forEach(id => {
    document.getElementById(id).addEventListener('change', () => {
        currentSearch.boardId = document.getElementById('boardFilter').value;
        currentSearch.onlyDeleted = document.getElementById('deletedFilter').value;
        loadComments(1);
    });
});

// --- 초기 로드
document.addEventListener('DOMContentLoaded', async () => {
    await loadBoards();
    await loadComments();
});

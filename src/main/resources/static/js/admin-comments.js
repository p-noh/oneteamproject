const apiBase = '/api/admin/comments';
const boardApi = '/api/admin/boards/list';

let currentComments = [];
let currentPage = 1;
let totalPages = 1;
let totalElements = 0;

// --- 유틸
/*function formatDate(str) {
    if (!str) return '-';
    const d = new Date(str);
    return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`;
}*/
// --- 시간 자르는 함수
function formatDate(str) {
    if (!str) return '-';
    // 문자열 그대로 사용 (시간 포함 방지)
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

// --- 댓글 목록 로드
async function loadComments(page = 1) {
    try {
        let url = `${apiBase}?page=${page}`;
        const params = [];
        const onlyDeleted = document.getElementById('deletedFilter').value;
        const boardId = document.getElementById('boardFilter').value;

        if (onlyDeleted) params.push(`onlyDeleted=${onlyDeleted}`);
        if (boardId) params.push(`boardId=${boardId}`);
        if (params.length) url += '&' + params.join('&');

        const res = await fetch(url);
        const data = await res.json();

        currentComments = data.data.content;
        currentPage = data.data.page;
        totalPages = data.data.totalPages;
        totalElements = data.data.totalElements;

        renderComments(currentComments);
        renderPagination();
    } catch (err) {
        console.error('댓글 로드 실패:', err);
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
        const authorClass = 'text-author';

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
        // 게시글 제목 클릭 → 게시글 상세 페이지
        tr.querySelector('.clickable-title')?.addEventListener('click', () => {
            window.location.href = `/posts/${c.postId}`;
        });

        // 댓글 내용 클릭 → 게시글 상세 페이지
        tr.querySelector('.clickable-content')?.addEventListener('click', () => {
            window.location.href = `/posts/${c.postId}`;
        });

        // 작성자 클릭 → 유저 상세 관리 페이지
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
    if (totalElements === 0) {
        info.textContent = '';
        return;
    }

    const startIdx = (currentPage - 1) * 10 + 1;
    const endIdx = Math.min(startIdx + currentComments.length - 1, totalElements);
    info.textContent = `${totalElements}개 중 ${startIdx}–${endIdx}번째 댓글`;

    const maxButtons = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxButtons / 2));
    let endPage = Math.min(totalPages, startPage + maxButtons - 1);

    const makeBtn = (label, enabled, onClick, active=false) => {
        const btn = document.createElement('button');
        btn.textContent = label;
        btn.disabled = !enabled;
        btn.onclick = onClick;
/*        btn.style.cssText = `
            min-width:32px; height:32px;
            border:1px solid #d1d5db; border-radius:6px;
            background:${active?'#111827':'#fff'};
            color:${active?'#fff':'#374151'};
            cursor:${enabled?'pointer':'not-allowed'};
        `;*/
        return btn;
    };

    pagination.appendChild(makeBtn('‹', currentPage>1, ()=>loadComments(currentPage-1)));
    for(let i=startPage; i<=endPage; i++){
        pagination.appendChild(makeBtn(i,true,()=>loadComments(i),i===currentPage));
    }
    pagination.appendChild(makeBtn('›', currentPage<totalPages, ()=>loadComments(currentPage+1)));
}

// --- 검색
document.getElementById('searchBtn').addEventListener('click', async ()=>{
    const keyword = document.getElementById('searchKeyword').value.trim();
    if(!keyword) return loadComments();

    const type = document.getElementById('searchType').value;
    const onlyDeleted = document.getElementById('deletedFilter').value;
    const boardId = document.getElementById('boardFilter').value;

    let url = `${apiBase}/search?keyword=${encodeURIComponent(keyword)}&type=${type}`;
    if (onlyDeleted) url += `&onlyDeleted=${onlyDeleted}`;
    if (boardId) url += `&boardId=${boardId}`;

    const res = await fetch(url);
    const data = await res.json();
    currentComments = data.data.content;
    renderComments(currentComments);
});

// --- 전체선택
document.getElementById('selectAll').addEventListener('change', e=>{
    document.querySelectorAll('.rowCheck').forEach(chk=>chk.checked=e.target.checked);
});

// --- 벌크삭제
document.getElementById('bulkDeleteBtn').addEventListener('click', async ()=>{
    const ids = [...document.querySelectorAll('.rowCheck:checked')].map(chk=>Number(chk.value));
    if(ids.length===0) return alert('삭제할 댓글을 선택하세요.');
    if(!confirm('선택한 댓글을 삭제하시겠습니까?')) return;
    await fetch(`${apiBase}/bulk`, { method:'DELETE', headers:{'Content-Type':'application/json'}, body:JSON.stringify(ids) });
    await loadComments();
});

// --- 필터 변경시 재로드
['boardFilter','deletedFilter'].forEach(id=>{
    document.getElementById(id).addEventListener('change', ()=>loadComments(1));
});

// --- 초기 로드
document.addEventListener('DOMContentLoaded', async ()=>{
    await loadBoards();
    await loadComments();
});

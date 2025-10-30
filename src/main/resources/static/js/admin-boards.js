// --- 기본 셋업 -------------------------------------------------------------

const apiBase = '/api/admin/boards';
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

// --- DOM 요소 --------------------------------------------------------------

const boardFilter = document.getElementById('boardFilter');
const searchKeyword = document.getElementById('searchKeyword');
const searchBtn = document.getElementById('searchBtn');
const createBtn = document.getElementById('createBoardBtn');
const tableBody = document.getElementById('boardTable');
const nameInput = document.getElementById('boardNameInput');
const saveBtn = document.getElementById('saveBoardBtn');
const deleteBtn = document.getElementById('deleteBoardBtn');

// --- 상태 관리 --------------------------------------------------------------

let currentBoards = [];
let selectedBoardId = null;
let mode = 'view'; // 'view' | 'edit' | 'create'

// --- 유틸 --------------------------------------------------------------

function formatDate(str) {
    if (!str) return '-';
    const d = new Date(str);
    return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`;
}

function renderBoards(list) {
    tableBody.innerHTML = '';

    if (!list || list.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="3" style="padding:12px; text-align:center; color:var(--muted);">게시판이 없습니다.</td></tr>`;
        return;
    }

    list.forEach(board => {
        const tr = document.createElement('tr');
        tr.style.cursor = 'pointer';
        tr.innerHTML = `
      <td style="padding:8px 10px; border-bottom:1px solid var(--border);">${board.boardName}</td>
      <td style="padding:8px 10px; border-bottom:1px solid var(--border);">${formatDate(board.createdAt)}</td>
      <td style="padding:8px 10px; border-bottom:1px solid var(--border); color:${board.deletedAt ? '#dc2626' : 'var(--muted)'};">${formatDate(board.deletedAt)}</td>
    `;
        tr.addEventListener('click', () => selectBoard(board.boardId));
        tableBody.appendChild(tr);
    });
}

function setDetailForm(board) {
    if (!board) {
        nameInput.value = '';
        saveBtn.disabled = true;
        deleteBtn.disabled = true;
        return;
    }
    nameInput.value = board.boardName || '';
    saveBtn.disabled = false;
    deleteBtn.disabled = !!board.deletedAt; // 삭제된 건 다시 삭제 못함
}

// --- 데이터 로드 ------------------------------------------------------------

async function loadBoards() {
    try {
        let url = apiBase;
        const filter = boardFilter.value;
        if (filter === 'active') url += '?onlyDeleted=false';
        else if (filter === 'deleted') url += '?onlyDeleted=true';

        const data = await apiFetch(url);
        currentBoards = data.data.content;
        renderBoards(currentBoards);
    } catch (err) {
        console.error('목록 로드 실패:', err);
        tableBody.innerHTML = `<tr><td colspan="3" style="padding:12px; text-align:center; color:#dc2626;">데이터 로드 실패</td></tr>`;
    }
}

async function selectBoard(id) {
    try {
        const res = await apiFetch(`${apiBase}/${id}`);
        const board = res.data;
        selectedBoardId = board.boardId;
        mode = 'edit';
        setDetailForm(board);
    } catch (err) {
        console.error('보드 조회 실패:', err);
    }
}

// --- 이벤트 --------------------------------------------------------------

boardFilter.addEventListener('change', loadBoards);

searchBtn.addEventListener('click', async () => {
    const keyword = searchKeyword.value.trim();
    if (!keyword) return loadBoards();
    try {
        const filter = boardFilter.value;
        let searchUrl = `${apiBase}/search?keyword=${encodeURIComponent(keyword)}`;

        if (filter === 'active') searchUrl += '&onlyDeleted=false';
        else if (filter === 'deleted') searchUrl += '&onlyDeleted=true';

        const res = await apiFetch(searchUrl);
        currentBoards = res.data.content;
        renderBoards(currentBoards);
    } catch (err) {
        console.error('검색 실패:', err);
    }
});

searchKeyword.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        e.preventDefault(); // 폼 전송 방지
        searchBtn.click();  // 검색 버튼 클릭과 동일한 동작
    }
});


createBtn.addEventListener('click', () => {
    selectedBoardId = null;
    mode = 'create';
    nameInput.value = '';
    saveBtn.textContent = '게시판 생성';
    deleteBtn.disabled = true;
});

saveBtn.addEventListener('click', async () => {
    const name = nameInput.value.trim();
    if (!name) return alert('게시판 이름을 입력하세요.');

    try {
        if (mode === 'create') {
            await apiFetch(apiBase, { method: 'POST', body: JSON.stringify({ boardName: name }) });
            alert('게시판이 생성되었습니다.');
        } else if (selectedBoardId) {
            await apiFetch(`${apiBase}/${selectedBoardId}`, { method: 'PUT', body: JSON.stringify({ boardName: name }) });
            alert('게시판이 수정되었습니다.');
        }
        saveBtn.textContent = '변경 사항 저장';
        mode = 'view';
        await loadBoards();
    } catch (err) {
        console.error(err);
        alert('저장 중 오류가 발생했습니다.');
    }
});

deleteBtn.addEventListener('click', async () => {
    if (!selectedBoardId) return;
    if (!confirm('정말 이 게시판을 삭제하시겠습니까?')) return;

    try {
        await apiFetch(`${apiBase}/${selectedBoardId}`, { method: 'DELETE' });
        alert('게시판이 삭제되었습니다.');
        selectedBoardId = null;
        nameInput.value = '';
        await loadBoards();
    } catch (err) {
        console.error(err);
        alert('삭제 중 오류가 발생했습니다.');
    }
});

// --- 초기 로드 --------------------------------------------------------------
document.addEventListener('DOMContentLoaded', loadBoards);

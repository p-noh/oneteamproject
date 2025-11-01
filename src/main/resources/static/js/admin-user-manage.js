const apiBase = '/api/admin/users';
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
const searchType = document.getElementById('searchType');
const keyword = document.getElementById('keyword');
const searchBtn = document.getElementById('searchBtn');
const tableBody = document.getElementById('userTable');
const selectAll = document.getElementById('selectAll');

const activateBtn = document.getElementById('activateBtn');
const suspendBtn = document.getElementById('suspendBtn');
const withdrawBtn = document.getElementById('withdrawBtn');

let currentUsers = [];
let currentPage = 1;
let totalPages = 1;
let totalElements = 0;

// --- 날짜 포맷
function formatDate(str) {
    if (!str) return '-';
    const d = new Date(str);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

// --- 회원 목록 로드
async function loadUsers(page = 1) {
    try {
        const type = searchType.value;
        const q = keyword.value.trim();
        const params = new URLSearchParams();
        params.append('page', page - 1);
        params.append('size', 10);
        if (q) params.append('keyword', q);
        if (type) params.append('searchType', type);

        const res = await apiFetch(`${apiBase}?${params}`);
        const pageData = res.data;
        currentUsers = pageData.content;
        currentPage = pageData.page;
        totalPages = pageData.totalPages;
        totalElements = pageData.totalElements;

        renderUsers(currentUsers);
        renderPagination();
    } catch (err) {
        console.error('회원 목록 로드 실패:', err);
        tableBody.innerHTML = `<tr><td colspan="7" style="text-align:center; color:#dc2626;">데이터 로드 실패</td></tr>`;
    }
}

// --- 테이블 렌더링
function renderUsers(list) {
    tableBody.innerHTML = '';
    if (!list || list.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="7" style="padding:12px; text-align:center; color:var(--muted);">회원이 없습니다.</td></tr>`;
        return;
    }

    list.forEach(user => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td style="padding:8px; text-align:center;">
              <input type="checkbox" class="rowCheck" value="${user.id}">
          </td>
          <td style="padding:8px;">${user.nickName || '-'}</td>
          <td style="padding:8px;">${user.email || '-'}</td>
          <td style="padding:8px;">${user.userName || '-'}</td>
          <td style="padding:8px; color:${user.userStatus === 'ACTIVE' ? '#16a34a' :
            user.userStatus === 'SUSPENDED' ? '#eab308' : '#dc2626'}; font-weight:500;">
            ${user.userStatus}
          </td>
          <td style="padding:8px;">${formatDate(user.joinedAt)}</td>
          <td style="padding:8px;">${formatDate(user.lastLoginAt)}</td>
        `;
        tableBody.appendChild(tr);
    });
}

// --- 페이지네이션
function renderPagination() {
    const pagination = document.getElementById('pagination');
    const pageInfo = document.getElementById('page-info');
    pagination.innerHTML = '';
    pageInfo.textContent = '';

    if (totalElements === 0) return;

    const startIdx = (currentPage - 1) * 10 + 1;
    const endIdx = Math.min(startIdx + currentUsers.length - 1, totalElements);
    pageInfo.textContent = `${totalElements}명 중 ${startIdx}–${endIdx} 표시`;

    const maxButtons = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxButtons / 2));
    let endPage = Math.min(totalPages, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) startPage = Math.max(1, endPage - maxButtons + 1);

    const makeBtn = (label, enabled, onClick, active = false) => {
        const btn = document.createElement('button');
        btn.textContent = label;
        btn.disabled = !enabled;
        btn.onclick = onClick;
        btn.style.cssText = `
            min-width:32px;
            height:32px;
            border:1px solid #d1d5db;
            border-radius:6px;
            background:${active ? '#111827' : '#fff'};
            color:${active ? '#fff' : '#374151'};
            cursor:${enabled ? 'pointer' : 'not-allowed'};
        `;
        return btn;
    };

    pagination.appendChild(makeBtn('‹', currentPage > 1, () => loadUsers(currentPage - 1)));

    for (let i = startPage; i <= endPage; i++) {
        pagination.appendChild(makeBtn(i, true, () => loadUsers(i), i === currentPage));
    }

    pagination.appendChild(makeBtn('›', currentPage < totalPages, () => loadUsers(currentPage + 1)));
}

// --- 전체 선택
selectAll.addEventListener('change', e => {
    document.querySelectorAll('.rowCheck').forEach(chk => chk.checked = e.target.checked);
});

// --- 상태 변경 공통 함수
async function updateStatus(newStatus) {
    const selectedIds = [...document.querySelectorAll('.rowCheck:checked')].map(chk => Number(chk.value));
    if (selectedIds.length === 0) return alert('변경할 회원을 선택하세요.');

    if (!confirm(`선택한 ${selectedIds.length}명의 상태를 '${newStatus}'로 변경하시겠습니까?`)) return;

    try {
        for (const id of selectedIds) {
            await apiFetch(`${apiBase}/${id}`, {
                method: 'PATCH',
                body: JSON.stringify({ id, userStatus: newStatus })
            });
        }
        alert('상태가 변경되었습니다.');
        loadUsers(currentPage);
    } catch (err) {
        console.error('상태 변경 실패:', err);
        alert('상태 변경 중 오류가 발생했습니다.');
    }
}

// --- 이벤트 등록
searchBtn.addEventListener('click', () => loadUsers());
keyword.addEventListener('keydown', e => { if (e.key === 'Enter') searchBtn.click(); });

activateBtn.addEventListener('click', () => updateStatus('ACTIVE'));
suspendBtn.addEventListener('click', () => updateStatus('SUSPENDED'));
withdrawBtn.addEventListener('click', () => updateStatus('WITHDRAWN'));

// --- 초기 로드
document.addEventListener('DOMContentLoaded', () => loadUsers());

// comment.js (alert 통일 + 1-베이스 보정 + 201/204 안전 파싱 + active 표시 안정화)
const pageSize = 5;

function getEl(id) { return document.getElementById(id); }

function csrf() {
    const header = (window.CSRF && window.CSRF.header) || getEl('_csrf_header')?.value || 'X-CSRF-TOKEN';
    const token  = (window.CSRF && window.CSRF.token)  || getEl('_csrf')?.value || '';
    return { header, token };
}

// ApiResponse 래핑/비래핑 모두 대응 + 숫자 강제 변환
function parsePage(json) {
    const page = (json && json.data) ? json.data : json;
    const toNum = (v, def) => {
        const n = Number(v);
        return Number.isFinite(n) ? n : def;
    };
    return {
        content: Array.isArray(page && page.content) ? page.content : [],
        number: toNum(page && page.number, 0),
        totalPages: Math.max(1, toNum(page && page.totalPages, 1)),
    };
}

// 201/204 본문 없는 응답 안전 파싱
async function safeParse(res) {
    if (res.status === 204) return { ok: true };
    const ct = res.headers.get('content-type') || '';
    if (ct.includes('application/json')) return res.json();
    const text = await res.text();
    return { ok: res.ok, text };
}

// ========== 댓글 목록 ==========
function loadComments(page = 0) {
    const list = getEl('commentList');
    const postId = getEl('comment_pno')?.value;
    if (!postId) {
        list.innerHTML = '게시글 ID가 없습니다.';
        return;
    }

    // 서버 파라미터 1-베이스 보정
    const reqPage = page + 1;

    fetch(`/api/comments/post/${postId}?page=${reqPage}&size=${pageSize}`)
        .then((res) => {
            if (!res.ok) throw new Error('HTTP ' + res.status);
            return res.json();
        })
        .then((json) => {
            const parsed = parsePage(json);
            const content = parsed.content;
            const totalPages = parsed.totalPages;

            // 현재 페이지(active)는 요청한 page(0-베이스)를 기준으로 표시
            const current = Math.max(0, Math.min(page, totalPages - 1));

            list.innerHTML = content.map(template).join('');
            renderPagination(current, totalPages);
        })
        .catch((err) => {
            console.error('댓글 로드 실패:', err);
            notify('danger', '댓글을 불러오는 중 오류가 발생했습니다.');
        });
}

function template(comment) {
    const created = comment && comment.createdAt ? String(comment.createdAt).split('T')[0] : '';
    // 서버에서 내려주는 필드명에 맞춰 사용 (owner/canDelete 등)
    const canDelete =
        (comment && comment.email === getEl('userId')?.value) ||
        (comment && (comment.owner === true || comment.Owner === true || comment.canDelete === true));

    return (
        '<div class="comment-item" id="comment-' + comment.id + '">' +
        '<div class="comment-id">' + (comment.nickName ?? '') + '</div>' +
        '<div class="comment-content">' +
        (comment.commentContent ?? '') +
        '<span class="comment-date">' + created + '</span>' +
        '</div>' +
        (canDelete ? '<div class="comment-delete" onclick="removeComment(' + comment.id + ')">삭제</div>' : '') +
        '</div>'
    );
}

// ========== 댓글 등록 ==========
function addComment(ev) {
    if (ev && ev.preventDefault) ev.preventDefault();
    const form = document.forms['commentFrm'];
    const payload = Object.fromEntries(new FormData(form).entries());
    const content = (payload.commentContent || '').trim();
    if (!content) {
        notify('warning', '내용을 입력하세요.');
        return;
    }

    const { header, token } = csrf();
    fetch('/api/comments', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', [header]: token },
        body: JSON.stringify(payload),
    })
        .then(async (res) => {
            if (!res.ok) throw new Error('HTTP ' + res.status);
            return safeParse(res); // 201/204 대응
        })
        .then(() => {
            form.reset();
            loadComments(0); // 최신이 1페이지 상단
            notify('success', '댓글이 등록되었습니다.', true);
        })
        .catch((err) => {
            console.error('댓글 등록 실패:', err);
            notify('danger', '댓글 등록에 실패했습니다.');
        });
}

// ========== 댓글 삭제 ==========
function removeComment(commentId) {
    confirmAction('정말 삭제하시겠습니까?', () => {
        const { header, token } = csrf();
        fetch('/api/comments/' + commentId, {
            method: 'DELETE',
            headers: { [header]: token },
        })
            .then(async (res) => {
                if (!res.ok) throw new Error('HTTP ' + res.status);
                return safeParse(res); // 204 대응
            })
            .then((data) => {
                if (!data || data.code === 'OK' || data.ok === true) {
                    const el = getEl('comment-' + commentId);
                    if (el) el.remove();
                    notify('success', '댓글이 삭제되었습니다.', true);
                } else {
                    notify('danger', '댓글 삭제 실패');
                    console.error('Delete response:', data);
                }
            })
            .catch((err) => {
                console.error('삭제 실패:', err);
                notify('danger', '댓글 삭제 중 오류가 발생했습니다.');
            });
    });
}

// ========== 페이징 ==========
function renderPagination(currentPage, totalPages) {
    const pagination = getEl('commentPagination');
    pagination.innerHTML = '';
    if (totalPages <= 1) return;

    const makeBtn = (label, page, disabled) => {
        const a = document.createElement('a');
        a.href = '#';
        a.textContent = label;
        a.classList.add('page-btn');
        if (disabled) {
            a.style.opacity = '0.5';
            a.style.pointerEvents = 'none';
        } else {
            a.addEventListener('click', (e) => { e.preventDefault(); loadComments(page); });
        }
        return a;
    };

    pagination.appendChild(makeBtn('<', currentPage - 1, currentPage <= 0));
    for (let i = 0; i < totalPages; i++) {
        const btn = makeBtn(String(i + 1), i, false); // 라벨은 1부터, 값은 0-베이스
        if (i === currentPage) btn.classList.add('active');
        pagination.appendChild(btn);
    }
    pagination.appendChild(makeBtn('>', currentPage + 1, currentPage >= totalPages - 1));
}

// ========== 초기화 ==========
window.onload = () => {
    const submitBtn = getEl('comment_submit');
    if (submitBtn) submitBtn.addEventListener('click', addComment);
    loadComments();
};

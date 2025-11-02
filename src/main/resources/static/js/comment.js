// comment.js (alert 통일 버전)
const pageSize = 5;

function getEl(id) { return document.getElementById(id); }

function csrf() {
    const header = (window.CSRF && window.CSRF.header) || getEl('_csrf_header')?.value || 'X-CSRF-TOKEN';
    const token  = (window.CSRF && window.CSRF.token)  || getEl('_csrf')?.value || '';
    return { header, token };
}

function parsePage(json) {
    const page = json?.data ?? json;
    return {
        content: Array.isArray(page?.content) ? page.content : [],
        number: typeof page?.number === 'number' ? page.number : 0,
        totalPages: typeof page?.totalPages === 'number' ? page.totalPages : 1
    };
}

// ========== 댓글 목록 ==========
function loadComments(page = 0) {
    const list = getEl('commentList');
    const postId = getEl('comment_pno')?.value;
    if (!postId) {
        list.innerHTML = '게시글 ID가 없습니다.';
        return;
    }

    fetch(`/api/comments/post/${postId}?page=${page}&size=${pageSize}`)
        .then(res => res.json())
        .then(json => {
            const { content, number, totalPages } = parsePage(json);
            list.innerHTML = content.map(template).join('');
            renderPagination(number, totalPages);
        })
        .catch(err => {
            console.error('댓글 로드 실패:', err);
            notify('danger', '댓글을 불러오는 중 오류가 발생했습니다.');
        });
}

function template(comment) {
    const created = comment.createdAt ? String(comment.createdAt).split('T')[0] : '';
    const canDelete = comment.email === getEl('userId')?.value || comment.Owner === true;

    return `
    <div class="comment-item" id="comment-${comment.id}">
      <div class="comment-id">${comment.nickName ?? ''}</div>
      <div class="comment-content">
        ${comment.commentContent ?? ''}
        <span class="comment-date">${created}</span>
      </div>
      ${canDelete ? `<div class="comment-delete" onclick="removeComment(${comment.id})">삭제</div>` : ''}
    </div>
  `;
}

// ========== 댓글 등록 ==========
function addComment(ev) {
    ev?.preventDefault?.();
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
        body: JSON.stringify(payload)
    })
        .then(res => {
            if (!res.ok) throw new Error('HTTP ' + res.status);
            return res.json();
        })
        .then(() => {
            form.reset();
            loadComments(0);
            notify('success', '댓글이 등록되었습니다.', true);
        })
        .catch(err => {
            console.error('댓글 등록 실패:', err);
            notify('danger', '댓글 등록에 실패했습니다.');
        });
}

// ========== 댓글 삭제 ==========
function removeComment(commentId) {
    confirmAction('정말 삭제하시겠습니까?', () => {
        const { header, token } = csrf();
        fetch(`/api/comments/${commentId}`, {
            method: 'DELETE',
            headers: { [header]: token }
        })
            .then(res => {
                if (!res.ok) throw new Error('HTTP ' + res.status);
                return res.json();
            })
            .then(data => {
                if (data.code === 'OK') {
                    getEl(`comment-${commentId}`)?.remove();
                    notify('success', '댓글이 삭제되었습니다.', true);
                } else {
                    notify('danger', '댓글 삭제 실패');
                }
            })
            .catch(err => {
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
            a.addEventListener('click', e => { e.preventDefault(); loadComments(page); });
        }
        return a;
    };

    pagination.appendChild(makeBtn('<', currentPage - 1, currentPage <= 0));
    for (let i = 0; i < totalPages; i++) {
        const btn = makeBtn(String(i + 1), i, false);
        if (i === currentPage) btn.classList.add('active');
        pagination.appendChild(btn);
    }
    pagination.appendChild(makeBtn('>', currentPage + 1, currentPage >= totalPages - 1));
}

// ========== 초기화 ==========
window.onload = () => {
    getEl('comment_submit')?.addEventListener('click', addComment);
    loadComments();
};

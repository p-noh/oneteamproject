/*
// 댓글 로드
function loadComments(postId, page = 0) {
    $.ajax({
        type: "GET",
        url: `/api/comments/post/${postId}?page=${page}&size=5`,
        success: function(response) {
            const comments = response.data.content; // JSON에서 댓글 배열
            $("#commentList").empty(); // 기존 댓글 초기화

            comments.forEach(comment => {
                $("#commentList").append(
                    `<tr>
                        <td>${comment.id}</td>
                        <td>${comment.content}</td>
                        <td>
                            <button onclick="removeComment(${comment.postId}, ${comment.id})">삭제</button>
                        </td>
                    </tr>`
                );
            });
        },
        error: function() {
            alert("댓글 목록 불러오기 실패");
        }
    });
}

// 댓글 작성
$("#comment_submit").click(function() {
    const writer = $("#comment_writer").val();
    const content = $("#comment_content").val();
    const postId = $("#comment_pno").val();

    if (!writer || !content) {
        alert("작성자와 내용을 입력해주세요.");
        return;
    }

    const data = {
        writer: writer,
        content: content,
        postId: postId
    };

    $.ajax({
        type: "POST",
        url: '/api/comments',
        contentType: "application/json",
        data: JSON.stringify(data),
        beforeSend: function(xhr) {
            xhr.setRequestHeader(header, token);
        },
        success: function(res) {
            $("#comment_writer").val('');
            $("#comment_content").val('');
            loadComments(postId, 0); // 새로고침 없이 최신 댓글 불러오기
        },
        error: function() {
            alert("댓글 작성 실패");
        }
    });
});

// 댓글 삭제
function removeComment(postId, id) {
    if (!confirm("댓글을 삭제하시겠습니까?")) return;

    $.ajax({
        type: "DELETE",
        url: `/api/comments/${id}`,
        success: function() {
            loadComments(postId, 0);
        },
        error: function() {
            alert("댓글 삭제 실패");
        }
    });
}

// 초기 댓글 로드
$(document).ready(function() {
    console.log("document ready 실행됨");
    const postId = $("#comment_pno").val();
    console.log("postId:", postId);
    loadComments(postId);
});*/
const pageSize = 5;

function loadComments(page = 0){
    let list = document.getElementById("commentList");
    let pagination = document.getElementById("commentPagination");

    fetch(`/api/comments/post/${document.getElementById("comment_pno").value}?page=${page}&size=${pageSize}`)
        .then(response => response.json())
        .then(comments => {
            const html = comments.data.content.map(template).join("");
            list.innerHTML = html;

            renderPagination(comments.data.number, comments.data.totalPages);
        })
        .catch(error => {
            list.innerHTML = '댓글을 불러오는 중 오류가 발생했습니다.';
        });
}

function template(comment) {
    return `
    <div class="comment-item" id="comment-${comment.id}">
        <div class="comment-id">${comment.nickName}</div>
        <div class="comment-content">
            ${comment.commentContent}
            <span class="comment-date">${comment.createdAt ? comment.createdAt.split('T')[0] : ''}</span>
        </div>
        ${comment.email == document.getElementById("userId").value
        ? '<div class="comment-delete" onclick="removeComment(' + comment.id + ')">삭제</div>'
        : ''}
    </div>
`;
}

function addComment(event) {
    event.preventDefault(); // 폼 기본 제출 방지
    var json = Object.fromEntries(new FormData(document.forms['commentFrm']).entries());

    fetch('/api/comments', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(json)
    })
        .then(response => response.json())
        .then(data => {
            console.log("댓글 등록 성공:", data);
            loadComments();
        })
        .catch(error => console.error("댓글 등록 실패:", error));
}
// 댓글 삭제
function removeComment(commentId) {
    if (!confirm('정말 삭제하시겠습니까?')) return;

    fetch(`/api/comments/${commentId}`, {
        method: 'DELETE'
    })
        .then(res => res.json())
        .then(data => {
            console.log("####data#######", data);
            if (data.code === "OK") {
                const el = document.getElementById(`comment-${commentId}`);
                if (el) el.remove();
                console.log("댓글 삭제 성공");
            } else {
                alert("삭제 실패");
                console.error(data);
            }
        })
        .catch(err => console.error("삭제 중 오류", err));
}
// 페이징 버튼 생성
function renderPagination(currentPage, totalPages) {
    const pagination = document.getElementById("commentPagination");
    pagination.innerHTML = "";

    if (totalPages <= 1) return;

    // 이전 버튼
    const prev = document.createElement("a");
    prev.href = "#";
    prev.textContent = "<";
    prev.classList.add("page-btn");
    if (currentPage > 0) {
        prev.addEventListener("click", e => { e.preventDefault(); loadComments(currentPage - 1); });
    } else {
        prev.style.opacity = "0.5";
        prev.style.pointerEvents = "none";
    }
    pagination.appendChild(prev);

    // 페이지 번호
    for (let i = 0; i < totalPages; i++) {
        const btn = document.createElement("a");
        btn.href = "#";
        btn.textContent = i + 1;
        btn.classList.add("page-btn");
        if (i === currentPage) btn.classList.add("active");

        btn.addEventListener("click", e => {
            e.preventDefault();
            loadComments(i);
        });

        pagination.appendChild(btn);
    }
    // 다음 버튼
    const next = document.createElement("a");
    next.href = "#";
    next.textContent = ">";
    next.classList.add("page-btn");
    if (currentPage < totalPages - 1) {
        next.addEventListener("click", e => { e.preventDefault(); loadComments(currentPage + 1); });
    } else {
        next.style.opacity = "0.5";
        next.style.pointerEvents = "none";
    }
    pagination.appendChild(next);
}

window.onload = () => {
    // 댓글 리스트 로드
    loadComments();

    // 페이징 버튼을 위한 div 추가 (HTML에 없으면 동적 생성)
    if (!document.getElementById("commentPagination")) {
        const div = document.createElement("div");
        div.id = "commentPagination";
        div.classList.add("pagination");
        div.style.display = "flex";
        div.style.justifyContent = "flex-end";
        div.style.marginTop = "10px";
        document.querySelector(".comment-section").appendChild(div);
    }
};

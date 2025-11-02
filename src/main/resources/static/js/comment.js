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

function loadComments(){
    let list = document.getElementById("commentList");
    fetch(`/api/comments/post/${document.getElementById("comment_pno").value}?page=0&size=5`)
    .then(response => response.json())
    .then(comments => {
    const html = comments.data.content.map(template).join("");
    list.innerHTML = html;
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

    //브라우저의 'confirm()' 대신 'header.html'의 'confirmAction()'을 호출합니다.
    confirmAction('정말 삭제하시겠습니까?', () => {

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

                     notify('success', '댓글이 삭제되었습니다.', true);

                } else {
                    // (수정) swal 모달로 실패 알림
                    notify('danger', data.message || '삭제에 실패했습니다.', false);
                    console.error(data);
                }
            })
            .catch(err => {
                console.error("삭제 중 오류", err)
                notify('danger', '삭제 중 오류가 발생했습니다.', false);
            });
    });
}
console.log("### COMMENT_JS_VERSION: 20251101_SWAL_APPLIED");
window.onload = loadComments;


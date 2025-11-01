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

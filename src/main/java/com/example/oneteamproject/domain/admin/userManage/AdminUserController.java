package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import com.example.oneteamproject.global.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final AdminUserService adminUserService;

    // 회원 목록 조회
    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<AdminUserSummaryDTO>>> listUsers(
            @RequestParam(required = false) Boolean excludeWithdrawal,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ){
        Page<AdminUserSummaryDTO> page = adminUserService.listUsers(excludeWithdrawal, searchType, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));

    }

    // 회원 상세 조회 - 프로필 탭
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminUserDetailDTO>> getUser(@PathVariable Long id){
        return ResponseEntity.ok(ApiResponse.ok(adminUserService.getUser(id)));
    }

    // 회원 상세 조회 - 활동(게시글)
    @GetMapping("/{id}/posts")
    public ResponseEntity<ApiResponse<PagePayload<AdminUserPostDTO>>> getUserPosts(
            @PathVariable Long id, Pageable pageable
    ) {
        Page<AdminUserPostDTO> page = adminUserService.getUserPosts(id, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    // 회원 상세 조회 - 활동(댓글)
    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<PagePayload<AdminUserCommentDTO>>> getUserCommets(
            @PathVariable Long id, Pageable pageable
    ){
        Page<AdminUserCommentDTO> page = adminUserService.getUserComments(id, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    // 회원 상태 변경(활성/정지/탈퇴 등)
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminUserDetailDTO>> updateUserStatus(
            @PathVariable Long id,
            @RequestBody AdminUserRequestDTO requestDTO
    ){
        AdminUserDetailDTO updated = adminUserService.updateUser(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    // 회원 상태 일괄 변경
    @PatchMapping("/status")
    public ResponseEntity<ApiResponse<Void>> updateUserStatusBulk(
            @RequestBody AdminUserBulkUpdateRequest request
    ) {
        try{
            adminUserService.updateUserStatusBulk(request);
            return ResponseEntity.ok(ApiResponse.ok());
        } catch(BusinessException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail(e.getErrorCode().toString(), e.getMessage()));
        }
    }

}
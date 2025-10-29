package com.example.oneteamproject.domain.board.controller;

import com.example.oneteamproject.domain.board.service.AdminBoardService;
import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.global.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.oneteamproject.global.common.PagePayload;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/boards")
@PreAuthorize("hasRole('ADMIN')") // 클래스 단위로 ADMIN 잠금
public class AdminBoardController {

    private final AdminBoardService adminBoardService;

    /** 목록: onlyDeleted=true면 삭제목록, 기본은 활성목록 */
    @GetMapping
    public ApiResponse<PagePayload<BoardResponseDTO>> list(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            Pageable pageable
    ) {
        Page<BoardResponseDTO> page = adminBoardService.findBoards(onlyDeleted, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    /** 단건: 삭제 포함 조회 */
    @GetMapping("/{id}")
    public ApiResponse<BoardResponseDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(adminBoardService.findBoardByIdIncludingDeleted(id));
    }

    /** 생성 */
    @PostMapping
    public ApiResponse<BoardResponseDTO> create(
            @Valid @RequestBody BoardRequestDTO dto) {
        return ApiResponse.ok(
                adminBoardService.createBoard(dto)
        );
    }

    /** 수정 */
    @PutMapping("/{id}")
    public ApiResponse<BoardResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BoardRequestDTO dto
    ) {
        return ApiResponse.ok(adminBoardService.updateBoard(id, dto));
    }

    /** 삭제(soft, 멱등) */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminBoardService.deleteBoard(id);
        return ApiResponse.ok();
    }

    /*
    *//** 복구(soft, 멱등) *//*
    @PostMapping("/{id}/restore")
    public ApiResponse<Void> restore(@PathVariable Long id) {
        adminBoardService.restoreBoard(id);
        return ApiResponse.ok();
    }
    */
}

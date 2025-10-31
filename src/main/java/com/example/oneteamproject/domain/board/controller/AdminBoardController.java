package com.example.oneteamproject.domain.board.controller;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.service.AdminBoardService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/boards")
@PreAuthorize("hasRole('ADMIN')") // 클래스 단위로 ADMIN 잠금
public class AdminBoardController {

    private final AdminBoardService adminBoardService;

    /** 목록: onlyDeleted=true면 삭제목록 */
    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<BoardResponseDTO>>> list(
            @RequestParam(required = false) Boolean onlyDeleted,
            Pageable pageable
    ) {
        Page<BoardResponseDTO> page;

        if (onlyDeleted == null) {
            // 전체 (삭제 포함)
            page = adminBoardService.getBoards(pageable);
        } else {
            // true면 삭제 목록, false면 활성 목록
            page = adminBoardService.findBoards(onlyDeleted, pageable);
        }

        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<BoardResponseDTO>>> listAll() {
        List<BoardResponseDTO> boards = adminBoardService.getBoardsForSelect();
        return ResponseEntity.ok(ApiResponse.ok(boards));
    }


    /** 단건: 조회 */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BoardResponseDTO>> getOne(@PathVariable Long id) {
        BoardResponseDTO dto = adminBoardService.findBoardById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    /** 생성 */
    @PostMapping
    public ResponseEntity<ApiResponse<BoardResponseDTO>> create(@Valid @RequestBody BoardRequestDTO dto) {
        BoardResponseDTO created = adminBoardService.createBoard(dto);
        return ResponseEntity
                .created(URI.create("/api/admin/boards/" + created.getBoardId()))
                .body(ApiResponse.ok(created));
    }

    /** 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BoardResponseDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody BoardRequestDTO dto
    ) {
        BoardResponseDTO updated = adminBoardService.updateBoard(id, dto);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    /** 삭제(soft) */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        adminBoardService.deleteBoard(id);
        return ResponseEntity.ok(ApiResponse.ok());
        // 204로 가고 싶으면: return ResponseEntity.noContent().build();
    }

    // 검색 추가
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagePayload<BoardResponseDTO>>> searchBoards(
            @RequestParam String keyword,
            @RequestParam(required = false) Boolean onlyDeleted,
            Pageable pageable
    ) {
        Page<BoardResponseDTO> page = adminBoardService.searchBoards(keyword, onlyDeleted, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    /** 복구(soft, 멱등) 필요 시 주석 해제
     @PostMapping("/{id}/restore")
     public ResponseEntity<ApiResponse<Void>> restore(@PathVariable Long id) {
     adminBoardService.restoreBoard(id);
     return ResponseEntity.ok(ApiResponse.ok());
     }
     */
}

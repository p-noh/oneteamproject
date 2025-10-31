package com.example.oneteamproject.domain.board.controller;

import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.service.UserBoardService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/boards")
public class UserBoardController {

    private final UserBoardService userBoardService;

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<BoardResponseDTO>>> getBoardList() {
        List<BoardResponseDTO> boards = userBoardService.getActiveBoards();
        return ResponseEntity.ok(ApiResponse.ok(boards));
    }

/*
    */
/** 활성 게시판 목록 *//*

    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<BoardResponseDTO>>> list(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(boardService.listActiveBoards(pageable)));
    }

    // 검색
    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<BoardResponseDTO>>> searchBoards(String keyword, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(boardService.searchBoards(keyword, pageable)));
    }
*/

    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<BoardResponseDTO>>> list(
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        PagePayload<BoardResponseDTO> page;

        if (keyword != null && !keyword.isBlank()) {
            page = userBoardService.searchBoards(keyword, pageable);
        } else {
            page = userBoardService.listActiveBoards(pageable);
        }

        return ResponseEntity.ok(ApiResponse.ok(page));
    }
/*
    */
/** 활성 게시판 단건 *//*

    @GetMapping("/{id}")
    public ApiResponse<BoardResponseDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(boardService.(id));
    }
*/

    // 게시글 목록은 Post 모듈 합류 후에:
    // @GetMapping("/{boardId}/posts") ...
}


package com.example.oneteamproject.domain.board.controller;

import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.dto.BoardSummaryDTO;
import com.example.oneteamproject.domain.board.service.UserBoardService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/boards")
public class UserBoardController {

    private final UserBoardService boardService;

    /** 활성 게시판 목록 */
    @GetMapping
    public ApiResponse<PagePayload<BoardSummaryDTO>> list(Pageable pageable) {
        return ApiResponse.ok(boardService.listActiveBoards(pageable));
    }

    /** 활성 게시판 단건 */
    @GetMapping("/{id}")
    public ApiResponse<BoardResponseDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(boardService.getActiveBoard(id));
    }

    // 게시글 목록은 Post 모듈 합류 후에:
    // @GetMapping("/{boardId}/posts") ...
}


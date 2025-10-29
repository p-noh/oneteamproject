package com.example.oneteamproject.domain.board.mapper;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.dto.BoardSummaryDTO;
import com.example.oneteamproject.domain.board.entity.Board;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BoardMapper {

    // 엔티티 -> 상세 DTO
    @Mapping(source = "id", target = "boardId")
    BoardResponseDTO toDto(Board board);

    // 엔티티 -> 요약 DTO
    @Mapping(source = "id", target = "boardId")
    BoardSummaryDTO toSummaryDto(Board board);

    // 요청 DTO -> 엔티티
    Board toEntity(BoardRequestDTO dto);
}
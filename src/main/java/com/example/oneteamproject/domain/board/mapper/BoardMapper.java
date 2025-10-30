package com.example.oneteamproject.domain.board.mapper;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.entity.Board;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BoardMapper {

    // 엔티티 -> DTO
    @Mapping(source = "id", target = "boardId")
    BoardResponseDTO toDto(Board board);

    // DTO -> 엔티티
    Board toEntity(BoardRequestDTO dto);
}

package com.example.oneteamproject.domain.board.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="boards")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Board {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String boardName;
}

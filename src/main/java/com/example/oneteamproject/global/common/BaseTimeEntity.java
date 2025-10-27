package com.example.oneteamproject.global.common;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class BaseTimeEntity {
    @CreatedDate
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 삭제는 수동으로 delete()호출해야 함.
     */
    private LocalDateTime deletedAt;

    @Column(nullable = false)
    private boolean isDeleted = false;

    public void delete(){
        deletedAt = LocalDateTime.now();
        this.isDeleted = true;
    }

    /*public boolean isDeleted() {
        return deletedAt != null;
    }
    */
}

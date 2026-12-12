package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.Notice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class NoticeDtos {

    private NoticeDtos() {
    }

    public record NoticeRequest(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 1000) String message,
            boolean important) {
    }

    public record NoticeDto(Long id, String title, String message, boolean important, String createdBy,
                            Instant createdAt) {

        public static NoticeDto from(Notice n) {
            return new NoticeDto(n.getId(), n.getTitle(), n.getMessage(), n.isImportant(), n.getCreatedBy(),
                    n.getCreatedAt());
        }
    }
}

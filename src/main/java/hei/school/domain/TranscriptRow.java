package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TranscriptRow(
        String exerciseTitle,
        LocalDate deadline,
        Integer durationMinutes,
        Long submissionId,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        BigDecimal maxPoints,
        String feedback,
        LocalDateTime startedAt) {
}

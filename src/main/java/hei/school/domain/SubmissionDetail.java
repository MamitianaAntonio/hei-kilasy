package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubmissionDetail(
        long id,
        String exercise,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        LocalDate deadline,
        BigDecimal maxPoints,
        BigDecimal rawPoints,
        String feedback) {
}

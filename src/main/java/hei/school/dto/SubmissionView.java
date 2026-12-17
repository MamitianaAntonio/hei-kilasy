package hei.school.dto;

import java.time.LocalDateTime;

public record SubmissionView(
        long id,
        String exercise,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        boolean late,
        Double rawPoints,
        Double grade,
        String feedback) {
}

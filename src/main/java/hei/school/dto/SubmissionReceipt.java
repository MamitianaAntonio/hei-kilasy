package hei.school.dto;

import java.time.LocalDateTime;

public record SubmissionReceipt(
        long id,
        LocalDateTime submittedAt,
        boolean late,
        String message) {
}

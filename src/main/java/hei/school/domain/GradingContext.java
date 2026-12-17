package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record GradingContext(
        long id,
        String exerciseTitle,
        LocalDate deadline,
        BigDecimal maxPoints,
        LocalDateTime submittedAt,
        String studentFullName,
        String studentEmail,
        String studentPhone) {
}

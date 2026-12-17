package hei.school.dto;

import java.time.LocalDateTime;

public record ExerciseStart(
        long exerciseId,
        long studentId,
        LocalDateTime startedAt,
        Integer durationMinutes,
        LocalDateTime endsAt) {
}

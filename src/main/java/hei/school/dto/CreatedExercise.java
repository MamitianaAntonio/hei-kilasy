package hei.school.dto;

import java.time.LocalDate;

public record CreatedExercise(
        long id,
        String title,
        double maxPoints,
        LocalDate deadline,
        Integer durationMinutes) {
}

package hei.school.domain;

import java.time.LocalDate;

public record Exercise(
        Long id,
        Long teacherId,
        String title,
        String description,
        double maxPoints,
        LocalDate deadline,
        Integer durationMinutes) {
}

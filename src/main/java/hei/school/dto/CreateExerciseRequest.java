package hei.school.dto;

public record CreateExerciseRequest(
        String title,
        String description,
        Double maxPoints,
        String deadline,
        Integer durationMinutes,
        Long teacherId) {
}

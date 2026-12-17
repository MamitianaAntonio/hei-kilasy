package hei.school;

public record GradedSubmission(
        long id,
        double rawPoints,
        double maxPoints,
        double grade,
        boolean late,
        String feedback) {
}

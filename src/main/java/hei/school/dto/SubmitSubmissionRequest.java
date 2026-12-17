package hei.school.dto;

public record SubmitSubmissionRequest(
        Long studentId,
        String content,
        String repoUrl) {
}

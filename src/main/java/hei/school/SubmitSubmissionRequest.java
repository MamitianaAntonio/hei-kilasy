package hei.school;

public record SubmitSubmissionRequest(
        Long studentId,
        String content,
        String repoUrl) {
}

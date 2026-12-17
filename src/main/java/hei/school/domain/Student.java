package hei.school.domain;

public record Student(
        long id,
        String reference,
        String fullName,
        String email,
        String phone,
        String cohort) {
}

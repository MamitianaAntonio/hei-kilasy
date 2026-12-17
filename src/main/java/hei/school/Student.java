package hei.school;

public record Student(
        long id,
        String reference,
        String fullName,
        String email,
        String phone,
        String cohort) {
}

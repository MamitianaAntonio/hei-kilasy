package hei.school.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailGradeNotifier implements GradeNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(EmailGradeNotifier.class);

    private final JavaMailSender mailSender;

    public EmailGradeNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void notifyStudent(GradeNotification notification) {
        String fullName = notification.studentFullName();
        String firstName = fullName.split(" ")[0];
        String title = notification.exerciseTitle();
        String grade = notification.grade().toPlainString();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(notification.studentEmail());
        message.setSubject("Kilasy : nouvelle note pour " + title);
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour « " + title + " » est disponible : " + grade + "/20.\n";
        if (notification.feedback() != null && !notification.feedback().isBlank()) {
            text += "\nCommentaire de l'enseignant : " + notification.feedback() + "\n";
        }
        text += "\nL'équipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        LOG.info("Email de note envoyé à {}", notification.studentEmail());
    }
}

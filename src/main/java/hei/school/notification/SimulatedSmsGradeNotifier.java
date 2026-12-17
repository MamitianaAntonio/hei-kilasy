package hei.school.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Simulated SMS channel: the provider is not chosen yet.
 */
@Component
public class SimulatedSmsGradeNotifier implements GradeNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(SimulatedSmsGradeNotifier.class);

    @Override
    public void notifyStudent(GradeNotification notification) {
        String grade = notification.grade().toPlainString().replace('.', ',');
        LOG.info("[SMS] {} : Votre note pour « {} » est disponible : {}/20.",
                notification.studentPhone(), notification.exerciseTitle(), grade);
    }
}

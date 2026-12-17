package hei.school.notification;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Sends a grade notification through every configured channel.
 * A failing channel is logged and never prevents the other channels from running.
 */
@Service
public class GradeNotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(GradeNotificationService.class);

    private final List<GradeNotifier> notifiers;

    public GradeNotificationService(List<GradeNotifier> notifiers) {
        this.notifiers = notifiers;
    }

    public void notifyStudent(GradeNotification notification) {
        for (GradeNotifier notifier : notifiers) {
            try {
                notifier.notifyStudent(notification);
            } catch (RuntimeException exception) {
                LOG.warn("Notification failed through {}", notifier.getClass().getSimpleName(), exception);
            }
        }
    }
}

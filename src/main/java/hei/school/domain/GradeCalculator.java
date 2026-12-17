package hei.school.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

/**
 * Single source of truth for lateness and grading rules.
 *
 * <p>Points are converted to a grade out of 20. Each started day of delay
 * after the deadline removes 10%, capped at 50%. The final grade is rounded
 * to one decimal using HALF_UP.
 */
@Component
public class GradeCalculator {

    private static final BigDecimal MAX_GRADE = new BigDecimal("20");
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("0.10");
    private static final BigDecimal MAX_PENALTY = new BigDecimal("0.50");
    private static final int SCALE = 1;

    public boolean isLate(LocalDate deadline, LocalDateTime submittedAt) {
        return deadline != null && submittedAt.toLocalDate().isAfter(deadline);
    }

    public long daysLate(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        long minutesLate = Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        return minutesLate <= 0 ? 0 : (minutesLate + 1439) / 1440;
    }

    public BigDecimal computeGrade(double rawPoints, double maxPoints, LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal base = BigDecimal.valueOf(rawPoints)
                .multiply(MAX_GRADE)
                .divide(BigDecimal.valueOf(maxPoints), 10, RoundingMode.HALF_UP);
        BigDecimal penalty = DAILY_PENALTY
                .multiply(BigDecimal.valueOf(daysLate(deadline, submittedAt)))
                .min(MAX_PENALTY);
        return base.multiply(BigDecimal.ONE.subtract(penalty))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }
}

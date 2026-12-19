package edtech.queue;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class CourseDeadlinePolicy {
    private CourseDeadlinePolicy() {}

    public static Decision decide(LocalDate today, LocalDate deadline, int reminderDays) {
        long days = ChronoUnit.DAYS.between(today, deadline);
        if (days < 0) return Decision.OVERDUE;
        if (days <= reminderDays) return Decision.REMINDER;
        return Decision.ON_TRACK;
    }

    public enum Decision { OVERDUE, REMINDER, ON_TRACK }
}

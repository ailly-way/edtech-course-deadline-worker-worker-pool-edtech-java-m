package edtech.queue;

import java.time.LocalDate;

public final class CourseDeadlinePolicyTest {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 23);
        check(CourseDeadlinePolicy.Decision.REMINDER,
                CourseDeadlinePolicy.decide(today, today.plusDays(2), 3));
        check(CourseDeadlinePolicy.Decision.OVERDUE,
                CourseDeadlinePolicy.decide(today, today.minusDays(1), 3));
        System.out.println("deadline policy checks passed");
    }

    private static void check(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }
}

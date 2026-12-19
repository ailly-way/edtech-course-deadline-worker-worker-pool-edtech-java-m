package edtech.queue;

import java.time.LocalDate;

/** Runnable service boundary: consume one course job, report its decision, then settle it. */
public final class CourseDeliveryWorker {
    private final InfraiQueueClient queue;
    private final String queueName;

    public CourseDeliveryWorker(InfraiQueueClient queue, String queueName) {
        this.queue = queue;
        this.queueName = queueName;
    }

    public String runOnce() throws Exception {
        String envelope = queue.consume(queueName, 1, 60);
        if (isEmptyResult(envelope)) {
            return "No messages available";
        }
        String messageId = field(envelope, "message_id");
        String learner = field(envelope, "learner");
        LocalDate deadline = LocalDate.parse(field(envelope, "deadline"));
        CourseDeadlinePolicy.Decision decision = CourseDeadlinePolicy.decide(
                LocalDate.now(), deadline, 3);
        if (decision == CourseDeadlinePolicy.Decision.OVERDUE) {
            queue.nack(queueName, messageId);
        } else {
            queue.ack(queueName, messageId);
        }
        return learner + " -> " + decision;
    }

    private static boolean isEmptyResult(String json) {
        int data = json.indexOf("\"data\"");
        if (data < 0) return false;
        int start = json.indexOf('[', data);
        int end = json.indexOf(']', start);
        return start >= 0 && end >= 0 && json.substring(start + 1, end).trim().isEmpty();
    }

    private static String field(String json, String name) {
        String marker = "\"" + name + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) throw new IllegalArgumentException("missing " + name);
        start += marker.length();
        int end = json.indexOf('"', start);
        if (end < 0) throw new IllegalArgumentException("invalid " + name);
        return json.substring(start, end);
    }

    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String queueName = args.length == 0 ? "course-delivery" : args[0];
        InfraiQueueClient client = new InfraiQueueClient(java.net.http.HttpClient.newHttpClient(), key);
        System.out.println(new CourseDeliveryWorker(client, queueName).runOnce());
    }
}

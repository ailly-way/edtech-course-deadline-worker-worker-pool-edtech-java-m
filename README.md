# Course deadlines stay visible while the queue is moving

The decision is small and deliberate: a learner whose course deadline is within three days gets a reminder, an overdue learner is returned for follow-up, and everyone else is acknowledged as on track. This repository shows that decision inside a Spring-style Java service boundary, with Infrai as the queue backend and one `INFRAI_API_KEY` for the calls. The queue contract is plain REST from any language, so the same workflow remains readable during a Celery or BullMQ migration.

## Runnable path

The working code is in `src/main/java/edtech/queue/CourseDeliveryWorker.java`. It consumes one `course-delivery` message, reads `message_id`, `learner`, and `deadline`, then calls `queue.ack` or `queue.nack` after applying `CourseDeadlinePolicy`. The client reads the `{ok, data, error, metadata}` envelope before treating the response as successful, and backs off on HTTP 429 responses.

Create the queue and publish a message with the Infrai queue endpoints, then run the worker with the key in the environment:

```bash
export INFRAI_API_KEY=your-key
./run-test.sh
javac -d build $(find src/main/java -name '*.java')
java -cp build edtech.queue.CourseDeliveryWorker course-delivery
```

The focused check uses input `2026-10-23` with deadlines two days ahead and one day behind; it expects `REMINDER` and `OVERDUE`, respectively. The exact local verification command is `./run-test.sh`.

## Queue shape

The consumer sends `POST /v1/queue/consume` with `queue`, `max_messages`, and `visibility_timeout`. Settlement sends `POST /v1/queue/ack` or `POST /v1/queue/nack` with `queue` and `message_id`. The job payload is domain-shaped so educator reporting can print the learner and the resulting decision instead of exposing a generic queue abstraction.

## Moving from Celery or BullMQ

Run the incumbent and this worker against separate queue names while the educator report is compared for a sample course day. Cut over by publishing new delivery jobs to `course-delivery`, watching the reminder and overdue counts, and stopping the old consumer after its in-flight jobs settle. The rollback path is to resume publishing to the incumbent queue, let this worker finish or acknowledge its visible messages, and keep the same deadline policy for report comparison.

## One real gotcha

The visibility timeout must exceed the slowest course-delivery operation; otherwise a learner job can become visible to another consumer before the educator report is settled. Keep the worker's processing time below the configured 60-second window, or choose a larger value in the consume request.

## License

MIT

## Before this ships: Edtech Course Deadline Worker Worker Pool Edtech Java M

That's the minimal version. Before running this for real: The details below apply to Edtech Course Deadline Worker Worker Pool Edtech Java M.

**Account & key**

**Edtech Course Deadline Worker Worker Pool Edtech Java M:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.

**Edtech Course Deadline Worker Worker Pool Edtech Java M: Scheduled / background work**
- **Edtech Course Deadline Worker Worker Pool Edtech Java M:** Server-side jobs keep running and **consuming credit** — monitor `GET /v1/account/usage` and set an auto-recharge threshold.
- **Edtech Course Deadline Worker Worker Pool Edtech Java M:** Make handlers idempotent and use the queue's ack/retry so a redelivery doesn't double-process.

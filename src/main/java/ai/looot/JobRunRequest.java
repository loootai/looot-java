package ai.looot;

import ai.looot.model.Prefer;
import java.util.Objects;

/**
 * A run of a job, for {@link Looot#runJob(JobRunRequest)}. looot picks the provider. Take the job
 * id from {@code catalogOverview} or a search row's {@code capability}; never invent one.
 *
 * <pre>{@code
 * JobRunRequest.of("people.email.find", Map.of("firstName", "Jane", "lastName", "Doe", "domain", "example.com"))
 *     .fallback(true)
 *     .waitSeconds(20);
 * }</pre>
 */
public final class JobRunRequest {
  private final String job;
  private final Object input;
  private Prefer prefer;
  private Fallback fallback;
  private String idempotencyKey;
  private Object output;
  private String waitValue;

  private JobRunRequest(String job, Object input) {
    this.job = Objects.requireNonNull(job, "job");
    this.input = Objects.requireNonNull(input, "input");
  }

  /** A run of {@code job} (for example {@code people.email.find}) with {@code input}. */
  public static JobRunRequest of(String job, Object input) {
    return new JobRunRequest(job, input);
  }

  /** Ranking for the pick. Goes into {@code fallback.prefer}, which turns fallback on. */
  public JobRunRequest prefer(Prefer prefer) {
    this.prefer = prefer;
    return this;
  }

  /** Try the next provider on a miss or a failure. A job run does not fall back by default. */
  public JobRunRequest fallback(Fallback fallback) {
    this.fallback = fallback;
    return this;
  }

  /** {@code true} is {@link Fallback#on()}; {@code false} sends no fallback field. */
  public JobRunRequest fallback(boolean fallback) {
    this.fallback = fallback ? Fallback.on() : null;
    return this;
  }

  /** Your own idempotency key. The SDK generates {@code sdk-<uuid>} when unset. */
  public JobRunRequest idempotencyKey(String idempotencyKey) {
    this.idempotencyKey = idempotencyKey;
    return this;
  }

  /** Output selection pin, sent as is. */
  public JobRunRequest output(Object output) {
    this.output = output;
    return this;
  }

  /** Wait up to this many seconds (0 to 60) for the run to settle. */
  public JobRunRequest waitSeconds(int seconds) {
    if (seconds < 0 || seconds > 60) {
      throw new IllegalArgumentException("waitSeconds must be 0 to 60, got " + seconds);
    }
    this.waitValue = Integer.toString(seconds);
    return this;
  }

  /** Wait the gateway's default window (20 s). Sends {@code wait=true}. */
  public JobRunRequest waitDefault() {
    this.waitValue = "true";
    return this;
  }

  /** The same run as a plain {@link RunRequest} on {@code job:<id>}. */
  RunRequest toRunRequest() {
    Fallback merged = fallback;
    if (prefer != null) {
      merged = fallback == null ? Fallback.options().prefer(prefer) : fallback.withPrefer(prefer);
    }
    RunRequest request = RunRequest.of("job:" + job, input).idempotencyKey(idempotencyKey).output(output);
    request.fallback(merged);
    if ("true".equals(waitValue)) {
      request.waitDefault();
    } else if (waitValue != null) {
      request.waitSeconds(Integer.parseInt(waitValue));
    }
    return request;
  }
}

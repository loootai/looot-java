package ai.looot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Objects;
import java.util.Set;

/**
 * A run's lifecycle status. Works like an enum but keeps values this SDK does not know yet, so a
 * new status from the gateway never breaks a client.
 */
public final class RunStatus {
  public static final RunStatus QUEUED = new RunStatus("queued");
  public static final RunStatus RUNNING = new RunStatus("running");
  public static final RunStatus PENDING_PROVIDER = new RunStatus("pending_provider");
  public static final RunStatus COMPLETED = new RunStatus("completed");
  public static final RunStatus FAILED = new RunStatus("failed");
  public static final RunStatus BLOCKED = new RunStatus("blocked");
  public static final RunStatus STOPPED = new RunStatus("stopped");
  public static final RunStatus RECONCILIATION_PENDING = new RunStatus("reconciliation_pending");

  private static final Set<String> TERMINAL =
      Set.of("completed", "failed", "blocked", "stopped", "reconciliation_pending");

  private final String value;

  private RunStatus(String value) {
    this.value = value;
  }

  /** The status for a wire value, known or not. */
  @JsonCreator
  public static RunStatus of(String value) {
    return new RunStatus(Objects.requireNonNull(value, "value"));
  }

  /** The wire value, for example {@code completed}. */
  @JsonValue
  public String value() {
    return value;
  }

  /** True when polling can stop: completed, failed, blocked, stopped or reconciliation_pending. */
  public boolean isTerminal() {
    return TERMINAL.contains(value);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof RunStatus && ((RunStatus) other).value.equals(value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return value;
  }
}

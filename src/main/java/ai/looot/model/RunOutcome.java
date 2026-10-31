package ai.looot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Objects;

/**
 * Whether a run's answer was any good. Works like an enum but keeps values this SDK does not know
 * yet, so a new outcome from the gateway never breaks a client.
 */
public final class RunOutcome {
  public static final RunOutcome HIT = new RunOutcome("hit");
  public static final RunOutcome WEAK = new RunOutcome("weak");
  public static final RunOutcome MISS = new RunOutcome("miss");
  public static final RunOutcome ERROR = new RunOutcome("error");
  public static final RunOutcome REJECTED = new RunOutcome("rejected");
  public static final RunOutcome SKIPPED = new RunOutcome("skipped");
  public static final RunOutcome PENDING = new RunOutcome("pending");

  private final String value;

  private RunOutcome(String value) {
    this.value = value;
  }

  /** The outcome for a wire value, known or not. */
  @JsonCreator
  public static RunOutcome of(String value) {
    return new RunOutcome(Objects.requireNonNull(value, "value"));
  }

  /** The wire value, for example {@code hit}. */
  @JsonValue
  public String value() {
    return value;
  }

  /** True for a hit: the provider found what was asked. */
  public boolean isHit() {
    return "hit".equals(value);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof RunOutcome && ((RunOutcome) other).value.equals(value);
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

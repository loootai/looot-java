package ai.looot.model;

import com.fasterxml.jackson.annotation.JsonValue;

/** How looot ranks providers for a job or a fallback route. */
public enum Prefer {
  CHEAPEST("cheapest"),
  RELIABLE("reliable"),
  FASTEST("fastest"),
  BALANCED("balanced");

  private final String value;

  Prefer(String value) {
    this.value = value;
  }

  /** The wire value, for example {@code cheapest}. */
  @JsonValue
  public String value() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }
}

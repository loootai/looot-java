package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** On a fallback run: every provider tried and what each cost. */
public class Route extends LoootObject {
  private String servedBy;
  private String outcome;
  private Double chargedUsd;
  private Boolean capped;
  private List<RouteAttempt> attempts;
  private List<RouteSkip> skipped;
  private JsonNode summary;

  /** Wire field {@code servedBy}. */
  public String getServedBy() {
    return servedBy;
  }

  /** Wire field {@code outcome}. */
  public String getOutcome() {
    return outcome;
  }

  /** Wire field {@code chargedUsd}. */
  public Double getChargedUsd() {
    return chargedUsd;
  }

  /** Wire field {@code capped}. */
  public Boolean getCapped() {
    return capped;
  }

  /** Wire field {@code attempts}. */
  public List<RouteAttempt> getAttempts() {
    return attempts;
  }

  /** Wire field {@code skipped}. */
  public List<RouteSkip> getSkipped() {
    return skipped;
  }

  /** Wire field {@code summary}. */
  public JsonNode getSummary() {
    return summary;
  }
}

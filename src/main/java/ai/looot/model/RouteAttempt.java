package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;

/** One provider tried on a fallback route. */
public class RouteAttempt extends LoootObject {
  private Integer n;
  private String endpointId;
  private String provider;
  private String outcome;
  private String status;
  private Double chargedUsd;
  private Boolean billed;
  private Long ms;
  private String reason;
  private JsonNode verdict;

  /** Wire field {@code n}. */
  public Integer getN() {
    return n;
  }

  /** Wire field {@code endpointId}. */
  public String getEndpointId() {
    return endpointId;
  }

  /** Wire field {@code provider}. */
  public String getProvider() {
    return provider;
  }

  /** Wire field {@code outcome}. */
  public String getOutcome() {
    return outcome;
  }

  /** Wire field {@code status}. */
  public String getStatus() {
    return status;
  }

  /** Wire field {@code chargedUsd}. */
  public Double getChargedUsd() {
    return chargedUsd;
  }

  /** Wire field {@code billed}. */
  public Boolean getBilled() {
    return billed;
  }

  /** Wire field {@code ms}. */
  public Long getMs() {
    return ms;
  }

  /** Wire field {@code reason}. */
  public String getReason() {
    return reason;
  }

  /** Wire field {@code verdict}. */
  public JsonNode getVerdict() {
    return verdict;
  }
}

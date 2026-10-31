package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;

/** The workspace balance. {@code available} and {@code reserved} are USD. */
public class Balance extends LoootObject {
  private String workspaceId;
  private String currency;
  private Double available;
  private Double reserved;
  private JsonNode holds;
  private Long trialCreditMicros;
  private Long recentSpendMicros;
  private TopUpLink topUpLink;

  /** Wire field {@code workspaceId}. */
  public String getWorkspaceId() {
    return workspaceId;
  }

  /** Wire field {@code currency}. */
  public String getCurrency() {
    return currency;
  }

  /** Wire field {@code available}. */
  public Double getAvailable() {
    return available;
  }

  /** Wire field {@code reserved}. */
  public Double getReserved() {
    return reserved;
  }

  /** Wire field {@code holds}. */
  public JsonNode getHolds() {
    return holds;
  }

  /** Wire field {@code trialCreditMicros}. */
  public Long getTrialCreditMicros() {
    return trialCreditMicros;
  }

  /** Wire field {@code recentSpendMicros}. */
  public Long getRecentSpendMicros() {
    return recentSpendMicros;
  }

  /** Wire field {@code topUpLink}. */
  public TopUpLink getTopUpLink() {
    return topUpLink;
  }
}

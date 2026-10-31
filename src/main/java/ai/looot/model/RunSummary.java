package ai.looot.model;

/** One row of {@code listRuns}. With includeResult the full run fields are in {@link #extra()}. */
public class RunSummary extends LoootObject {
  private String runId;
  private String endpointId;
  private String job;
  private String providerId;
  private RunStatus status;
  private Integer providerResponseStatus;
  private String createdAt;
  private String completedAt;
  private Double actualCost;
  private RunError error;
  private Long resultBytes;
  private String servedEndpointId;
  private String servedProviderId;

  /** Wire field {@code runId}. */
  public String getRunId() {
    return runId;
  }

  /** Wire field {@code endpointId}. */
  public String getEndpointId() {
    return endpointId;
  }

  /** Wire field {@code job}. */
  public String getJob() {
    return job;
  }

  /** Wire field {@code providerId}. */
  public String getProviderId() {
    return providerId;
  }

  /** Wire field {@code status}. */
  public RunStatus getStatus() {
    return status;
  }

  /** Wire field {@code providerResponseStatus}. */
  public Integer getProviderResponseStatus() {
    return providerResponseStatus;
  }

  /** Wire field {@code createdAt}. */
  public String getCreatedAt() {
    return createdAt;
  }

  /** Wire field {@code completedAt}. */
  public String getCompletedAt() {
    return completedAt;
  }

  /** Wire field {@code actualCost}. */
  public Double getActualCost() {
    return actualCost;
  }

  /** Wire field {@code error}. */
  public RunError getError() {
    return error;
  }

  /** Wire field {@code resultBytes}. */
  public Long getResultBytes() {
    return resultBytes;
  }

  /** Wire field {@code servedEndpointId}. */
  public String getServedEndpointId() {
    return servedEndpointId;
  }

  /** Wire field {@code servedProviderId}. */
  public String getServedProviderId() {
    return servedProviderId;
  }
}

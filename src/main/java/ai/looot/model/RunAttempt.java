package ai.looot.model;

/** One durable provider attempt. Latency and receipt fields are in {@link #extra()}. */
public class RunAttempt extends LoootObject {
  private String providerId;
  private String status;
  private Integer providerResponseStatus;
  private Long costMicros;

  /** Wire field {@code providerId}. */
  public String getProviderId() {
    return providerId;
  }

  /** Wire field {@code status}. */
  public String getStatus() {
    return status;
  }

  /** Wire field {@code providerResponseStatus}. */
  public Integer getProviderResponseStatus() {
    return providerResponseStatus;
  }

  /** Wire field {@code costMicros}. */
  public Long getCostMicros() {
    return costMicros;
  }
}

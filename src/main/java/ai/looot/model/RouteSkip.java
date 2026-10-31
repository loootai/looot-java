package ai.looot.model;

/** An endpoint a fallback route skipped, with the reason. */
public class RouteSkip extends LoootObject {
  private String endpointId;
  private String providerId;
  private String code;
  private String reason;

  /** Wire field {@code endpointId}. */
  public String getEndpointId() {
    return endpointId;
  }

  /** Wire field {@code providerId}. */
  public String getProviderId() {
    return providerId;
  }

  /** Wire field {@code code}. */
  public String getCode() {
    return code;
  }

  /** Wire field {@code reason}. */
  public String getReason() {
    return reason;
  }
}

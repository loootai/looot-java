package ai.looot.model;

/** One discover candidate. */
public class DiscoverCandidate extends LoootObject {
  private String endpointId;
  private String provider;
  private String access;
  private String capability;

  /** Wire field {@code endpointId}. */
  public String getEndpointId() {
    return endpointId;
  }

  /** Wire field {@code provider}. */
  public String getProvider() {
    return provider;
  }

  /** Wire field {@code access}. */
  public String getAccess() {
    return access;
  }

  /** Wire field {@code capability}. */
  public String getCapability() {
    return capability;
  }
}

package ai.looot.model;

/** One row of the catalog endpoint listing. */
public class CatalogEndpoint extends LoootObject {
  private String endpointId;
  private String provider;
  private String name;
  private String capability;
  private String category;
  private String access;

  /** Wire field {@code endpointId}. */
  public String getEndpointId() {
    return endpointId;
  }

  /** Wire field {@code provider}. */
  public String getProvider() {
    return provider;
  }

  /** Wire field {@code name}. */
  public String getName() {
    return name;
  }

  /** Wire field {@code capability}. */
  public String getCapability() {
    return capability;
  }

  /** Wire field {@code category}. */
  public String getCategory() {
    return category;
  }

  /** Wire field {@code access}. */
  public String getAccess() {
    return access;
  }
}

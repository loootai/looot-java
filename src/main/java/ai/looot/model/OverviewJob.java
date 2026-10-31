package ai.looot.model;

/** One job in the overview. Prices are USD; per call and per result are never compared. */
public class OverviewJob extends LoootObject {
  private String id;
  private String title;
  private String category;
  private String platform;
  private Integer providerCount;
  private Integer endpointCount;
  private Integer runnableCount;
  private Double cheapestPerCall;
  private Double cheapestPerResult;

  /** Wire field {@code id}. */
  public String getId() {
    return id;
  }

  /** Wire field {@code title}. */
  public String getTitle() {
    return title;
  }

  /** Wire field {@code category}. */
  public String getCategory() {
    return category;
  }

  /** Wire field {@code platform}. */
  public String getPlatform() {
    return platform;
  }

  /** Wire field {@code providerCount}. */
  public Integer getProviderCount() {
    return providerCount;
  }

  /** Wire field {@code endpointCount}. */
  public Integer getEndpointCount() {
    return endpointCount;
  }

  /** Wire field {@code runnableCount}. */
  public Integer getRunnableCount() {
    return runnableCount;
  }

  /** Wire field {@code cheapestPerCall}. */
  public Double getCheapestPerCall() {
    return cheapestPerCall;
  }

  /** Wire field {@code cheapestPerResult}. */
  public Double getCheapestPerResult() {
    return cheapestPerResult;
  }
}

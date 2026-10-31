package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;

/** One search row. {@code estimatedPrice} is USD per {@code priceBasis}. */
public class SearchRow extends LoootObject {
  private String endpointId;
  private String provider;
  private String name;
  private String capability;
  private String sourceCapability;
  private String category;
  private String access;
  private Double estimatedPrice;
  private String priceBasis;
  private Double costPerSuccessUsd;
  private Works works;
  private Boolean async;
  private JsonNode credential;
  private JobRef job;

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

  /** Wire field {@code sourceCapability}. */
  public String getSourceCapability() {
    return sourceCapability;
  }

  /** Wire field {@code category}. */
  public String getCategory() {
    return category;
  }

  /** Wire field {@code access}. */
  public String getAccess() {
    return access;
  }

  /** Wire field {@code estimatedPrice}. */
  public Double getEstimatedPrice() {
    return estimatedPrice;
  }

  /** Wire field {@code priceBasis}. */
  public String getPriceBasis() {
    return priceBasis;
  }

  /** Wire field {@code costPerSuccessUsd}. */
  public Double getCostPerSuccessUsd() {
    return costPerSuccessUsd;
  }

  /** Wire field {@code works}. */
  public Works getWorks() {
    return works;
  }

  /** Wire field {@code async}. */
  public Boolean getAsync() {
    return async;
  }

  /** Wire field {@code credential}. */
  public JsonNode getCredential() {
    return credential;
  }

  /** Wire field {@code job}. */
  public JobRef getJob() {
    return job;
  }

  /** True when the endpoint can run now on looot's own key. */
  public boolean runsNow() {
    return "runs_now".equals(access);
  }
}

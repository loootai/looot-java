package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** One published catalog item with its parameters and price. */
public class PublicCatalogItem extends LoootObject {
  private String catalogItemId;
  private String revision;
  private String providerId;
  private String operationId;
  private String title;
  private String description;
  private List<String> categories;
  private List<String> capabilities;
  private List<CatalogParameter> parameters;
  private CatalogPrice price;
  private JsonNode verification;
  private String publishedAt;
  private String itemDigest;
  private String provenanceTier;

  /** Wire field {@code catalogItemId}. */
  public String getCatalogItemId() {
    return catalogItemId;
  }

  /** Wire field {@code revision}. */
  public String getRevision() {
    return revision;
  }

  /** Wire field {@code providerId}. */
  public String getProviderId() {
    return providerId;
  }

  /** Wire field {@code operationId}. */
  public String getOperationId() {
    return operationId;
  }

  /** Wire field {@code title}. */
  public String getTitle() {
    return title;
  }

  /** Wire field {@code description}. */
  public String getDescription() {
    return description;
  }

  /** Wire field {@code categories}. */
  public List<String> getCategories() {
    return categories;
  }

  /** Wire field {@code capabilities}. */
  public List<String> getCapabilities() {
    return capabilities;
  }

  /** Wire field {@code parameters}. */
  public List<CatalogParameter> getParameters() {
    return parameters;
  }

  /** Wire field {@code price}. */
  public CatalogPrice getPrice() {
    return price;
  }

  /** Wire field {@code verification}. */
  public JsonNode getVerification() {
    return verification;
  }

  /** Wire field {@code publishedAt}. */
  public String getPublishedAt() {
    return publishedAt;
  }

  /** Wire field {@code itemDigest}. */
  public String getItemDigest() {
    return itemDigest;
  }

  /** Wire field {@code provenanceTier}. */
  public String getProvenanceTier() {
    return provenanceTier;
  }
}

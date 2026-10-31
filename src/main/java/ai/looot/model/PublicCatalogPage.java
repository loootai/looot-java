package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** One page of the public catalog. {@code nextCursor} is null on the last page. */
public class PublicCatalogPage extends LoootObject {
  private List<PublicCatalogItem> items;
  private String catalogDigest;
  private String nextCursor;
  private JsonNode unsuppliedJobs;
  private JsonNode warnings;

  /** Wire field {@code items}. */
  public List<PublicCatalogItem> getItems() {
    return items;
  }

  /** Wire field {@code catalogDigest}. */
  public String getCatalogDigest() {
    return catalogDigest;
  }

  /** Wire field {@code nextCursor}. */
  public String getNextCursor() {
    return nextCursor;
  }

  /** Wire field {@code unsuppliedJobs}. */
  public JsonNode getUnsuppliedJobs() {
    return unsuppliedJobs;
  }

  /** Wire field {@code warnings}. */
  public JsonNode getWarnings() {
    return warnings;
  }
}

package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** The answer to a public catalog compare. */
public class PublicCatalogComparison extends LoootObject {
  private List<PublicCatalogItem> items;
  private JsonNode priceComparison;

  /** Wire field {@code items}. */
  public List<PublicCatalogItem> getItems() {
    return items;
  }

  /** Wire field {@code priceComparison}. */
  public JsonNode getPriceComparison() {
    return priceComparison;
  }
}

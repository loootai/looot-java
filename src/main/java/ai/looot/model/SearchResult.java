package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Ranked search results. {@code nextOffset} is null on the last page. */
public class SearchResult extends LoootObject {
  private String query;
  private Integer total;
  private List<SearchRow> endpoints;
  private Integer nextOffset;
  private String prefer;
  private JsonNode warnings;
  private JsonNode priceHint;

  /** Wire field {@code query}. */
  public String getQuery() {
    return query;
  }

  /** Wire field {@code total}. */
  public Integer getTotal() {
    return total;
  }

  /** Wire field {@code endpoints}. */
  public List<SearchRow> getEndpoints() {
    return endpoints;
  }

  /** Wire field {@code nextOffset}. */
  public Integer getNextOffset() {
    return nextOffset;
  }

  /** Wire field {@code prefer}. */
  public String getPrefer() {
    return prefer;
  }

  /** Wire field {@code warnings}. */
  public JsonNode getWarnings() {
    return warnings;
  }

  /** Wire field {@code priceHint}. */
  public JsonNode getPriceHint() {
    return priceHint;
  }
}

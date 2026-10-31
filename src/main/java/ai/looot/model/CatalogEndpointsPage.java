package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** One page of the catalog endpoint listing. {@code nextCursor} is null on the last page. */
public class CatalogEndpointsPage extends LoootObject {
  private List<CatalogEndpoint> endpoints;
  private String nextCursor;
  private JsonNode facets;

  /** Wire field {@code endpoints}. */
  public List<CatalogEndpoint> getEndpoints() {
    return endpoints;
  }

  /** Wire field {@code nextCursor}. */
  public String getNextCursor() {
    return nextCursor;
  }

  /** Wire field {@code facets}. */
  public JsonNode getFacets() {
    return facets;
  }
}

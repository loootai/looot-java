package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Up to 5 candidate endpoints for a plain-words ask. */
public class DiscoverResult extends LoootObject {
  private List<DiscoverCandidate> candidates;
  private JsonNode meta;

  /** Wire field {@code candidates}. */
  public List<DiscoverCandidate> getCandidates() {
    return candidates;
  }

  /** Wire field {@code meta}. */
  public JsonNode getMeta() {
    return meta;
  }
}

package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;

/** What {@code inspect} returns: the endpoint, its price range and its input schema. */
public class Operation extends LoootObject {
  private OperationEndpoint endpoint;
  private JsonNode estimatedMaxCost;
  private JsonNode priceRange;
  private JsonNode inputSchema;
  private JsonNode requestBinding;
  private JsonNode uiSchema;
  private JsonNode outputFormat;
  private JsonNode usageHints;

  /** Wire field {@code endpoint}. */
  public OperationEndpoint getEndpoint() {
    return endpoint;
  }

  /** Wire field {@code estimatedMaxCost}. */
  public JsonNode getEstimatedMaxCost() {
    return estimatedMaxCost;
  }

  /** Wire field {@code priceRange}. */
  public JsonNode getPriceRange() {
    return priceRange;
  }

  /** Wire field {@code inputSchema}. */
  public JsonNode getInputSchema() {
    return inputSchema;
  }

  /** Wire field {@code requestBinding}. */
  public JsonNode getRequestBinding() {
    return requestBinding;
  }

  /** Wire field {@code uiSchema}. */
  public JsonNode getUiSchema() {
    return uiSchema;
  }

  /** Wire field {@code outputFormat}. */
  public JsonNode getOutputFormat() {
    return outputFormat;
  }

  /** Wire field {@code usageHints}. */
  public JsonNode getUsageHints() {
    return usageHints;
  }
}

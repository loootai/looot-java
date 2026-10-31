package ai.looot.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base for every response model. The gateway adds fields over time, so any key a model does not
 * type is kept in {@link #extra()} and stays readable with {@link #get(String)}.
 */
public abstract class LoootObject {
  @JsonIgnore private final Map<String, JsonNode> extraFields = new LinkedHashMap<>();
  @JsonIgnore private JsonNode jsonNode;

  @JsonAnySetter
  void putExtra(String key, JsonNode value) {
    extraFields.put(key, value);
  }

  /** Fields the gateway sent that this model does not type. */
  @JsonAnyGetter
  public Map<String, JsonNode> extra() {
    return Collections.unmodifiableMap(extraFields);
  }

  /**
   * One field by its wire name. Reads the whole response when this is a top-level response,
   * else only the untyped fields. Returns null when the field is absent.
   */
  public JsonNode get(String field) {
    if (jsonNode != null) {
      return jsonNode.get(field);
    }
    return extraFields.get(field);
  }

  /** The whole decoded JSON of a top-level response. Null on nested objects. */
  public JsonNode json() {
    return jsonNode;
  }

  /** Called by the client after decoding a top-level response. */
  public void attachJson(JsonNode node) {
    this.jsonNode = node;
  }

  @Override
  public String toString() {
    return getClass().getSimpleName() + (jsonNode != null ? jsonNode.toString() : extraFields.toString());
  }
}

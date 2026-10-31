package ai.looot;

import ai.looot.model.Prefer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The {@code fallback} field of a run: when the first provider misses or fails, try the next
 * one. {@link #on()} sends {@code true}; {@link #options()} sends an object with only the fields
 * you set.
 */
public final class Fallback {
  private final boolean plainTrue;
  private Boolean enabled;
  private Integer maxAttempts;
  private Double maxCostUsd;
  private Prefer prefer;
  private List<String> exclude;
  private Boolean stopAtFirstMiss;

  private Fallback(boolean plainTrue) {
    this.plainTrue = plainTrue;
  }

  /** Fallback on with the gateway defaults. Sends {@code "fallback": true}. */
  public static Fallback on() {
    return new Fallback(true);
  }

  /** Fallback off. Sends {@code "fallback": {"enabled": false}}. */
  public static Fallback off() {
    return new Fallback(false).enabled(false);
  }

  /** A fallback object; set the fields you need. */
  public static Fallback options() {
    return new Fallback(false);
  }

  /** False turns fallback off. */
  public Fallback enabled(boolean enabled) {
    return copy().setEnabled(enabled);
  }

  /** Providers tried, 1 to 10. Default 3. */
  public Fallback maxAttempts(int maxAttempts) {
    Fallback next = copy();
    next.maxAttempts = maxAttempts;
    return next;
  }

  /** Cap in USD for the whole route, above 0 and at most 100. It can only lower the default. */
  public Fallback maxCostUsd(double maxCostUsd) {
    Fallback next = copy();
    next.maxCostUsd = maxCostUsd;
    return next;
  }

  /** Ranking: cheapest, reliable, fastest or balanced (default). */
  public Fallback prefer(Prefer prefer) {
    Fallback next = copy();
    next.prefer = prefer;
    return next;
  }

  /** Endpoint or provider ids to skip, up to 50. */
  public Fallback exclude(String... ids) {
    Fallback next = copy();
    next.exclude = new ArrayList<>(Arrays.asList(ids));
    return next;
  }

  /** Stop at the first empty answer. */
  public Fallback stopAtFirstMiss(boolean stopAtFirstMiss) {
    Fallback next = copy();
    next.stopAtFirstMiss = stopAtFirstMiss;
    return next;
  }

  Prefer getPrefer() {
    return prefer;
  }

  private Fallback setEnabled(boolean value) {
    this.enabled = value;
    return this;
  }

  // Setting a field on Fallback.on() turns it into an object, so copies never keep plainTrue.
  private Fallback copy() {
    Fallback next = new Fallback(false);
    next.enabled = enabled;
    next.maxAttempts = maxAttempts;
    next.maxCostUsd = maxCostUsd;
    next.prefer = prefer;
    next.exclude = exclude == null ? null : new ArrayList<>(exclude);
    next.stopAtFirstMiss = stopAtFirstMiss;
    return next;
  }

  /** The value of the body's {@code fallback} field. */
  JsonNode toJson() {
    if (plainTrue) {
      return BooleanNode.TRUE;
    }
    ObjectNode node = JsonNodeFactory.instance.objectNode();
    if (enabled != null) node.put("enabled", enabled);
    if (maxAttempts != null) node.put("maxAttempts", maxAttempts);
    if (maxCostUsd != null) node.put("maxCostUsd", maxCostUsd);
    if (prefer != null) node.put("prefer", prefer.value());
    if (exclude != null) {
      ArrayNode list = node.putArray("exclude");
      exclude.forEach(list::add);
    }
    if (stopAtFirstMiss != null) node.put("stopAtFirstMiss", stopAtFirstMiss);
    return node;
  }

  /** Same fallback with {@code prefer} set, as {@code runJob} needs. */
  Fallback withPrefer(Prefer value) {
    return prefer(value);
  }
}

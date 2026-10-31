package ai.looot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Ask looot for a provider or job the catalog does not have, for {@link Looot#capabilityRequest}. */
public final class CapabilityRequest {
  private final String title;
  private final String description;
  private String requestId;
  private List<String> desiredInputs;
  private List<String> desiredOutputs;
  private String idempotencyKey;

  private CapabilityRequest(String title, String description) {
    this.title = Objects.requireNonNull(title, "title");
    this.description = Objects.requireNonNull(description, "description");
  }

  /** A request with a short title (at most 200 characters) and a description (at most 2000). */
  public static CapabilityRequest of(String title, String description) {
    return new CapabilityRequest(title, description);
  }

  /** Your id for the request: lowercase letters, digits, {@code _} or {@code -}. Generated when unset. */
  public CapabilityRequest requestId(String requestId) {
    this.requestId = requestId;
    return this;
  }

  /** Inputs you would give. */
  public CapabilityRequest desiredInputs(String... inputs) {
    this.desiredInputs = new ArrayList<>(Arrays.asList(inputs));
    return this;
  }

  /** Outputs you want back. */
  public CapabilityRequest desiredOutputs(String... outputs) {
    this.desiredOutputs = new ArrayList<>(Arrays.asList(outputs));
    return this;
  }

  /** Your idempotency key. Generated when unset. */
  public CapabilityRequest idempotencyKey(String idempotencyKey) {
    this.idempotencyKey = idempotencyKey;
    return this;
  }

  String getTitle() {
    return title;
  }

  String getDescription() {
    return description;
  }

  String getRequestId() {
    return requestId;
  }

  List<String> getDesiredInputs() {
    return desiredInputs;
  }

  List<String> getDesiredOutputs() {
    return desiredOutputs;
  }

  String getIdempotencyKey() {
    return idempotencyKey;
  }
}

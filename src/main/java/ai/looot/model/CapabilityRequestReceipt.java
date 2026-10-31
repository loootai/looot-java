package ai.looot.model;

/** The gateway's receipt for a capability request. */
public class CapabilityRequestReceipt extends LoootObject {
  private String requestId;
  private String status;

  /** Wire field {@code requestId}. */
  public String getRequestId() {
    return requestId;
  }

  /** Wire field {@code status}. */
  public String getStatus() {
    return status;
  }
}

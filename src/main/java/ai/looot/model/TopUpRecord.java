package ai.looot.model;

/** One past top-up. */
public class TopUpRecord extends LoootObject {
  private Long amountMicros;
  private String status;
  private String createdAt;

  /** Wire field {@code amountMicros}. */
  public Long getAmountMicros() {
    return amountMicros;
  }

  /** Wire field {@code status}. */
  public String getStatus() {
    return status;
  }

  /** Wire field {@code createdAt}. */
  public String getCreatedAt() {
    return createdAt;
  }
}

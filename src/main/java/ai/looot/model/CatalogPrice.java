package ai.looot.model;

/** A public catalog price. {@code state} is known, unknown or uncomputable. */
public class CatalogPrice extends LoootObject {
  private String state;
  private Long amountMicros;
  private String currency;
  private String unit;
  private String effectiveAt;
  private String reason;

  /** Wire field {@code state}. */
  public String getState() {
    return state;
  }

  /** Wire field {@code amountMicros}. */
  public Long getAmountMicros() {
    return amountMicros;
  }

  /** Wire field {@code currency}. */
  public String getCurrency() {
    return currency;
  }

  /** Wire field {@code unit}. */
  public String getUnit() {
    return unit;
  }

  /** Wire field {@code effectiveAt}. */
  public String getEffectiveAt() {
    return effectiveAt;
  }

  /** Wire field {@code reason}. */
  public String getReason() {
    return reason;
  }

  /** True when the price is known and {@code amountMicros} is set. */
  public boolean isKnown() {
    return "known".equals(state);
  }
}

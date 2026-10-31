package ai.looot.model;

/** An endpoint's price as {@code inspect} shows it. */
public class OperationPrice extends LoootObject {
  private String estimateFormula;

  /** Wire field {@code estimateFormula}. */
  public String getEstimateFormula() {
    return estimateFormula;
  }
}

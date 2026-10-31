package ai.looot.model;

/** Measured reliability of an endpoint. */
public class Works extends LoootObject {
  private Double rate;
  private Integer runs;
  private Long p50Ms;
  private Boolean thin;

  /** Wire field {@code rate}. */
  public Double getRate() {
    return rate;
  }

  /** Wire field {@code runs}. */
  public Integer getRuns() {
    return runs;
  }

  /** Wire field {@code p50Ms}. */
  public Long getP50Ms() {
    return p50Ms;
  }

  /** Wire field {@code thin}. */
  public Boolean getThin() {
    return thin;
  }
}

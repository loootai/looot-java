package ai.looot.model;

/** The endpoint part of an {@link Operation}. */
public class OperationEndpoint extends LoootObject {
  private String id;
  private String capability;
  private OperationPrice price;
  private String effectClassification;

  /** Wire field {@code id}. */
  public String getId() {
    return id;
  }

  /** Wire field {@code capability}. */
  public String getCapability() {
    return capability;
  }

  /** Wire field {@code price}. */
  public OperationPrice getPrice() {
    return price;
  }

  /** Wire field {@code effectClassification}. */
  public String getEffectClassification() {
    return effectClassification;
  }

  /** True when the endpoint writes or acts somewhere (sends, posts, changes data). */
  public boolean isEffectful() {
    return "effectful".equals(effectClassification);
  }
}

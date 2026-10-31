package ai.looot.model;

/** One input parameter of a public catalog item. */
public class CatalogParameter extends LoootObject {
  private String name;
  private String location;
  private Boolean required;
  private String description;

  /** Wire field {@code name}. */
  public String getName() {
    return name;
  }

  /** Wire field {@code location}. */
  public String getLocation() {
    return location;
  }

  /** Wire field {@code required}. */
  public Boolean getRequired() {
    return required;
  }

  /** Wire field {@code description}. */
  public String getDescription() {
    return description;
  }
}

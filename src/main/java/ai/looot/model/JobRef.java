package ai.looot.model;

/** A job id and its title. */
public class JobRef extends LoootObject {
  private String id;
  private String title;

  /** Wire field {@code id}. */
  public String getId() {
    return id;
  }

  /** Wire field {@code title}. */
  public String getTitle() {
    return title;
  }
}

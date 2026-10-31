package ai.looot.model;

import java.util.List;

/** Every durable attempt of a run. */
public class RunAttempts extends LoootObject {
  private List<RunAttempt> attempts;

  /** Wire field {@code attempts}. */
  public List<RunAttempt> getAttempts() {
    return attempts;
  }
}

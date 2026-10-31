package ai.looot.model;

import java.util.List;

/** Past top-ups of the workspace. */
public class TopUpList extends LoootObject {
  private List<TopUpRecord> topUps;

  /** Wire field {@code topUps}. */
  public List<TopUpRecord> getTopUps() {
    return topUps;
  }
}

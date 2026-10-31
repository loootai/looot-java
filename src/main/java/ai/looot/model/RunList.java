package ai.looot.model;

import java.util.List;

/** One page of runs, newest first. {@code nextCursor} is null on the last page. */
public class RunList extends LoootObject {
  private List<RunSummary> runs;
  private String nextCursor;

  /** Wire field {@code runs}. */
  public List<RunSummary> getRuns() {
    return runs;
  }

  /** Wire field {@code nextCursor}. */
  public String getNextCursor() {
    return nextCursor;
  }
}

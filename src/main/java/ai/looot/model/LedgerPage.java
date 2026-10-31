package ai.looot.model;

import java.util.List;

/** One page of ledger entries, newest first. {@code nextCursor} is null on the last page. */
public class LedgerPage extends LoootObject {
  private List<LedgerEntry> entries;
  private String nextCursor;

  /** Wire field {@code entries}. */
  public List<LedgerEntry> getEntries() {
    return entries;
  }

  /** Wire field {@code nextCursor}. */
  public String getNextCursor() {
    return nextCursor;
  }
}

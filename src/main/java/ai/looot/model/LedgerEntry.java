package ai.looot.model;

/** One ledger entry. Amount and kind fields are in {@link #extra()}. */
public class LedgerEntry extends LoootObject {
  private String entryId;

  /** Wire field {@code entryId}. */
  public String getEntryId() {
    return entryId;
  }
}

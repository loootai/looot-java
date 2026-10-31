package ai.looot;

/** Query for {@link Looot#ledger(LedgerParams)}. */
public final class LedgerParams extends QueryParams<LedgerParams> {
  /** Page size, 1 to 50. */
  public LedgerParams limit(Integer limit) {
    return set("limit", limit);
  }

  /** The {@code nextCursor} of the previous page. */
  public LedgerParams cursor(String cursor) {
    return set("cursor", cursor);
  }
}

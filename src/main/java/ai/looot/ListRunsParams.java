package ai.looot;

/** Query for {@link Looot#listRuns(ListRunsParams)}. */
public final class ListRunsParams extends QueryParams<ListRunsParams> {
  /** Only runs with this status, for example {@code completed}. */
  public ListRunsParams status(String status) {
    return set("status", status);
  }

  /** Job id with dots. */
  public ListRunsParams capability(String capability) {
    return set("capability", capability);
  }

  /** Page size, 1 to 50. Default 20. */
  public ListRunsParams limit(Integer limit) {
    return set("limit", limit);
  }

  /** The {@code nextCursor} of the previous page. */
  public ListRunsParams cursor(String cursor) {
    return set("cursor", cursor);
  }

  /** Full run records in place of summaries. */
  public ListRunsParams includeResult(Boolean includeResult) {
    return set("includeResult", includeResult);
  }
}

package ai.looot;

/** Query for {@link Looot#getRun(String, GetRunParams)}. Trimming never changes the charge. */
public final class GetRunParams extends QueryParams<GetRunParams> {
  /** Comma-separated dotted paths of {@code result} to keep. */
  public GetRunParams fields(String fields) {
    return set("fields", fields);
  }

  /** Cap every list in the result, 1 to 10000. */
  public GetRunParams maxItems(Integer maxItems) {
    return set("max_items", maxItems);
  }
}

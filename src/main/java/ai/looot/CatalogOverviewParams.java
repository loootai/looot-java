package ai.looot;

/** Query for {@link Looot#catalogOverview(CatalogOverviewParams)}. */
public final class CatalogOverviewParams extends QueryParams<CatalogOverviewParams> {
  /** {@code summary} (default), {@code platforms}, {@code jobs} or {@code full}. */
  public CatalogOverviewParams depth(String depth) {
    return set("depth", depth);
  }

  /** Only this category. */
  public CatalogOverviewParams category(String category) {
    return set("category", category);
  }

  /** Only this platform. */
  public CatalogOverviewParams platform(String platform) {
    return set("platform", platform);
  }

  /** Jobs matching a topic, at most 25. */
  public CatalogOverviewParams topic(String topic) {
    return set("topic", topic);
  }
}

package ai.looot;

/** Query for {@link Looot#discover(DiscoverParams)}. */
public final class DiscoverParams extends QueryParams<DiscoverParams> {
  /** What you want done, in plain words. */
  public DiscoverParams query(String query) {
    return set("query", query);
  }

  /** Discovery mode, for example {@code auto}. */
  public DiscoverParams mode(String mode) {
    return set("mode", mode);
  }

  /** Ranking: cheapest, reliable, fastest or balanced. */
  public DiscoverParams prefer(ai.looot.model.Prefer prefer) {
    return set("prefer", prefer);
  }

  /** Job id with dots. */
  public DiscoverParams capability(String capability) {
    return set("capability", capability);
  }

  /** Only this category. */
  public DiscoverParams category(String category) {
    return set("category", category);
  }

  /** Only this provider. */
  public DiscoverParams provider(String provider) {
    return set("provider", provider);
  }

  /** Only this endpoint. */
  public DiscoverParams endpointId(String endpointId) {
    return set("endpointId", endpointId);
  }

  /** Price cap in USD. */
  public DiscoverParams maxPrice(Double maxPrice) {
    return set("maxPrice", maxPrice);
  }

  /** How many candidates, at most 5. */
  public DiscoverParams resultLimit(Integer resultLimit) {
    return set("resultLimit", resultLimit);
  }

  /** Response detail level. */
  public DiscoverParams detail(String detail) {
    return set("detail", detail);
  }

  /** Include endpoints this workspace cannot run now. */
  public DiscoverParams includeUnavailable(Boolean includeUnavailable) {
    return set("includeUnavailable", includeUnavailable);
  }
}

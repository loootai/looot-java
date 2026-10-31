package ai.looot;

/** Query for {@link Looot#search(SearchParams)}. */
public final class SearchParams extends QueryParams<SearchParams> {
  /** What you want done, in plain words. */
  public SearchParams q(String q) {
    return set("q", q);
  }

  /** Page size, 1 to 200. */
  public SearchParams limit(Integer limit) {
    return set("limit", limit);
  }

  /** The {@code nextOffset} of the previous page. */
  public SearchParams offset(Integer offset) {
    return set("offset", offset);
  }

  /** Only this category. */
  public SearchParams category(String category) {
    return set("category", category);
  }

  /** Only this platform. */
  public SearchParams platform(String platform) {
    return set("platform", platform);
  }

  /** Only this provider. */
  public SearchParams provider(String provider) {
    return set("provider", provider);
  }

  /** Job id with dots, for example {@code people.email.find}. */
  public SearchParams capability(String capability) {
    return set("capability", capability);
  }

  /** Only endpoints that run on looot's own key. */
  public SearchParams keyless(Boolean keyless) {
    return set("keyless", keyless);
  }

  /** Only verified endpoints. */
  public SearchParams verified(Boolean verified) {
    return set("verified", verified);
  }

  /** Include or exclude mock endpoints. */
  public SearchParams mock(Boolean mock) {
    return set("mock", mock);
  }

  /** Price cap in millionths of a dollar. */
  public SearchParams maxPriceMicros(Long maxPriceMicros) {
    return set("maxPriceMicros", maxPriceMicros);
  }

  /** Ranking: cheapest, reliable, fastest or balanced. */
  public SearchParams prefer(ai.looot.model.Prefer prefer) {
    return set("prefer", prefer);
  }
}

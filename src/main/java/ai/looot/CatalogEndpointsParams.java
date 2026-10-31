package ai.looot;

/** Query for {@link Looot#catalogEndpoints(CatalogEndpointsParams)}. */
public final class CatalogEndpointsParams extends QueryParams<CatalogEndpointsParams> {
  /** Job id with dots. */
  public CatalogEndpointsParams capability(String capability) {
    return set("capability", capability);
  }

  /** Only this category. */
  public CatalogEndpointsParams category(String category) {
    return set("category", category);
  }

  /** Only this platform. */
  public CatalogEndpointsParams platform(String platform) {
    return set("platform", platform);
  }

  /** Only this provider. */
  public CatalogEndpointsParams provider(String provider) {
    return set("provider", provider);
  }

  /** Price cap in millionths of a dollar. */
  public CatalogEndpointsParams maxPriceMicros(Long maxPriceMicros) {
    return set("maxPriceMicros", maxPriceMicros);
  }

  /** Page size, 1 to 5000. */
  public CatalogEndpointsParams limit(Integer limit) {
    return set("limit", limit);
  }

  /** The {@code nextCursor} of the previous page. */
  public CatalogEndpointsParams cursor(String cursor) {
    return set("cursor", cursor);
  }

  /** Add counts per facet. */
  public CatalogEndpointsParams facets(Boolean facets) {
    return set("facets", facets);
  }

  /** Include endpoints this workspace cannot run now. */
  public CatalogEndpointsParams includeUnavailable(Boolean includeUnavailable) {
    return set("includeUnavailable", includeUnavailable);
  }
}

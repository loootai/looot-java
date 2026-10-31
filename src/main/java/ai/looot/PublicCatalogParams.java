package ai.looot;

/** Query for {@link Looot#publicCatalog(PublicCatalogParams)}. */
public final class PublicCatalogParams extends QueryParams<PublicCatalogParams> {
  /** Free text. */
  public PublicCatalogParams q(String q) {
    return set("q", q);
  }

  /** Free text, same as {@code q}. */
  public PublicCatalogParams text(String text) {
    return set("text", text);
  }

  /** Job id with dots turned into underscores, for example {@code people_email_verify}. */
  public PublicCatalogParams capability(String capability) {
    return set("capability", capability);
  }

  /** Only this category. */
  public PublicCatalogParams category(String category) {
    return set("category", category);
  }

  /** Only this provider. */
  public PublicCatalogParams provider(String provider) {
    return set("provider", provider);
  }

  /** Only this operation id. */
  public PublicCatalogParams operationId(String operationId) {
    return set("operationId", operationId);
  }

  /** Page size, 1 to 100. Default 25. */
  public PublicCatalogParams limit(Integer limit) {
    return set("limit", limit);
  }

  /** The {@code nextCursor} of the previous page. */
  public PublicCatalogParams cursor(String cursor) {
    return set("cursor", cursor);
  }
}

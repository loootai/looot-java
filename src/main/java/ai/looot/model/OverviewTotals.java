package ai.looot.model;

/** Catalog-wide counts. */
public class OverviewTotals extends LoootObject {
  private Integer categories;
  private Integer platforms;
  private Integer jobs;
  private Integer providers;
  private Integer endpoints;
  private Integer runnableEndpoints;

  /** Wire field {@code categories}. */
  public Integer getCategories() {
    return categories;
  }

  /** Wire field {@code platforms}. */
  public Integer getPlatforms() {
    return platforms;
  }

  /** Wire field {@code jobs}. */
  public Integer getJobs() {
    return jobs;
  }

  /** Wire field {@code providers}. */
  public Integer getProviders() {
    return providers;
  }

  /** Wire field {@code endpoints}. */
  public Integer getEndpoints() {
    return endpoints;
  }

  /** Wire field {@code runnableEndpoints}. */
  public Integer getRunnableEndpoints() {
    return runnableEndpoints;
  }
}

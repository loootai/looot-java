package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** The catalog overview: totals and categories, or the jobs matching a topic. */
public class CatalogOverview extends LoootObject {
  private String revision;
  private String builtAt;
  private String depth;
  private OverviewTotals totals;
  private List<JsonNode> categories;
  private String topic;
  private Integer matchCount;
  private Boolean truncated;
  private List<OverviewJob> jobs;

  /** Wire field {@code revision}. */
  public String getRevision() {
    return revision;
  }

  /** Wire field {@code builtAt}. */
  public String getBuiltAt() {
    return builtAt;
  }

  /** Wire field {@code depth}. */
  public String getDepth() {
    return depth;
  }

  /** Wire field {@code totals}. */
  public OverviewTotals getTotals() {
    return totals;
  }

  /** Wire field {@code categories}. */
  public List<JsonNode> getCategories() {
    return categories;
  }

  /** Wire field {@code topic}. */
  public String getTopic() {
    return topic;
  }

  /** Wire field {@code matchCount}. */
  public Integer getMatchCount() {
    return matchCount;
  }

  /** Wire field {@code truncated}. */
  public Boolean getTruncated() {
    return truncated;
  }

  /** Wire field {@code jobs}. */
  public List<OverviewJob> getJobs() {
    return jobs;
  }
}

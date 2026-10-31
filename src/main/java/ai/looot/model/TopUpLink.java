package ai.looot.model;

/** Where the user adds credit. {@code checkoutUrl} is set only when a session is open. */
public class TopUpLink extends LoootObject {
  private Double minimumUsd;
  private Double suggestedUsd;
  private String checkoutUrl;
  private String dashboardUrl;
  private String message;
  private String reason;

  /** Wire field {@code minimumUsd}. */
  public Double getMinimumUsd() {
    return minimumUsd;
  }

  /** Wire field {@code suggestedUsd}. */
  public Double getSuggestedUsd() {
    return suggestedUsd;
  }

  /** Wire field {@code checkoutUrl}. */
  public String getCheckoutUrl() {
    return checkoutUrl;
  }

  /** Wire field {@code dashboardUrl}. */
  public String getDashboardUrl() {
    return dashboardUrl;
  }

  /** Wire field {@code message}. */
  public String getMessage() {
    return message;
  }

  /** Wire field {@code reason}. */
  public String getReason() {
    return reason;
  }

  /** The link to show the user: the checkout URL when set, else the dashboard URL. */
  public String url() {
    return checkoutUrl != null && !checkoutUrl.isEmpty() ? checkoutUrl : dashboardUrl;
  }
}

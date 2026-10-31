package ai.looot.model;

/** The {@code topUp} object of a 402 {@code insufficient_balance} answer. */
public class TopUp extends LoootObject {
  private String checkoutUrl;
  private String dashboardUrl;

  /** Wire field {@code checkoutUrl}. */
  public String getCheckoutUrl() {
    return checkoutUrl;
  }

  /** Wire field {@code dashboardUrl}. */
  public String getDashboardUrl() {
    return dashboardUrl;
  }

  /** The link to show the user: the checkout URL when set, else the dashboard URL. */
  public String url() {
    return checkoutUrl != null && !checkoutUrl.isEmpty() ? checkoutUrl : dashboardUrl;
  }
}

package ai.looot.model;

/** Why a run failed. {@code retryHint} is one sentence to show the user as is. */
public class RunError extends LoootObject {
  private String code;
  private String message;
  private String requestId;
  private Integer providerStatus;
  private String whoseError;
  private Boolean retryable;
  private String retryHint;

  /** Wire field {@code code}. */
  public String getCode() {
    return code;
  }

  /** Wire field {@code message}. */
  public String getMessage() {
    return message;
  }

  /** Wire field {@code requestId}. */
  public String getRequestId() {
    return requestId;
  }

  /** Wire field {@code providerStatus}. */
  public Integer getProviderStatus() {
    return providerStatus;
  }

  /** Wire field {@code whoseError}. */
  public String getWhoseError() {
    return whoseError;
  }

  /** Wire field {@code retryable}. */
  public Boolean getRetryable() {
    return retryable;
  }

  /** Wire field {@code retryHint}. */
  public String getRetryHint() {
    return retryHint;
  }

  /** True when a new run with a new idempotency key may succeed. */
  public boolean isRetryable() {
    return Boolean.TRUE.equals(retryable);
  }
}

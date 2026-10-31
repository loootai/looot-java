package ai.looot.model;

/** The workspace and role behind the token. */
public class Whoami extends LoootObject {
  private String workspaceId;
  private String membershipId;
  private String role;

  /** Wire field {@code workspaceId}. */
  public String getWorkspaceId() {
    return workspaceId;
  }

  /** Wire field {@code membershipId}. */
  public String getMembershipId() {
    return membershipId;
  }

  /** Wire field {@code role}. */
  public String getRole() {
    return role;
  }
}

package ai.looot.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** On a job run: the job asked for and the endpoint looot picked. */
public class RequestedJob extends LoootObject {
  private String id;
  private String job;
  private String prefer;
  private String pickedEndpointId;
  private String reason;
  private List<JsonNode> skipped;

  /** Wire field {@code id}. */
  public String getId() {
    return id;
  }

  /** Wire field {@code job}. */
  public String getJob() {
    return job;
  }

  /** Wire field {@code prefer}. */
  public String getPrefer() {
    return prefer;
  }

  /** Wire field {@code pickedEndpointId}. */
  public String getPickedEndpointId() {
    return pickedEndpointId;
  }

  /** Wire field {@code reason}. */
  public String getReason() {
    return reason;
  }

  /** Wire field {@code skipped}. */
  public List<JsonNode> getSkipped() {
    return skipped;
  }
}

package ai.looot;

/** A file a run produced, from {@link Looot#downloadMedia(String)}. */
public final class MediaDownload {
  private final byte[] bytes;
  private final String contentType;

  MediaDownload(byte[] bytes, String contentType) {
    this.bytes = bytes;
    this.contentType = contentType;
  }

  /** The file's bytes. */
  public byte[] getBytes() {
    return bytes.clone();
  }

  /** The {@code content-type} header, or null. */
  public String getContentType() {
    return contentType;
  }
}

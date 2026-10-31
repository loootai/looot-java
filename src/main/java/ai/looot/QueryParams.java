package ai.looot;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Base for query parameter objects. Unset values are never sent; booleans go on the wire as
 * {@code true} or {@code false}.
 *
 * @param <T> the concrete parameter type, for chaining
 */
public abstract class QueryParams<T extends QueryParams<T>> {
  private final Map<String, String> values = new LinkedHashMap<>();

  /** Sets any query parameter by its wire name, for fields this SDK does not type yet. */
  public T set(String name, Object value) {
    if (value == null) {
      values.remove(name);
    } else {
      values.put(name, value instanceof Boolean ? value.toString().toLowerCase() : value.toString());
    }
    return self();
  }

  @SuppressWarnings("unchecked")
  private T self() {
    return (T) this;
  }

  Map<String, String> toQuery() {
    return new LinkedHashMap<>(values);
  }
}

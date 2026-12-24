package com.library.notification.support;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Builds test messages from the examples published in contracts/events. */
public final class EventContract {

  private static final JsonMapper JSON = JsonMapper.builder().build();

  private EventContract() {}

  public static String message(String topic, Map<String, ?> overrides) throws Exception {
    var schema =
        JSON.readTree(
            Files.readString(Path.of("../../contracts/events/" + topic + ".schema.json")));
    ObjectNode message = (ObjectNode) schema.at("/examples/0").deepCopy();
    overrides.forEach((field, value) -> message.put(field, value.toString()));
    return JSON.writeValueAsString(message);
  }
}

/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.deserialization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.InvalidClassException;
import java.io.Serializable;
import java.util.ArrayList;
import org.dummy.insecure.framework.VulnerableTaskHolder;
import org.junit.jupiter.api.Test;
import org.owasp.webgoat.container.plugins.LessonTest;

class DeserializationFilterTest extends LessonTest {

  /** A class without any behaviour that is deliberately absent from the allow-list. */
  private record NotAllowed(String name) implements Serializable {}

  @Test
  void classOutsideAllowListIsRejected() throws Exception {
    String token = SerializationHelper.toString(new NotAllowed("harmless"));

    assertThatThrownBy(() -> SerializationHelper.fromString(token))
        .isInstanceOf(InvalidClassException.class)
        .hasMessageContaining("REJECTED");
  }

  @Test
  void ordinaryJdkCollectionIsRejectedToo() throws Exception {
    String token = SerializationHelper.toString(new ArrayList<String>());

    assertThatThrownBy(() -> SerializationHelper.fromString(token))
        .isInstanceOf(InvalidClassException.class);
  }

  @Test
  void allowedTypesAreStillRestored() throws Exception {
    var task = new VulnerableTaskHolder("report", "nothing to run");

    assertThat(SerializationHelper.fromString(SerializationHelper.toString(task)))
        .isInstanceOf(VulnerableTaskHolder.class)
        .hasToString(task.toString());
    assertThat(SerializationHelper.fromString(SerializationHelper.toString("text")))
        .isEqualTo("text");
  }

  @Test
  void endpointRejectsClassOutsideAllowList() throws Exception {
    String token = SerializationHelper.toString(new NotAllowed("harmless"));

    mockMvc
        .perform(post("/InsecureDeserialization/task").param("token", token))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath(
                "$.feedback", is(messages.getMessage("insecure-deserialization.invalidversion"))))
        .andExpect(jsonPath("$.lessonCompleted", is(false)));
  }
}

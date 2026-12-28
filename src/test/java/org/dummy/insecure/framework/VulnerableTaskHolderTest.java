/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.dummy.insecure.framework;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.owasp.webgoat.lessons.deserialization.SerializationHelper;

class VulnerableTaskHolderTest {

  /** "sleep 5" is harmless; if deserialization ran it, reading would take about five seconds. */
  @Test
  void deserializationDoesNotRunTheStoredTask() throws Exception {
    var task = new VulnerableTaskHolder("wait", "sleep 5");
    String token = SerializationHelper.toString(task);

    Object restored =
        assertTimeout(Duration.ofSeconds(3), () -> SerializationHelper.fromString(token));

    assertThat(restored).hasToString(task.toString());
  }
}

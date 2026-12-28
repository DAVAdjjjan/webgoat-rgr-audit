/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.challenges.challenge2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChainedXmlServiceSecurityTest {

  private static final URI IMPORT_URI =
      URI.create("http://localhost:8080/WebGoat/northstar/import");

  private final ChainedXmlService xmlService = new ChainedXmlService(null);

  @ParameterizedTest
  @ValueSource(
      strings = {
        "<!DOCTYPE feed><feed>news</feed>",
        "<!DOCTYPE feed [<!ENTITY greeting \"hello\">]><feed>&greeting;</feed>"
      })
  void documentWithAnyDoctypeIsRejected(String xml) {
    assertThatThrownBy(() -> xmlService.parse(xml, new Challenge2State(), IMPORT_URI))
        .isInstanceOf(IllegalArgumentException.class)
        .hasStackTraceContaining("DOCTYPE");
  }

  @Test
  void ordinaryFeedIsStillParsed() {
    String xml = "<feed><story>Cats &amp; goats</story></feed>";

    assertThat(xmlService.parse(xml, new Challenge2State(), IMPORT_URI)).isEqualTo("Cats & goats");
  }
}

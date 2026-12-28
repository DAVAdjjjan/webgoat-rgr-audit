/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.xxe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CommentsCacheSecurityTest {

  private final CommentsCache cache = new CommentsCache();

  @ParameterizedTest
  @ValueSource(
      strings = {
        "<!DOCTYPE comment><comment><text>hello</text></comment>",
        "<!DOCTYPE comment [<!ENTITY greeting \"hello\">]>"
            + "<comment><text>&greeting;</text></comment>"
      })
  void documentWithAnyDoctypeIsRejected(String xml) {
    assertThatThrownBy(() -> cache.parseXml(xml)).hasStackTraceContaining("DTD");
  }

  @Test
  void ordinaryCommentIsStillParsed() throws Exception {
    var comment = cache.parseXml("<comment><text>cats &amp; goats</text></comment>");

    assertThat(comment.getText()).isEqualTo("cats & goats");
  }
}

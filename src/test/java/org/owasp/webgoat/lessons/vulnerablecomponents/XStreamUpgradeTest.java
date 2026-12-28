/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.vulnerablecomponents;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.ForbiddenClassException;
import java.lang.module.ModuleDescriptor.Version;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class XStreamUpgradeTest {

  /** A class without any behaviour, known only to this test. */
  static class NotAllowed {}

  @Test
  void libraryIsAtLeastTheFixedRelease() {
    // compared as versions: as plain strings "1.4.5" would sort after "1.4.21"
    Version actual = Version.parse(XStream.class.getPackage().getImplementationVersion());

    assertThat(actual).isGreaterThanOrEqualTo(Version.parse("1.4.21"));
  }

  @Test
  void unknownClassIsRejected() {
    String xml = "<" + NotAllowed.class.getName().replace("$", "_-") + "/>";

    assertThatThrownBy(() -> VulnerableComponentsLesson.contactParser().fromXML(xml))
        .isInstanceOf(ForbiddenClassException.class);
  }

  /** Harmless values that XStream permits by default but a contact never needs at the top level. */
  @ParameterizedTest
  @ValueSource(strings = {"<list/>", "<map/>", "<string>text</string>", "<null/>"})
  void defaultTypesOutsideAllowListAreRejected(String xml) {
    assertThatThrownBy(() -> VulnerableComponentsLesson.contactParser().fromXML(xml))
        .isInstanceOf(ForbiddenClassException.class);
  }

  @Test
  void ordinaryContactIsStillParsed() {
    Object contact =
        VulnerableComponentsLesson.contactParser()
            .fromXML("<contact><id>1</id><firstName>Ada</firstName></contact>");

    assertThat(contact)
        .isInstanceOfSatisfying(
            ContactImpl.class,
            c -> {
              assertThat(c.getId()).isEqualTo(1);
              assertThat(c.getFirstName()).isEqualTo("Ada");
            });
  }
}

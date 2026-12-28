/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.challenges.challenge2;

import java.io.StringReader;
import java.net.URI;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

@Service
public class ChainedXmlService {

  private static final int MAX_XML_LENGTH = 4096;

  /** The fetch service is not used by the parser: a feed can no longer pull in external content. */
  public ChainedXmlService(ChainedFetchService fetchService) {}

  String parse(String xml, Challenge2State state, URI importUri) {
    if (xml == null || xml.length() > MAX_XML_LENGTH) {
      throw new IllegalArgumentException("XML must be at most 4096 characters");
    }
    try {
      Document document = newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
      if (!"feed".equals(document.getDocumentElement().getTagName())) {
        throw new IllegalArgumentException("Expected a feed document");
      }
      return document.getDocumentElement().getTextContent().strip();
    } catch (Exception e) {
      throw new IllegalArgumentException("XML could not be processed within this lesson", e);
    }
  }

  private DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    // A feed never needs a DTD: without one there are no custom or external entities (CWE-611)
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setXIncludeAware(false);
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
    return factory.newDocumentBuilder();
  }
}

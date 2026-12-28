/*
 * SPDX-FileCopyrightText: Copyright © 2019 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.deserialization;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Base64;

public class SerializationHelper {

  private static final char[] hexArray = "0123456789ABCDEF".toCharArray();

  /**
   * Only the task holder, its timestamp and the JDK proxy that serializes the timestamp may be
   * created; limits bound the size of the object graph. Strings are not subject to class filtering
   * (CWE-502).
   */
  private static final ObjectInputFilter ALLOW_LIST =
      ObjectInputFilter.Config.createFilter(
          "maxdepth=3;maxrefs=16;maxbytes=4096;maxarray=64;"
              + "org.dummy.insecure.framework.VulnerableTaskHolder;"
              + "java.time.Ser;java.time.LocalDateTime;!*");

  public static Object fromString(String s) throws IOException, ClassNotFoundException {
    try (ObjectInputStream ois = filteredStream(Base64.getDecoder().decode(s))) {
      return ois.readObject();
    }
  }

  static ObjectInputStream filteredStream(byte[] data) throws IOException {
    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data));
    ois.setObjectInputFilter(ALLOW_LIST);
    return ois;
  }

  public static String toString(Serializable o) throws IOException {

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    ObjectOutputStream oos = new ObjectOutputStream(baos);
    oos.writeObject(o);
    oos.close();
    return Base64.getEncoder().encodeToString(baos.toByteArray());
  }

  public static String show() throws IOException {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    DataOutputStream dos = new DataOutputStream(baos);
    dos.writeLong(-8699352886133051976L);
    dos.close();
    byte[] longBytes = baos.toByteArray();
    return bytesToHex(longBytes);
  }

  public static String bytesToHex(byte[] bytes) {
    char[] hexChars = new char[bytes.length * 2];
    for (int j = 0; j < bytes.length; j++) {
      int v = bytes[j] & 0xFF;
      hexChars[j * 2] = hexArray[v >>> 4];
      hexChars[j * 2 + 1] = hexArray[v & 0x0F];
    }
    return new String(hexChars);
  }
}

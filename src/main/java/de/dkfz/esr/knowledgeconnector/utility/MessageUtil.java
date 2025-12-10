package de.dkfz.esr.knowledgeconnector.utility;

/*-
 * #%L
 * DIS Knowledge Connector
 * %%
 * Copyright (C) 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * %%
 * SPDX-FileCopyrightText: 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * SPDX-License-Identifier: MIT License
 *
 * For more Details see LICENSE.txt
 * #L%
 */

import org.primefaces.PrimeFaces;

public class MessageUtil {

  private MessageUtil() {
  }

  public static MessageUtil get() {
    return MessageUtilSingleton.INSTANCE;
  }

  private static class MessageUtilSingleton {

    private static final MessageUtil INSTANCE = new MessageUtil();
  }

  public void addInfoMessage(String detail) {
    PrimeFaces.current().executeScript(
        "PF('saveGrowl').renderMessage({'summary':'Information','detail':'" + detail
            + "','severity':'info'})");
  }

  public void addErrorMessage(String detail) {
    PrimeFaces.current().executeScript(
        "PF('errorGrowl').renderMessage({'summary':'Error','detail':'" + detail
            + "','severity':'error'})");
  }

}

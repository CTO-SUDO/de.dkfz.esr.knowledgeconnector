package de.dkfz.esr.knowledgeconnector.bean;

/*-
 * #%L
 * Knowledge Connector
 * %%
 * Copyright (C) 2022 - 2023 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * %%
 * SPDX-FileCopyrightText: 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * SPDX-License-Identifier: MIT License
 *
 * For more Details see LICENSE.txt
 * #L%
 */

import java.io.Serializable;
import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

@Named
@RequestScoped
public class UtilityBean implements Serializable {

  private static final long serialVersionUID = 1L;

  public String shortString(String text, int length) {
    if (text != null && text.length() > length) {
      return text.substring(0, length) + "...";
    } else {
      return text;
    }
  }

}

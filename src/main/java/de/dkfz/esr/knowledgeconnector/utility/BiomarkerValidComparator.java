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

import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import java.util.Comparator;

public class BiomarkerValidComparator implements Comparator<BiomarkerData> {

  @Override
  public int compare(BiomarkerData o1, BiomarkerData o2) {
    if (o1.getValidated() == null && o2.getValidated() == null) {
      return 0;
    } else if (o1.getValidated() != null && o2.getValidated() == null) {
      return 1;
    } else if (o1.getValidated() == null && o2.getValidated() != null) {
      return -1;
    } else {
      return o1.getValidated().compareTo(o2.getValidated());
    }
  }
}

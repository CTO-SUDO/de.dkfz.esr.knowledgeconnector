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

import de.dkfz.esr.kc_dto.expressionbuilder.DrugTuple;
import java.util.Comparator;

public class DrugTupleComparator implements Comparator<DrugTuple> {

  @Override
  public int compare(DrugTuple o1, DrugTuple o2) {
    try {
      if (o1.getX() != null && o1.getX().getDrug() != null && !o1.getX().getDrug().isEmpty() && (
          o2.getX() == null || o2.getX().getDrug() == null || o2.getX().getDrug().isEmpty())) {
        return -1;
      } else if (o2.getX() != null && o2.getX().getDrug() != null && !o2.getX().getDrug().isEmpty()
          && (o1.getX() == null || o1.getX().getDrug() == null || o1.getX().getDrug().isEmpty())) {
        return 1;
      } else if (o1.getX() != null && o1.getX().getDrug() != null && !o1.getX().getDrug().isEmpty()
          && o2.getX() != null && o2.getX().getDrug() != null && !o2.getX().getDrug().isEmpty()) {
        if (o1.getX() != null && o2.getX() != null && o1.getX().getDrug() != null
            && o2.getX().getDrug() != null && o1.getX().getDrug().equals(o2.getX().getDrug())) {
          return o1.getX().compareTo(o2.getX());
        } else if (o1.getY() != null && o2.getY() != null && o1.getY().getDrug() != null
            && o2.getY().getDrug() != null && o1.getY().getDrug().equals(o2.getY().getDrug())) {
          return o1.getY().compareTo(o2.getY());
        }
      }
      return o1.getName().compareTo(o2.getName());
    } catch (NullPointerException e) {
      return 0;
    }
  }
}

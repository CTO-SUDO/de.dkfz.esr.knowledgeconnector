package de.dkfz.esr.knowledgeconnector.controller;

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

import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.knowledgeconnector.caller.ClinicalDataCaller;
import de.dkfz.esr.knowledgeconnector.caller.MTBCaller;
import java.io.Serializable;
import java.util.List;

public class SidebarController implements Serializable {

  private final ClinicalDataCaller clinicalDataCaller = new ClinicalDataCaller();
  private final MTBCaller mtbCaller = new MTBCaller();

  public Patient getPatient(String pid) {
    return clinicalDataCaller.getPatient(pid);
  }

  public List<Tumorboard> getTumorboardsByPatient(String pid) {
    return mtbCaller.getTumorboardsByPatient(pid);
  }

}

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

import de.dkfz.esr.kc_dto.tumorboard.TB_Participants;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboards;
import de.dkfz.esr.knowledgeconnector.caller.MTBCaller;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.Serializable;
import java.util.UUID;

public class TumorboardController implements Serializable {

  private final MTBCaller mtbCaller = new MTBCaller();

  public Tumorboard getSpecificTumorboard(UUID tumorboard_id) throws ESRException {
    return mtbCaller.getSpecificTumorboard(tumorboard_id);
  }

  public Tumorboards getAllTumorboards()
      throws ESRException {
    return mtbCaller.getAllTumorboards();
  }

  public TB_Participants getAllParticipants()
      throws ESRException {
    return mtbCaller.getAllParticipants();
  }
}

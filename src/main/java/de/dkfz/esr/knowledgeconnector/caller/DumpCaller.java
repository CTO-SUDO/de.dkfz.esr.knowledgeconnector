package de.dkfz.esr.knowledgeconnector.caller;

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

import com.google.gson.reflect.TypeToken;
import de.dkfz.esr.kc_dto.kc_pool.DumpOverviewList;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import java.lang.reflect.Type;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DumpCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(DumpCaller.class);


  public DumpOverviewList getDumpOverview() throws ESRException {
    return sendDumpOverviewRequest();
  }

  private DumpOverviewList sendDumpOverviewRequest()
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponseGET(
          kcConfig.getLinks().getDumpWorker().getUrl() + "/api/overview",
          kcConfig.getLinks().getDumpWorker().getUse_proxy() ? kcConfig.getProxy() : null);

      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error calling '{}/api/overview' with error code:{}.",
            kcConfig.getLinks().getDumpWorker().getUrl(), response.getStatus());
        throw new ESRException(
            "Error calling '" + kcConfig.getLinks().getDumpWorker().getUrl() + "/api/overview'"
                + " with error code:" + response.getStatus() + ".");
      } else {
        Type type = new TypeToken<DumpOverviewList>() {
        }.getType();
        return gson.fromJson(response.readEntity(String.class), type);
      }
    } catch (Exception e) {
      logger.error("ERROR: Error calling '{}/api/overview'.",
          kcConfig.getLinks().getDumpWorker().getUrl(), e);
      throw new ESRException("Error while calling dump worker", e);
    }
  }
}

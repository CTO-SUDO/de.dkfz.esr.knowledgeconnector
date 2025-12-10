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
import de.dkfz.esr.kc_dto.kc_pool.Presentation;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import javax.inject.Named;
import javax.ws.rs.core.Response;

@Named
public class PresentationCaller extends ACaller {

  public Presentation getPresentation(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/presentation/get/presentation",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<Presentation>>() {
      }.getType();
      TransmissionResponse<Presentation> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public void savePresentation(Presentation presentation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Presentation> request = new TransmissionRequest<>();
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(presentation);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/presentation/save/presentation",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

}

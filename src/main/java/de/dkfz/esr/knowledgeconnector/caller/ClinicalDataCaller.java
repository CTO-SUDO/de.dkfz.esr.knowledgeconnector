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
import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Named;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
public class ClinicalDataCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(ClinicalDataCaller.class);

  public List<String> getPids() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/clinical/get/pids",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      return new ArrayList<>();
    }
  }

  public List<Patient> getPatientOverview() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/clinical/get/patients",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Patient>>>() {
      }.getType();
      TransmissionResponse<List<Patient>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      return new ArrayList<>();
    }
  }

  public List<Patient> getPatients()
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/clinical/get/patients",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Patient>>>() {
      }.getType();
      TransmissionResponse<List<Patient>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      throw new ESRException("Error getting pids.", e);
    }
  }

  public Patient getPatient(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/clinical/get/patient",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<Patient>>() {
      }.getType();
      TransmissionResponse<Patient> tr = gson.fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }
}

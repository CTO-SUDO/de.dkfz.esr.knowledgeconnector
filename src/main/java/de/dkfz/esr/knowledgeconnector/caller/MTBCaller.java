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

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.dkfz.esr.json_library.GsonHelper;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participant;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participants;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.kc_dto.tumorboard.TumorboardRequest;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboards;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MTBCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(ClinicalDataCaller.class);

  public List<Tumorboard> getTumorboardsByPatient(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/get/mtbs_from_patient",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      } else {
        Type type = new TypeToken<TransmissionResponse<Tumorboards>>() {
        }.getType();
        TransmissionResponse<Tumorboards> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse().getTumorboards();
      }
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public Tumorboards getAllTumorboards()
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/get/alltumorboards",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      } else {
        Gson gson = GsonHelper.get().getNewGson();
        Type type = new TypeToken<TransmissionResponse<Tumorboards>>() {
        }.getType();
        TransmissionResponse<Tumorboards> tr = gson
            .fromJson(response.readEntity(String.class), type);
        Tumorboards tumorboardsResponse;
        if (tr != null) {
          tumorboardsResponse = tr.getResponse();
        } else {
          tumorboardsResponse = null;
        }
        return tumorboardsResponse;
      }
    } catch (Exception e) {
      logger.error("Error getting all tumor boards.", e);
      throw new ESRException("Error getting all tumor boards.", e);
    }
  }

  public Tumorboard getSpecificTumorboard(UUID tumorboard_id)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<TumorboardRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new TumorboardRequest(tumorboard_id));
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/get/specifictumorboard",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      } else {
        Gson gson = GsonHelper.get().getNewGson();
        Type type = new TypeToken<TransmissionResponse<Tumorboard
            >>() {
        }.getType();
        TransmissionResponse<Tumorboard> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      }
    } catch (Exception e) {
      logger.error("Error getting specific tumor board.", e);
      throw new ESRException("Error getting specific tumor board.", e);
    }
  }

  public void deleteTumorboard(Tumorboard tumorboard)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Tumorboard> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(tumorboard);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/delete/tumorboard",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      logger.error("Error getting specific tumor board.", e);
      throw new ESRException("Error getting specific tumor board.", e);
    }
  }

  public List<TB_Participant> getAllParticipantsWithMTBs()
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/get/allparticipants_with_mtb",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      } else {
        Gson gson = GsonHelper.get().getNewGson();
        Type type = new TypeToken<TransmissionResponse<List<TB_Participant>>>() {
        }.getType();
        TransmissionResponse<List<TB_Participant>> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      }
    } catch (Exception e) {
      logger.error("Error getting participants.", e);
      throw new ESRException("Error getting participants.", e);
    }
  }

  public TB_Participants getAllParticipants()
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/get/allparticipants",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      } else {
        Gson gson = GsonHelper.get().getNewGson();
        Type type = new TypeToken<TransmissionResponse<TB_Participants>>() {
        }.getType();
        TransmissionResponse<TB_Participants> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      }
    } catch (Exception e) {
      logger.error("Error getting participants.", e);
      throw new ESRException("Error getting participants.", e);
    }
  }

  public void saveTumorboard(Tumorboard tumorboard) throws ESRException {
    if (tumorboard == null) {
      throw new ESRException("Can not save empty tumorboard.");
    }
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Tumorboard> request = new TransmissionRequest<>();
    request.setTransmissionId(transmissionId);
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setRequest(tumorboard);
    try {
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/save/tumorboard",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while saving tumorboard.", e);
    }
  }

  public void saveNewParticipant(TB_Participant participant) throws ESRException {
    if (participant == null) {
      throw new ESRException("Can not save empty participant.");
    }
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<TB_Participant> request = new TransmissionRequest<>();
    request.setTransmissionId(transmissionId);
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setRequest(participant);
    try {
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/save/new_participant",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while saving participant.", e);
    }
  }

  public void saveEditedParticipant(TB_Participant participant) throws ESRException {
    if (participant == null) {
      throw new ESRException("Can not save empty participant.");
    }
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<TB_Participant> request = new TransmissionRequest<>();
    request.setTransmissionId(transmissionId);
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setRequest(participant);
    try {
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/mtb/save/edit_participant",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while saving participant.", e);
    }
  }
}

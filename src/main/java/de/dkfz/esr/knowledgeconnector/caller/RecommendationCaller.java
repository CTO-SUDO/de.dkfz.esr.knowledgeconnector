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
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerDataHistory;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerRecommendationShort;
import de.dkfz.esr.kc_dto.kc_pool.Recommendation;
import de.dkfz.esr.kc_dto.kc_pool.RecommendationTrial;
import de.dkfz.esr.kc_dto.kc_pool.RecommendationWithEvidences;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.core.Response;

public class RecommendationCaller extends ACaller {

  public List<BiomarkerData> getBiomarker(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/recommendation/get/biomarker_data",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<BiomarkerData>>>() {
      }.getType();
      TransmissionResponse<List<BiomarkerData>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<BiomarkerDataHistory> getBiomarkerHistory(UUID biomarker_id) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<UUID> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker_id);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/recommendation/get/biomarker_data_history",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<BiomarkerDataHistory>>>() {
      }.getType();
      TransmissionResponse<List<BiomarkerDataHistory>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public void saveNewBiomarker(BiomarkerData biomarker) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerData> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarker);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/recommendation/save/biomarker_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveChangeBiomarker(BiomarkerData biomarker) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerData> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarker);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/change/biomarker_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveValidateBiomarker(BiomarkerData biomarker) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerData> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarker);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/validate/biomarker_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteBiomarker(BiomarkerData biomarker) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerData> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarker);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/delete/biomarker_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveRecommendation(Recommendation recommendation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Recommendation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(recommendation);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/save/recommendation_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveRecommendationShort(Recommendation recommendation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Recommendation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(recommendation);

    getResponsePOST(request.toJSON(), kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/save/recommendation_data_short",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveBiomarkerRecommendation(BiomarkerRecommendationShort biomarkerRecommendationShort)
      throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerRecommendationShort> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarkerRecommendationShort);

    getResponsePOST(request.toJSON(), kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/save/biomarker_recommendation_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteBiomarkerRecommendation(
      BiomarkerRecommendationShort biomarkerRecommendationShort)
      throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<BiomarkerRecommendationShort> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(biomarkerRecommendationShort);

    getResponsePOST(request.toJSON(), kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/delete/biomarker_recommendation_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteRecommendation(UUID recommendation_id) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<UUID> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(recommendation_id);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/delete/recommendation_data",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public List<Recommendation> getRecommendations(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/recommendation/get/recommendations",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Recommendation>>>() {
      }.getType();
      TransmissionResponse<List<Recommendation>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<BiomarkerRecommendationShort> getBiomarkerRecommendationsShort(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/recommendation/get/biomarker_recommendations_short",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<BiomarkerRecommendationShort>>>() {
      }.getType();
      TransmissionResponse<List<BiomarkerRecommendationShort>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<RecommendationTrial> getAllTrials() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/recommendation/get/all_trials",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<RecommendationTrial>>>() {
      }.getType();
      TransmissionResponse<List<RecommendationTrial>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      if (tr.getResponse() == null) {
        return new ArrayList<>();
      }
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<RecommendationWithEvidences> getRecommendationsWithEvidences(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/recommendation/get/recommendations_with_evidences",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<RecommendationWithEvidences>>>() {
      }.getType();
      TransmissionResponse<List<RecommendationWithEvidences>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public void saveRecommendationWithEvidences(RecommendationWithEvidences recommendation)
      throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<RecommendationWithEvidences> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(recommendation);

    getResponsePOST(request.toJSON(), kcConfig.getLinks().getPoolWorker().getUrl()
            + "/api/recommendation/save/recommendation_with_evidences",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

}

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
import de.dkfz.esr.kc_dto.kc_pool.CnvPlots;
import de.dkfz.esr.kc_dto.kc_pool.IBMs;
import de.dkfz.esr.kc_dto.kc_pool.MethylationClassifier;
import de.dkfz.esr.kc_dto.kc_pool.MethylationClassifierRequest;
import de.dkfz.esr.kc_dto.kc_pool.MutSig;
import de.dkfz.esr.kc_dto.kc_pool.MutSigPlots;
import de.dkfz.esr.kc_dto.kc_pool.MutSigRequest;
import de.dkfz.esr.kc_dto.kc_rest.KC_Request;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Named;
import javax.ws.rs.core.Response;

@Named
public class IBMCaller extends ACaller {

  public List<IBMs> getIBMs(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/ibms",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<IBMs>>>() {
      }.getType();
      TransmissionResponse<List<IBMs>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<MethylationClassifier> getPancancerMethylationScores(String sample_id) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(sample_id);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/ibm/get/pancancer_methylation_scores",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<MethylationClassifier>>>() {
      }.getType();
      TransmissionResponse<List<MethylationClassifier>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<MethylationClassifier> getMethylationScores(String pid, String sample_id,
      String pipeline, String version) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<MethylationClassifierRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new MethylationClassifierRequest(pid, sample_id, pipeline, version));

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/methylation_scores",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<MethylationClassifier>>>() {
      }.getType();
      TransmissionResponse<List<MethylationClassifier>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<MutSig> getMutSigs(String pid, String sample_id, String signature) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<MutSigRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new MutSigRequest(pid, sample_id, signature));

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/mut_sigs",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<MutSig>>>() {
      }.getType();
      TransmissionResponse<List<MutSig>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<CnvPlots> getCnvPlots(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<KC_Request> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new KC_Request(pid, null, null, null, null,
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/cnv_plots",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<CnvPlots>>>() {
      }.getType();
      TransmissionResponse<List<CnvPlots>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public MutSigPlots getMutSigPlots(String pid, String sampleID) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<KC_Request> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new KC_Request(pid, null, null, null, sampleID,
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/mut_sig_plots",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<MutSigPlots>>() {
      }.getType();
      TransmissionResponse<MutSigPlots> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public List<String> getRNAQualityWarnings() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/rna_quality_warnings",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public List<String> getMSIWarnings() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/msi_warnings",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public List<String> getHRDLSTTAIWarnings() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/hrs_lst_tai_warnings",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public List<String> getPurityPloidyWarnings() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest("");

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/get/purity_ploidy_warnings",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public void saveSelectedIbmEntries(IBMs ibmEntries) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<IBMs> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(ibmEntries);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/ibm/save/ibm_entries",
        kcConfig.getProxy());
  }
}

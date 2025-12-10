package de.dkfz.esr.knowledgeconnector.caller;

/*-
 * #%L
 * Knowledge Connector
 * %%
 * Copyright (C) 2022 - 2023 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * %%
 * SPDX-FileCopyrightText: 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * SPDX-License-Identifier: MIT License
 *
 * For more Details see LICENSE.txt
 * #L%
 */

import com.google.gson.reflect.TypeToken;
import de.dkfz.esr.kc_dto.biomarker.Biomarker;
import de.dkfz.esr.kc_dto.biomarker.PharmacogenomicResult;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.List;
import javax.inject.Named;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
public class BiomarkerCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(BiomarkerCaller.class);

  public Biomarker loadBiomarkerDetails(Biomarker biomarker)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/details",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<Biomarker>>() {
      }.getType();
      TransmissionResponse<Biomarker> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting biomarker data.", e);
      throw new ESRException("Error getting biomarker data.", e);
    }
  }

  public void saveBiomarker(Biomarker biomarker)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);
      getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/save/edited",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
    } catch (Exception e) {
      logger.error("Error getting biomarker data.", e);
      throw new ESRException("Error getting biomarker data.", e);
    }
  }

  public Biomarker loadBiomarkerHistory(Biomarker biomarker)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/history",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<Biomarker>>() {
      }.getType();
      TransmissionResponse<Biomarker> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting biomarker data.", e);
      throw new ESRException("Error getting biomarker data.", e);
    }
  }

  public Biomarker loadBiomarkerComments(Biomarker biomarker)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/comments",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<Biomarker>>() {
      }.getType();
      TransmissionResponse<Biomarker> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting biomarker data.", e);
      throw new ESRException("Error getting biomarker data.", e);
    }
  }

  public List<Biomarker> getOBM(String pid)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/obm",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Biomarker>>>() {
      }.getType();
      TransmissionResponse<List<Biomarker>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      throw new ESRException("Error getting pids.", e);
    }
  }

  public List<Biomarker> getIBM(String pid)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/ibm",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Biomarker>>>() {
      }.getType();
      TransmissionResponse<List<Biomarker>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      throw new ESRException("Error getting pids.", e);
    }
  }

  public List<Biomarker> getMBM(String pid)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/mbm",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Biomarker>>>() {
      }.getType();
      TransmissionResponse<List<Biomarker>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pids.", e);
      throw new ESRException("Error getting pids.", e);
    }
  }

  public List<Biomarker> getPGBM(String pid)
      throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/get/pharmacogenomic",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Biomarker>>>() {
      }.getType();
      TransmissionResponse<List<Biomarker>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      logger.error("Error getting pharmacogenomic data for pid " + pid + ".", e);
      throw new ESRException("Error getting pharmacogenomic data for pid " + pid + ".", e);
    }
  }

  public void changeBiomarkerSelect(Biomarker biomarker) throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/save/selected",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (response.getStatus() != 202) {
        throw new ESRException(
            "Error saving selected biomarker. Backend returned " + response.getStatus());
      }
    } catch (Exception e) {
      logger.error("Error saving selected biomarker.", e);
      throw new ESRException("Error saving selected biomarker.", e);
    }
  }

  public void saveValidateBiomarker(Biomarker biomarker) throws ESRException {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<Biomarker> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(biomarker);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/biomarker/save/validated",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (response.getStatus() != 202) {
        throw new ESRException(
            "Error saving validated biomarker. Backend returned " + response.getStatus());
      }
    } catch (Exception e) {
      logger.error("Error saving validated biomarker.", e);
      throw new ESRException("Error saving validated biomarker.", e);
    }
  }

  public PharmacogenomicResult enrichPharmacogenomicFromKDB(PharmacogenomicResult result)
      throws ESRException {
    try {
      if (result != null) {
        String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
        TransmissionRequest<PharmacogenomicResult> request = new TransmissionRequest<>();
        request.setApiKey(kcConfig.getBase().getApiKey());
        request.setTransmissionId(transmissionId);
        request.setRequest(result);

        Response response = getResponsePOST(request.toJSON(),
            kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/enrich_pharmacogenomic",
            kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
        Type type = new TypeToken<TransmissionResponse<PharmacogenomicResult>>() {
        }.getType();
        TransmissionResponse<PharmacogenomicResult> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      } else {
        return null;
      }
    } catch (Exception e) {
      logger.error("Error enrich pharmacogenomic from BoCKBase.", e);
      throw new ESRException("Error enrich pharmacogenomic from BoCKBase.", e);
    }
  }

  public WDB_PharmacogenomicRecommendation savePharmacogenomicInBoCKbase(
      WDB_PharmacogenomicRecommendation recommendation) throws ESRException {
    try {
      if (recommendation != null) {
        String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
        TransmissionRequest<WDB_PharmacogenomicRecommendation> request = new TransmissionRequest<>();
        request.setApiKey(kcConfig.getBase().getApiKey());
        request.setTransmissionId(transmissionId);
        request.setRequest(recommendation);

        Response response = getResponsePOST(request.toJSON(),
            kcConfig.getLinks().getKdbWorker().getUrl() + "/api/save/pharmacogenomic",
            kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
        Type type = new TypeToken<TransmissionResponse<WDB_PharmacogenomicRecommendation>>() {
        }.getType();
        TransmissionResponse<WDB_PharmacogenomicRecommendation> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      } else {
        return null;
      }
    } catch (Exception e) {
      logger.error("Error saving pharmacogenomic in BoCKBase.", e);
      throw new ESRException("Error saving pharmacogenomic in BoCKBase.", e);
    }
  }

}

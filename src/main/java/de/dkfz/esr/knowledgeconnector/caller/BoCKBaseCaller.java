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
import de.dkfz.esr.kc_dto.expressionbuilder.DrugTuple;
import de.dkfz.esr.kc_dto.kdb.TagType;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoCKBaseCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(BoCKBaseCaller.class);
  public List<String> getPathwaysByGene(String gene) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(gene);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/simple_pathways_by_gene",
          kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      logger.error("ERROR: Unable to request pathways for gene '" + gene + "'.", e);
      return new ArrayList<>();
    }
  }

  public List<String> getGenesByPathways(List<String> pathways) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<List<String>> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pathways);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/simple_genes_by_pathways",
          kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getAllPathways() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/all_pathways",
          kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<TagType> getAllTags() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/all_tags",
          kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<TagType>>>() {
      }.getType();
      TransmissionResponse<List<TagType>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<DrugTuple> getDrugclassDrugs() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/drug_drugclasses",
          kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<DrugTuple>>>() {
      }.getType();
      TransmissionResponse<List<DrugTuple>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }
}

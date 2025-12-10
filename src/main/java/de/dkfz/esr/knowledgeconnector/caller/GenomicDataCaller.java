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
import de.dkfz.esr.kc_dto.enums.GeneSummaryTypeEnum;
import de.dkfz.esr.kc_dto.kc_pool.GeneInSamples;
import de.dkfz.esr.kc_dto.kc_pool.GeneRequest;
import de.dkfz.esr.kc_dto.kc_pool.GeneSummary;
import de.dkfz.esr.kc_dto.kc_pool.GeneSummaryRequest;
import de.dkfz.esr.kc_dto.kc_pool.GenomicData;
import de.dkfz.esr.kc_dto.kc_pool.MBMFile;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import de.dkfz.esr.transmissionlibrary.utility.Tuple;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Named;
import javax.ws.rs.core.Response;

@Named
public class GenomicDataCaller extends ACaller {

  public List<GeneSummary> getGeneSummary(String pid, GeneSummaryTypeEnum gs_type) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<GeneSummaryRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(new GeneSummaryRequest(pid, gs_type));

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/gene_summary",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<GeneSummary>>>() {
      }.getType();
      TransmissionResponse<List<GeneSummary>> tr = gson.fromJson(
          response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getDownloadNames(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/download_names",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson.fromJson(response.readEntity(String.class),
          type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<Tuple<String, String>> getBasketGenes(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/basket_genes",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<Tuple<String, String>>>>() {
      }.getType();
      TransmissionResponse<List<Tuple<String, String>>> tr = gson.fromJson(
          response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public MBMFile getMBMFile(String name) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(name);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/mbm_file",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<MBMFile>>() {
      }.getType();
      TransmissionResponse<MBMFile> tr = gson.fromJson(
          response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return null;
    }
  }

  public List<MBMFile> getMBMFiles(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/mbm_files",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<MBMFile>>>() {
      }.getType();
      TransmissionResponse<List<MBMFile>> tr = gson.fromJson(
          response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<GeneInSamples> getGeneInSamples(String pid) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(pid);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/number_genes",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<GeneInSamples>>>() {
      }.getType();
      TransmissionResponse<List<GeneInSamples>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse() != null ? tr.getResponse() : new ArrayList<>();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<GenomicData> getGenomicData(String pid, String gene) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<GeneRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      GeneRequest geneRequest = new GeneRequest();
      geneRequest.setPid(pid);
      geneRequest.setGene(gene);
      request.setRequest(geneRequest);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/genomic/get/genomic_data",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<GenomicData>>>() {
      }.getType();
      TransmissionResponse<List<GenomicData>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }
}

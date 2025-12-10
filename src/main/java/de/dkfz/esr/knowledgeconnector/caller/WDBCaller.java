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
import de.dkfz.esr.kc_dto.biomarker.PharmacogenomicResult;
import de.dkfz.esr.kc_dto.enums.BiomarkerDataTypeEnum;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceLevel;
import de.dkfz.esr.kc_dto.kc_pool.Transcript;
import de.dkfz.esr.kc_dto.kdb.WDBRequest;
import de.dkfz.esr.kc_dto.kdb.WDB_BiomarkerDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_DrugInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_Effect;
import de.dkfz.esr.kc_dto.kdb.WDB_EffectInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_PathwayDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.core.Response;

public class WDBCaller extends ACaller {

  public List<WDB_PharmacogenomicRecommendation> getPharmacogenomicFromKDB(
      PharmacogenomicResult result) {
    try {
      if (result != null) {
        String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
        TransmissionRequest<PharmacogenomicResult> request = new TransmissionRequest<>();
        request.setApiKey(kcConfig.getBase().getApiKey());
        request.setTransmissionId(transmissionId);
        request.setRequest(result);

        Response response = getResponsePOST(request.toJSON(),
            kcConfig.getLinks().getKdbWorker().getUrl() + "/api/get/pharmacogenomic",
            kcConfig.getLinks().getKdbWorker().getUse_proxy() ? kcConfig.getProxy() : null);
        Type type = new TypeToken<TransmissionResponse<List<WDB_PharmacogenomicRecommendation>>>() {
        }.getType();
        TransmissionResponse<List<WDB_PharmacogenomicRecommendation>> tr = gson
            .fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      } else {
        return null;
      }
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<WDB_BiomarkerDescription> getBiomarkerDescriptions(String biomarker,
      List<BiomarkerDataTypeEnum> biomarkertypes, List<String> tags) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<WDBRequest> request = new TransmissionRequest<>();
      WDBRequest wdbRequest = new WDBRequest();
      wdbRequest.setBiomarker(biomarker);
      wdbRequest.setBiomarker_types(biomarkertypes);
      if (ServerConfig.get().getKnowledgeconnector().getControl_elements().getGeneral()
          .getUse_tags()) {
        wdbRequest.setTags(tags);
      } else {
        wdbRequest.setTags(null);
      }
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(wdbRequest);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/biomarker_descriptions",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<WDB_BiomarkerDescription>>>() {
      }.getType();
      TransmissionResponse<List<WDB_BiomarkerDescription>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public void saveBiomarkerDescription(WDB_BiomarkerDescription geneDescription) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_BiomarkerDescription> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(geneDescription);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/save/biomarker_description",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveDrugInformation(WDB_DrugInformation drugInformation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_DrugInformation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(drugInformation);

    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/save/drug_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void savePathwayInformation(WDB_PathwayDescription pathway) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_PathwayDescription> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(pathway);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/save/pathway_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void saveBeaInformation(WDB_EffectInformation beaInformation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_EffectInformation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(beaInformation);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/save/effect_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteBiomarkerDescription(WDB_BiomarkerDescription geneDescription)
      throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_BiomarkerDescription> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(geneDescription);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/delete/biomarker_description",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteDrugInformation(WDB_DrugInformation drugInformation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_DrugInformation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(drugInformation);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/delete/drug_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deletePathwayInformation(WDB_PathwayDescription pathway) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_PathwayDescription> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(pathway);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/delete/pathway_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public void deleteBeaInformation(WDB_EffectInformation beaInformation) throws Exception {
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<WDB_EffectInformation> request = new TransmissionRequest<>();

    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(beaInformation);
    getResponsePOST(request.toJSON(),
        kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/delete/effect_information",
        kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
  }

  public List<EvidenceLevel> getSimpleEvidenceLevel() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/simple_evidence_level",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<EvidenceLevel>>>() {
      }.getType();
      TransmissionResponse<List<EvidenceLevel>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getBiomarkerDescriptionType() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/wdb/get/biomarker_description_type",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getTargetType() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/target_types",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getPathways() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/pathways",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getGenes() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/genes",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getAlterations() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/alterations",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getDrugInformationEntities() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/wdb/get/drug_information_entities",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getDrugInformationEffectOfDrug() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/wdb/get/drug_information_effect_of_drug",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getDrugInformationEvidencelevel() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/wdb/get/drug_information_evidence_level",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getDrugInformationPrescriptionInformations() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/wdb/get/drug_information_prescription_information",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<WDB_Effect> getSimpleEffect() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/simple_effects",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<WDB_Effect>>>() {
      }.getType();
      TransmissionResponse<List<WDB_Effect>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getReferenceSources() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/reference_sources",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getReferenceTitle() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/reference_title",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<WDB_PathwayDescription> getPathwayDescriptions(String biomarker) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<WDBRequest> request = new TransmissionRequest<>();
      WDBRequest wdbRequest = new WDBRequest();
      wdbRequest.setBiomarker(biomarker);

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(wdbRequest);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/pathway_descriptions",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<WDB_PathwayDescription>>>() {
      }.getType();
      TransmissionResponse<List<WDB_PathwayDescription>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<WDB_EffectInformation> getBea(String biomarker,
      List<String> specificGeneTypes, List<String> tags, List<String> alteration1,
      List<String> alteration2, List<String> fusionPartner,
      List<String> exonicClassification, List<Transcript> canonicalTranscript,
      List<BigDecimal> foldchange, List<BigDecimal> rpkm,
      List<BigDecimal> zscore, List<BigDecimal> cnPloidyRatio,
      List<String> cnvType, List<BiomarkerDataTypeEnum> biomarkertypes) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<WDBRequest> request = new TransmissionRequest<>();
      WDBRequest wdbRequest = new WDBRequest();
      wdbRequest.setBiomarker(biomarker);
      wdbRequest.setAlteration_type(specificGeneTypes);
      wdbRequest.setAlteration1(alteration1);
      wdbRequest.setAlteration2(alteration2);
      wdbRequest.setFusion_partner(fusionPartner);
      wdbRequest.setExonic_classification(exonicClassification);
      wdbRequest.setCanonical_transcript(canonicalTranscript);
      wdbRequest.setFoldchange(foldchange);
      wdbRequest.setZscore(zscore);
      wdbRequest.setCn_ploidy_ratio(cnPloidyRatio);
      wdbRequest.setCnv_type(cnvType);
      wdbRequest.setRpkm(rpkm);
      wdbRequest.setBiomarker_types(biomarkertypes);
      if (ServerConfig.get().getKnowledgeconnector().getControl_elements().getGeneral()
          .getUse_tags()) {
        wdbRequest.setTags(tags);
      } else {
        wdbRequest.setTags(null);
      }

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(wdbRequest);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/effects",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<WDB_EffectInformation>>>() {
      }.getType();
      TransmissionResponse<List<WDB_EffectInformation>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getBeaEffects() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/bea_effects",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<String> getEffectTypes() {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<String> request = new TransmissionRequest<>();

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/effect_types",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<String>>>() {
      }.getType();
      TransmissionResponse<List<String>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  public List<WDB_DrugInformation> getDrugInformation(String biomarker, List<String> geneType,
      List<String> tags,
      List<String> alteration1,
      List<String> alteration2, List<String> fusionPartner,
      List<BiomarkerDataTypeEnum> biomarkertypes) {
    try {
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<WDBRequest> request = new TransmissionRequest<>();
      WDBRequest wdbRequest = new WDBRequest();
      wdbRequest.setBiomarker(biomarker);
      wdbRequest.setAlteration_type(geneType);
      wdbRequest.setAlteration1(alteration1);
      wdbRequest.setAlteration2(alteration2);
      wdbRequest.setFusion_partner(fusionPartner);
      wdbRequest.setBiomarker_types(biomarkertypes);
      if (ServerConfig.get().getKnowledgeconnector().getControl_elements().getGeneral()
          .getUse_tags()) {
        wdbRequest.setTags(tags);
      } else {
        wdbRequest.setTags(null);
      }

      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(wdbRequest);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/wdb/get/drugs",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Type type = new TypeToken<TransmissionResponse<List<WDB_DrugInformation>>>() {
      }.getType();
      TransmissionResponse<List<WDB_DrugInformation>> tr = gson
          .fromJson(response.readEntity(String.class), type);

      return tr.getResponse();
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }
}

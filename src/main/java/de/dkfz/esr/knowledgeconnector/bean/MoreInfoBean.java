package de.dkfz.esr.knowledgeconnector.bean;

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

import de.dkfz.esr.kc_dto.biomarker.Biomarker;
import de.dkfz.esr.kc_dto.enums.BiomarkerDataTypeEnum;
import de.dkfz.esr.kc_dto.enums.DrugTypeEnum;
import de.dkfz.esr.kc_dto.enums.WDBStateEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugExpressionLevel1;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceLevel;
import de.dkfz.esr.kc_dto.kc_pool.GenomicData;
import de.dkfz.esr.kc_dto.kc_pool.Transcript;
import de.dkfz.esr.kc_dto.kdb.WDB_BiomarkerDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_Drug;
import de.dkfz.esr.kc_dto.kdb.WDB_DrugInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_Effect;
import de.dkfz.esr.kc_dto.kdb.WDB_EffectInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_PathwayDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.kc_dto.kdb.WDB_Reference;
import de.dkfz.esr.knowledgeconnector.caller.BoCKBaseCaller;
import de.dkfz.esr.knowledgeconnector.caller.WDBCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.controller.MoreInfoController;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.component.datatable.DataTable;
import org.primefaces.component.tabview.TabView;
import org.primefaces.event.TabChangeEvent;

@Named
@SessionScoped
public class MoreInfoBean implements Serializable {

  private final WDBCaller wdbCaller;
  private MoreInfoController moreInfoController;

  private List<WDB_BiomarkerDescription> biomarkerDescriptions;
  private List<WDB_PathwayDescription> pathways;
  private List<WDB_EffectInformation> beas;
  private List<WDB_DrugInformation> drugInformations;
  private List<WDB_PharmacogenomicRecommendation> pharmacogenomics;
  private List<EvidenceLevel> pharmacogenomic_evidence_level;
  private WDB_PharmacogenomicRecommendation selectedPharmacogenomicRecommendation;

  private Map<String, List<String>> pathwaysForGenes;

  public Map<String, List<String>> getPathwaysForGenes() {
    return pathwaysForGenes;
  }

  public void setPathwaysForGenes(
      Map<String, List<String>> pathwaysForGenes) {
    this.pathwaysForGenes = pathwaysForGenes;
  }

  private List<String> all_pathways;
  private List<BigDecimal> foldchange;
  private List<BigDecimal> rpkm;
  private List<BigDecimal> zscore;
  private List<BigDecimal> cnPloidyRatio;

  private String info;
  private String biomarker;
  private List<String> allGeneTypes;
  private List<String> specificGeneTypes;
  private List<String> alteration1;
  private List<String> alteration2;
  private List<String> fusionPartner;
  private List<String> exonicClassification;
  private List<Transcript> canonicalTranscript;

  public List<String> getAll_pathways() {
    return all_pathways;
  }

  public void setAll_pathways(List<String> all_pathways) {
    this.all_pathways = all_pathways;
  }

  public String[] getAll_pathwaysArray() {
    return all_pathways.stream().sorted().toArray(String[]::new);
  }

  public void changeReferenceTab(TabChangeEvent event) {
    List<WDB_Reference> references = (List<WDB_Reference>) event.getComponent().getAttributes()
        .get("references");
    int currentTabIndex = ((TabView) event.getComponent()).getActiveIndex();
    if (currentTabIndex == references.size() - 1) {
      String user = (String) event.getComponent().getAttributes().get("user");
      references.add(new WDB_Reference(null, null,
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
          null, null, null, null, null, null, null,
          null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    }
  }

  @PostConstruct
  public void init() {

    setPathwaysForGenes(new HashMap<>());

    BoCKBaseCaller boCKBaseCaller = new BoCKBaseCaller();
    setAll_pathways(boCKBaseCaller.getAllPathways());
  }

  private List<String> cnvType;
  private List<BiomarkerDataTypeEnum> biomarkertypes;
  private List<String> tags;
  private List<String> drug_knowledgebases;
  private List<String> effect_knowledgebases;
  private List<EvidenceLevel> drug_evidence_level;
  private List<EvidenceLevel> effect_evidence_level;

  public List<WDB_PharmacogenomicRecommendation> getPharmacogenomics() {
    return pharmacogenomics;
  }

  public void setPharmacogenomics(
      List<WDB_PharmacogenomicRecommendation> pharmacogenomics) {
    this.pharmacogenomics = pharmacogenomics;
  }

  public List<EvidenceLevel> getPharmacogenomic_evidence_level() {
    if (pharmacogenomic_evidence_level == null) {
      pharmacogenomic_evidence_level = new ArrayList<>();
    }
    effect_evidence_level.sort(null);
    return pharmacogenomic_evidence_level;
  }

  private WDB_EffectInformation selectedBeaObject;
  private WDB_BiomarkerDescription selectedBiomarkerDescription;
  private WDB_DrugInformation selectedDrugInformation;

  public void setPharmacogenomic_evidence_level(
      List<EvidenceLevel> pharmacogenomic_evidence_level) {
    this.pharmacogenomic_evidence_level = pharmacogenomic_evidence_level;
  }

  public WDB_PharmacogenomicRecommendation getSelectedPharmacogenomicRecommendation() {
    return selectedPharmacogenomicRecommendation;
  }

  public void setSelectedPharmacogenomicRecommendation(
      WDB_PharmacogenomicRecommendation selectedPharmacogenomicRecommendation) {
    this.selectedPharmacogenomicRecommendation = selectedPharmacogenomicRecommendation;
  }

  private WDB_PathwayDescription selectedPathwayDescription;
  private List<WDB_DrugInformation> filteredDrugInformations;

  public MoreInfoBean() {
    this.wdbCaller = new WDBCaller();
    info = "";
    biomarker = "";
    allGeneTypes = new ArrayList<>();
    alteration1 = new ArrayList<>();
    alteration2 = new ArrayList<>();
    fusionPartner = new ArrayList<>();
    specificGeneTypes = new ArrayList<>();
    biomarkertypes = new ArrayList<>();
  }

  public List<String> getTags() {
    return tags;
  }

  public void setTags(List<String> tags) {
    this.tags = tags;
  }

  public List<String> getEffect_knowledgebases() {
    if (effect_knowledgebases == null) {
      effect_knowledgebases = new ArrayList<>();
    }
    effect_knowledgebases.sort(null);
    return effect_knowledgebases;
  }

  public void setEffect_knowledgebases(List<String> effect_knowledgebases) {
    this.effect_knowledgebases = effect_knowledgebases;
  }

  public List<String> getDrug_knowledgebases() {
    if (drug_knowledgebases == null) {
      drug_knowledgebases = new ArrayList<>();
    }
    drug_knowledgebases.sort(null);
    return drug_knowledgebases;
  }

  public void setDrug_knowledgebases(List<String> drug_knowledgebases) {
    this.drug_knowledgebases = drug_knowledgebases;
  }

  public boolean isDrugInformationEdited(WDB_DrugInformation di) {
    return di != null && (di.isEdited() || (di.getReferences() != null && di.getReferences()
        .stream()
        .anyMatch(WDB_Reference::isEdited)));
  }

  public boolean isBiomarkerDescriptionEdited(WDB_BiomarkerDescription bd) {
    return bd != null && (bd.isEdited() || (bd.getReferences() != null && bd.getReferences()
        .stream()
        .anyMatch(WDB_Reference::isEdited)));
  }

  public boolean isPathwayDescriptionEdited(WDB_PathwayDescription pd) {
    return pd != null && (pd.isEdited());
  }

  public boolean isEffectInformationEdited(WDB_EffectInformation ei) {
    return ei != null && (ei.isEdited() || (ei.getReferences() != null && ei.getReferences()
        .stream()
        .anyMatch(WDB_Reference::isEdited)));
  }

  public List<EvidenceLevel> getDrug_evidence_level() {
    if (drug_evidence_level == null) {
      drug_evidence_level = new ArrayList<>();
    }
    drug_evidence_level.sort(null);
    return drug_evidence_level;
  }

  public void setDrug_evidence_level(List<EvidenceLevel> drug_evidence_level) {
    this.drug_evidence_level = drug_evidence_level;
  }

  public List<EvidenceLevel> getEffect_evidence_level() {
    if (effect_evidence_level == null) {
      effect_evidence_level = new ArrayList<>();
    }
    effect_evidence_level.sort(null);
    return effect_evidence_level;
  }

  public void setEffect_evidence_level(List<EvidenceLevel> effect_evidence_level) {
    this.effect_evidence_level = effect_evidence_level;
  }

  public List<BiomarkerDataTypeEnum> getBiomarkertypes() {
    return biomarkertypes;
  }

  public void setBiomarkertypes(
      List<BiomarkerDataTypeEnum> biomarkertypes) {
    this.biomarkertypes = biomarkertypes;
  }

  public WDB_EffectInformation getSelectedBeaObject() {
    return selectedBeaObject;
  }

  public void setSelectedBeaObject(
      WDB_EffectInformation selectedBeaObject) {
    this.selectedBeaObject = selectedBeaObject;
  }

  public List<String> completeBeaEffect(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    String queryLowerCase = query.trim().toLowerCase();
    String effect_type = getSelectedBeaObject().getEffect().getType();
    return moreInfoController.getSimpleEffects().stream()
        .filter(t -> t.getType().equals(effect_type))
        .map(WDB_Effect::getEffect)
        .filter(t -> t.toLowerCase().trim().startsWith(queryLowerCase)).sorted()
        .collect(Collectors.toList());
  }

  public List<String> completeBiomarkerDescriptionType(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    return moreInfoController.complete(moreInfoController.getBiomarkerDescriptionType(), query);
  }

  public List<String> completePathway(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    return moreInfoController.complete(moreInfoController.getPathways(), query);
  }

  public List<String> completeFusionPartner(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    return moreInfoController.complete(moreInfoController.getFusionPartner(), query);
  }

  public List<String> completeAlteration(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    return moreInfoController.complete(moreInfoController.getAlterations(), query);
  }

  public List<String> completeEntity(String query) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    return moreInfoController.complete(moreInfoController.getEntities(), query);
  }

  public WDB_BiomarkerDescription getSelectedBiomarkerDescription() {
    return selectedBiomarkerDescription;
  }

  public void setSelectedBiomarkerDescription(
      WDB_BiomarkerDescription selectedBiomarkerDescription) {
    this.selectedBiomarkerDescription = selectedBiomarkerDescription;
  }

  public WDB_DrugInformation getSelectedDrugInformation() {
    return selectedDrugInformation;
  }

  public void setSelectedDrugInformation(
      WDB_DrugInformation selectedDrugInformation) {
    this.selectedDrugInformation = selectedDrugInformation;
  }

  public WDB_PathwayDescription getSelectedPathwayDescription() {
    return selectedPathwayDescription;
  }

  public void setSelectedPathwayDescription(
      WDB_PathwayDescription selectedPathwayDescription) {
    this.selectedPathwayDescription = selectedPathwayDescription;
  }

  public MoreInfoController getMoreInfoController() {
    return moreInfoController;
  }

  public void openDrugInformation(WDB_DrugInformation drugInformation, boolean editable,
      String user)
      throws CloneNotSupportedException {
    if (editable && moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_DrugInformation wdb_drugInformation = (WDB_DrugInformation) drugInformation.clone();
    wdb_drugInformation.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedDrugInformation(wdb_drugInformation);
    getSelectedDrugInformation().setNewVersion(true);
  }

  public void copyDrugInformation(WDB_DrugInformation drugInformation, String user) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_DrugInformation wdb_drugInformation = drugInformation.getCopy(user,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
    wdb_drugInformation.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedDrugInformation(wdb_drugInformation);
    getSelectedDrugInformation().setNewVersion(false);
  }

  public void assignDrugInformation(WDB_DrugInformation drugInformation) {
    this.selectedDrugInformation = drugInformation;
  }

  public void addNewDrugInformation(String user, BiomarkerDataTypeEnum type,
      List<String> tags) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedDrugInformation(
        new WDB_DrugInformation(tags, null, null, null,
            null, WDBStateEnum.PENDING,
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "",
            "",
            new WDB_Drug(DrugTypeEnum.UNKNOWN, ""), new DrugExpressionLevel1(), new ArrayList<>(),
            type, "", "", user, this.biomarker, "", true,
            true, true, "", "", "",
            LocalDateTime.now(), null, user, LocalDateTime.now(), null, false));
    addDrugInformationReference(user);
    getSelectedDrugInformation().setNewVersion(false);
  }

  public void resetDrugInformationSorting() {
    DataTable dataTable = (DataTable) FacesContext.getCurrentInstance().getViewRoot()
        .findComponent("form:drug_accordion:drug_table");
    dataTable.reset();
  }

  public void markDIEdited() {
    if (getSelectedDrugInformation() != null) {
      getSelectedDrugInformation().setEdited(true);
    }
  }

  public void changeDI_WDBTypeTagsEnumDropdown() {
    if (getSelectedDrugInformation().getTags().contains("Select all DNA Alteration Types")) {
      getSelectedDrugInformation().getTags().remove("Select all DNA Alteration Types");
      if (!getSelectedDrugInformation().getTags().contains("SNV")) {
        getSelectedDrugInformation().getTags().add("SNV");
      }
      if (!getSelectedDrugInformation().getTags().contains("Indel")) {
        getSelectedDrugInformation().getTags().add("Indel");
      }
      if (!getSelectedDrugInformation().getTags().contains("Indel Germline")) {
        getSelectedDrugInformation().getTags().add("Indel Germline");
      }
      if (!getSelectedDrugInformation().getTags().contains("SNV Germline")) {
        getSelectedDrugInformation().getTags().add("SNV Germline");
      }
      if (!getSelectedDrugInformation().getTags().contains("MNV")) {
        getSelectedDrugInformation().getTags().add("MNV");
      }
      if (!getSelectedDrugInformation().getTags().contains("CNV")) {
        getSelectedDrugInformation().getTags().add("CNV");
      }
      if (!getSelectedDrugInformation().getTags().contains("SV")) {
        getSelectedDrugInformation().getTags().add("SV");
      }
      if (!getSelectedDrugInformation().getTags().contains("gSmVs")) {
        getSelectedDrugInformation().getTags().add("gSmVs");
      }
      if (!getSelectedDrugInformation().getTags().contains("Fusion")) {
        getSelectedDrugInformation().getTags().add("Fusion");
      }
    }
    markDIEdited();
  }

  public void changeEI_WDBTypeTagsEnumDropdown() {
    if (getSelectedBeaObject().getTags().contains("Select all DNA Alteration Types")) {
      getSelectedBeaObject().getTags().remove("Select all DNA Alteration Types");
      if (!getSelectedBeaObject().getTags().contains("SNV")) {
        getSelectedBeaObject().getTags().add("SNV");
      }
      if (!getSelectedBeaObject().getTags().contains("Indel")) {
        getSelectedBeaObject().getTags().add("Indel");
      }
      if (!getSelectedBeaObject().getTags().contains("Indel Germline")) {
        getSelectedBeaObject().getTags().add("Indel Germline");
      }
      if (!getSelectedBeaObject().getTags().contains("SNV Germline")) {
        getSelectedBeaObject().getTags().add("SNV Germline");
      }
      if (!getSelectedBeaObject().getTags().contains("MNV")) {
        getSelectedBeaObject().getTags().add("MNV");
      }
      if (!getSelectedBeaObject().getTags().contains("CNV")) {
        getSelectedBeaObject().getTags().add("CNV");
      }
      if (!getSelectedBeaObject().getTags().contains("SV")) {
        getSelectedBeaObject().getTags().add("SV");
      }
      if (!getSelectedBeaObject().getTags().contains("gSmVs")) {
        getSelectedBeaObject().getTags().add("gSmVs");
      }
      if (!getSelectedBeaObject().getTags().contains("Fusion")) {
        getSelectedBeaObject().getTags().add("Fusion");
      }
    }
    markEIEdited();
  }

  public void changeBI_WDBTypeTagsEnumDropdown() {
    if (getSelectedBiomarkerDescription().getTags().contains("Select all DNA Alteration Types")) {
      getSelectedBiomarkerDescription().getTags().remove("Select all DNA Alteration Types");
      if (!getSelectedBiomarkerDescription().getTags().contains("SNV")) {
        getSelectedBiomarkerDescription().getTags().add("SNV");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("Indel")) {
        getSelectedBiomarkerDescription().getTags().add("Indel");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("Indel Germline")) {
        getSelectedBiomarkerDescription().getTags().add("Indel Germline");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("SNV Germline")) {
        getSelectedBiomarkerDescription().getTags().add("SNV Germline");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("MNV")) {
        getSelectedBiomarkerDescription().getTags().add("MNV");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("CNV")) {
        getSelectedBiomarkerDescription().getTags().add("CNV");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("SV")) {
        getSelectedBiomarkerDescription().getTags().add("SV");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("gSmVs")) {
        getSelectedBiomarkerDescription().getTags().add("gSmVs");
      }
      if (!getSelectedBiomarkerDescription().getTags().contains("Fusion")) {
        getSelectedBiomarkerDescription().getTags().add("Fusion");
      }
    }
    markBIEdited();
  }

  public void markEIEdited() {
    if (this.selectedBeaObject != null) {
      this.selectedBeaObject.setEdited(true);
    }
  }

  public void markBIEdited() {
    if (this.selectedBiomarkerDescription != null) {
      this.selectedBiomarkerDescription.setEdited(true);
    }
  }

  public void markPIEdited() {
    if (this.selectedPathwayDescription != null) {
      this.selectedPathwayDescription.setEdited(true);
    }
  }

  public boolean isFusion() {
    return getSelectedDrugInformation() != null && getSelectedDrugInformation().getTags()
        .contains("Fusion");
  }

  public void saveDrugInformation(String user) throws Exception {
    if (getSelectedDrugInformation() != null && (getSelectedDrugInformation().isEdited()
        || getSelectedDrugInformation().getReferences().stream()
        .anyMatch(WDB_Reference::isEdited))) {
      getSelectedDrugInformation().getReferences()
          .removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
      if (getSelectedDrugInformation().isNewVersion()) {
        setSelectedDrugInformation(getSelectedDrugInformation().getNewVersion(user,
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      } else {
        getSelectedDrugInformation().setUser(user);
        getSelectedDrugInformation().setKnowledgebase(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
        getSelectedDrugInformation().setDate(LocalDateTime.now());
      }
      getSelectedDrugInformation().setLevel_of_evidence_source(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
      getSelectedDrugInformation().getReferences().forEach(a -> a.setLevel_of_evidence_source(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      getSelectedDrugInformation().setSimpleEvidenceLevel(
          getSelectedDrugInformation().getHighestEvidenceLevelFromReferences());

      wdbCaller.saveDrugInformation(getSelectedDrugInformation());
      setSelectedDrugInformation(null);

      drugInformations = wdbCaller.getDrugInformation(getBiomarker(), getAllGeneTypes(), tags,
          getAlteration1(), getAlteration2(),
          getFusionPartner(), getBiomarkertypes());
      setDrug_knowledgebases(drugInformations.stream().map(WDB_DrugInformation::getKnowledgebase)
          .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
      setDrug_evidence_level(
          drugInformations.stream().map(WDB_DrugInformation::getSimpleEvidenceLevel)
              .filter(a -> a != null && a.getName() != null && !a.getName().contains("()"))
              .distinct().collect(Collectors.toList()));
      MessageUtil.get().addInfoMessage("Drug Information saved successfully.");
    }
    /* Dieses Skript darf nur nach der Methode ausgeführt werden. Die onComplete Methode würde es sonst auch bei gescheiterter validierung ausführen */
    PrimeFaces.current()
        .executeScript(
            "PF('drug_info_dialog').hide();PF('drugInformationDataTable').clearFilters();");
  }

  public void cancelDrugInformation() {
    setSelectedDrugInformation(null);
  }

  public void deleteDrugInformation() throws Exception {
    wdbCaller.deleteDrugInformation(getSelectedDrugInformation());
    drugInformations = wdbCaller.getDrugInformation(getBiomarker(), getAllGeneTypes(), getTags(),
        getAlteration1(), getAlteration2(),
        getFusionPartner(), getBiomarkertypes());
    MessageUtil.get().addInfoMessage("Drug Information deleted successfully.");
  }

  public void addDrugInformationReference(String user) {
    getSelectedDrugInformation().getReferences()
        .add(getSelectedDrugInformation().getReferences().size(), new WDB_Reference("",
            "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "", "",
            "",
            "", "", null, null, null, null, "", WDBStateEnum.PENDING, user,
            LocalDateTime.now()));
    PrimeFaces.current().executeScript(
        "PF('tab_view_drug').select(" + (this.selectedDrugInformation.getReferences().size() - 1)
            + ");");
  }

  public String getBiomarker() {
    return biomarker;
  }

  public void setBiomarker(String biomarker) {
    this.biomarker = biomarker;
  }

  public String getInfo() {
    return info;
  }

  public void setInfo(String info) {
    this.info = info;
  }

  public List<String> getPathwaysForGeneList(String gene) {
    if (!getPathwaysForGenes().containsKey(gene)) {
      BoCKBaseCaller boCKBaseCaller = new BoCKBaseCaller();
      getPathwaysForGenes().put(gene,
          boCKBaseCaller.getPathwaysByGene(gene).stream().sorted().collect(
              Collectors.toList()));
    }
    return getPathwaysForGenes().get(gene);
  }

  public void resetMoreInfo() {
    this.biomarkerDescriptions = new ArrayList<>();
    this.pathways = new ArrayList<>();
    this.beas = new ArrayList<>();
    this.drugInformations = new ArrayList<>();
    this.info = "";
    this.drug_knowledgebases = new ArrayList<>();
    this.effect_knowledgebases = new ArrayList<>();
    this.drug_evidence_level = new ArrayList<>();
    this.pharmacogenomic_evidence_level = new ArrayList<>();
    this.effect_evidence_level = new ArrayList<>();
    this.moreInfoController = new MoreInfoController();
    this.pharmacogenomics = new ArrayList<>();
  }

  /**
   * Gets gene descriptions, pathways, biological effects of alteration and drug information from
   * backend.
   */
  public void loadInformationFromVariants(String gene, List<String> allGeneTypes,
      List<String> specificGeneTypes, List<String> tags,
      List<String> alteration1, List<String> alteration2, List<String> fusionPartner,
      List<String> exonicClassification, List<Transcript> canonicalTranscript,
      List<BigDecimal> foldchange, List<Integer> rank, List<BigDecimal> rpkm,
      List<BigDecimal> zscore,
      List<BigDecimal> tcnPloidyRatio, List<String> cnvType, List<String> svType,
      List<String> samples, List<BigDecimal> tcn,
      List<BiomarkerDataTypeEnum> biomarkertypes) {
    if (specificGeneTypes != null && specificGeneTypes.size() == 1) {
      setInfo(
          gene + " - " + String.join(", ", specificGeneTypes)
              + (alteration2 != null && alteration2.size() != 0 ? " - " + alteration2.stream()
              .map(a -> !a.contains(":") ? "p." + a : a).collect(
                  Collectors.joining(", "))
              : "")
              + (tcn != null && tcn.size() != 0 ? " - TCN: " + tcn.stream()
              .map(Object::toString)
              .collect(Collectors.joining(", ")) : "")

              + (foldchange != null && foldchange.size() != 0 ? " - Foldchange: "
              + foldchange.stream()
              .map(Object::toString).collect(Collectors.joining(", ")) : "")

              + (rank != null && rank.size() != 0 ? " - Rank of (149): "
              + rank.stream()
              .map(a -> Integer.toString(a)).collect(Collectors.joining(", ")) : "")

              + (fusionPartner != null && fusionPartner.size() != 0 ? " - " + String.join(", ",
              fusionPartner) : "")
              + (svType != null && svType.size() != 0 ? " - " + String.join(", ", svType) : "")
              + (samples != null && samples.size() != 0 ? " (" + String.join(", ", samples) + ")"
              : ""));
    } else {
      setInfo(
          gene + " - " + (specificGeneTypes != null && specificGeneTypes.size() != 0 ? " - "
              + String.join(", ",
              specificGeneTypes) : "")
              + (samples != null && samples.size() != 0 ? " (" + String.join(", ", samples) + ")"
              : ""));
    }
    setBiomarker(gene);
    setAllGeneTypes(allGeneTypes);
    setSpecificGeneTypes(specificGeneTypes);
    setAlteration1(alteration1);
    setAlteration2(alteration2);
    setFusionPartner(fusionPartner);
    setExonicClassification(exonicClassification);
    setCanonicalTranscript(canonicalTranscript);
    setFoldchange(foldchange);
    setRpkm(rpkm);
    setZscore(zscore);
    setCnPloidyRatio(tcnPloidyRatio);
    setCnvType(cnvType);
    setBiomarkertypes(biomarkertypes);
    setTags(tags);
    try {
      CompletableFuture<List<WDB_BiomarkerDescription>> biomarkerDescriptionCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBiomarkerDescriptions(gene, biomarkertypes, tags));
      CompletableFuture<List<WDB_PathwayDescription>> pathwayDescriptionCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getPathwayDescriptions(gene));
      CompletableFuture<List<WDB_EffectInformation>> effectInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBea(gene, specificGeneTypes, tags, alteration1, alteration2,
              fusionPartner,
              exonicClassification,
              canonicalTranscript, foldchange, rpkm, zscore, cnPloidyRatio, cnvType,
              biomarkertypes));
      CompletableFuture<List<WDB_DrugInformation>> drugInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getDrugInformation(gene,
              allGeneTypes, tags,
              alteration1, alteration2,
              fusionPartner, biomarkertypes));

      CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(
          biomarkerDescriptionCompletableFuture, pathwayDescriptionCompletableFuture,
          effectInformationCompletableFuture, drugInformationCompletableFuture);
      allDoneFuture.get();

      setBiomarkerDescriptions(biomarkerDescriptionCompletableFuture.get());
      setPathways(pathwayDescriptionCompletableFuture.get());
      setBeas(effectInformationCompletableFuture.get());
      setDrugInformations(drugInformationCompletableFuture.get());


    } catch (ExecutionException | InterruptedException e) {
      // ToDo
    }

    setDrug_knowledgebases(drugInformations.stream().map(WDB_DrugInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setEffect_knowledgebases(beas.stream().map(WDB_EffectInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setDrug_evidence_level(
        drugInformations.stream().map(WDB_DrugInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setEffect_evidence_level(
        beas.stream().map(WDB_EffectInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
  }

  public void loadInformationForBiomarkerOverviewFreeText(String biomarker,
      List<String> tags, List<BiomarkerDataTypeEnum> biomarkertypes) {
    setInfo(biomarker);
    setBiomarker(biomarker);
    setAllGeneTypes(null);
    setSpecificGeneTypes(null);
    setAlteration1(null);
    setAlteration2(null);
    setFusionPartner(null);
    setExonicClassification(null);
    setCanonicalTranscript(null);
    setFoldchange(null);
    setRpkm(null);
    setZscore(null);
    setCnPloidyRatio(null);
    setCnvType(null);
    setBiomarkertypes(biomarkertypes);
    setTags(tags);

    try {
      CompletableFuture<List<WDB_BiomarkerDescription>> biomarkerDescriptionCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBiomarkerDescriptions(biomarker, biomarkertypes, tags));
      CompletableFuture<List<WDB_EffectInformation>> effectInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBea(biomarker, null, tags, null, null, null,
              null, null, null, null, null, null,
              null, biomarkertypes));
      CompletableFuture<List<WDB_DrugInformation>> drugInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getDrugInformation(biomarker, null, tags,
              null, null,
              null, biomarkertypes));
      CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(
          biomarkerDescriptionCompletableFuture,
          effectInformationCompletableFuture, drugInformationCompletableFuture);
      allDoneFuture.get();

      setBiomarkerDescriptions(biomarkerDescriptionCompletableFuture.get());
      setBeas(effectInformationCompletableFuture.get());
      setDrugInformations(drugInformationCompletableFuture.get());
    } catch (ExecutionException | InterruptedException e) {
      // ToDo
    }
    setDrug_knowledgebases(drugInformations.stream().map(WDB_DrugInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setEffect_knowledgebases(beas.stream().map(WDB_EffectInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setDrug_evidence_level(
        drugInformations.stream().map(WDB_DrugInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setEffect_evidence_level(
        beas.stream().map(WDB_EffectInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setPathways(new ArrayList<>());
  }

  public void loadInformationForBM(Biomarker biomarker) {
    List<BiomarkerDataTypeEnum> biomarkertypes = new ArrayList<>();
    biomarkertypes.add(biomarker.getType());
    List<String> tags = new ArrayList<>();
    tags.add(biomarker.getSub_type());
    setInfo(biomarker.getBiomarker());
     if (biomarker.getMorphology() != null) {
       setBiomarker(biomarker.getMorphology().getMorphology_type());
       List<String> alterations = new ArrayList<>();
       alterations.add(biomarker.getMorphology().getMorphology_value());
       setAlteration1(alterations);
     } else if (biomarker.getDiagnosis() != null) {
       setBiomarker(biomarker.getDiagnosis().getDiagnosis_type());
       List<String> alterations = new ArrayList<>();
       alterations.add(biomarker.getDiagnosis().getDiagnosis_value());
       setAlteration1(alterations);
     } else if (biomarker.getClinicalParameter() != null) {
       setBiomarker(biomarker.getClinicalParameter().getType());
       List<String> alterations = new ArrayList<>();
       alterations.add(biomarker.getClinicalParameter().getValue());
       setAlteration1(alterations);
     } else if (biomarker.getHLATypings() != null) {
       setBiomarker("HLA Typing");
       List<String> alterations = new ArrayList<>();
       setAlteration1(alterations);
     } else if (biomarker.getHLATyping() != null) {
       setBiomarker(biomarker.getBiomarker());
       List<String> alterations = new ArrayList<>();
       setAlteration1(alterations);
     } else if (biomarker.getPharmacogenomic() != null) {
       setBiomarker(biomarker.getBiomarker_group());
       List<String> alterations = new ArrayList<>();
       alterations.add(biomarker.getPharmacogenomic().getHarmonized_phenotype());
       setAlteration1(alterations);
       setPharmacogenomics(
           this.wdbCaller.getPharmacogenomicFromKDB(biomarker.getPharmacogenomic()));
       setPharmacogenomic_evidence_level(getPharmacogenomics().stream()
           .map(WDB_PharmacogenomicRecommendation::getSimpleEvidenceLevel)
           .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
           .collect(Collectors.toList()));
     } else {
       setBiomarker(biomarker.getBiomarker());
       List<String> alterations = new ArrayList<>();
       setAlteration1(alterations);
     }
    setAllGeneTypes(null);
    setSpecificGeneTypes(null);
    setAlteration2(null);
    setFusionPartner(null);
    setExonicClassification(null);
    setCanonicalTranscript(null);
    setFoldchange(null);
    setRpkm(null);
    setZscore(null);
    setCnPloidyRatio(null);
    setCnvType(null);
    setBiomarkertypes(biomarkertypes);
    setTags(tags);
    try {
      CompletableFuture<List<WDB_BiomarkerDescription>> biomarkerDescriptionCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBiomarkerDescriptions(getBiomarker(), biomarkertypes,
              tags));
      CompletableFuture<List<WDB_EffectInformation>> effectInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBea(getBiomarker(), null, tags, getAlteration1(), null, null,
              null,
              null, null, null, null, null, null, biomarkertypes));
      CompletableFuture<List<WDB_DrugInformation>> drugInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getDrugInformation(getBiomarker(), null, tags,
              getAlteration1(),
              null, null, biomarkertypes));

      CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(
          biomarkerDescriptionCompletableFuture,
          effectInformationCompletableFuture, drugInformationCompletableFuture);
      allDoneFuture.get();

      setBiomarkerDescriptions(biomarkerDescriptionCompletableFuture.get());
      setBeas(effectInformationCompletableFuture.get());
      setDrugInformations(drugInformationCompletableFuture.get());
    } catch (ExecutionException | InterruptedException e) {
      // ToDo
    }
    setDrug_knowledgebases(getDrugInformations().stream().map(WDB_DrugInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setEffect_knowledgebases(getBeas().stream().map(WDB_EffectInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setDrug_evidence_level(
        getDrugInformations().stream().map(WDB_DrugInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setEffect_evidence_level(
        getBeas().stream().map(WDB_EffectInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setPathways(new ArrayList<>());
  }

  public void loadInformationForIBM(String biomarker, String type,
      List<BiomarkerDataTypeEnum> biomarkertypes, List<String> tags) {
    setInfo(biomarker);
    setBiomarker(type);
    setAllGeneTypes(null);
    setSpecificGeneTypes(null);
    setAlteration1(null);
    setAlteration2(null);
    setFusionPartner(null);
    setExonicClassification(null);
    setCanonicalTranscript(null);
    setFoldchange(null);
    setRpkm(null);
    setZscore(null);
    setCnPloidyRatio(null);
    setCnvType(null);
    setBiomarkertypes(biomarkertypes);
    setTags(tags);
    try {
      CompletableFuture<List<WDB_BiomarkerDescription>> biomarkerDescriptionCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBiomarkerDescriptions(type, biomarkertypes, tags));
      CompletableFuture<List<WDB_EffectInformation>> effectInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getBea(type, null, tags, null, null, null, null,
              null, null, null, null, null, null, biomarkertypes));
      CompletableFuture<List<WDB_DrugInformation>> drugInformationCompletableFuture = CompletableFuture.supplyAsync(
          () -> this.wdbCaller.getDrugInformation(type, null, tags,
              null,
              null, null, biomarkertypes));
      CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(
          biomarkerDescriptionCompletableFuture,
          effectInformationCompletableFuture, drugInformationCompletableFuture);
      allDoneFuture.get();

      setBiomarkerDescriptions(biomarkerDescriptionCompletableFuture.get());
      setBeas(effectInformationCompletableFuture.get());
      setDrugInformations(drugInformationCompletableFuture.get());
    } catch (ExecutionException | InterruptedException e) {
      // ToDo
    }
    setDrug_knowledgebases(getDrugInformations().stream().map(WDB_DrugInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setEffect_knowledgebases(getBeas().stream().map(WDB_EffectInformation::getKnowledgebase)
        .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
    setDrug_evidence_level(
        getDrugInformations().stream().map(WDB_DrugInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setEffect_evidence_level(
        getBeas().stream().map(WDB_EffectInformation::getSimpleEvidenceLevel)
            .filter(a -> a != null && a.getName() != null && !a.getName().contains("()")).distinct()
            .collect(Collectors.toList()));
    setPathways(new ArrayList<>());
  }

  public void openPathwayDescription(WDB_PathwayDescription pathwayDescription, boolean editable)
      throws CloneNotSupportedException {
    if (editable && moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedPathwayDescription((WDB_PathwayDescription) pathwayDescription.clone());
    getSelectedPathwayDescription().setNewVersion(true);
  }

  public void copyPathwayDescription(WDB_PathwayDescription pathwayDescription, String user) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedPathwayDescription(pathwayDescription.getCopy(user,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
    getSelectedPathwayDescription().setNewVersion(false);
  }

  public void addNewPathwayDescription(String user) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedPathwayDescription(new WDB_PathwayDescription("", "", this.biomarker, "",
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), user, "",
        WDBStateEnum.PENDING, "", LocalDateTime.now(), user, LocalDateTime.now(), null, false));
    getSelectedPathwayDescription().setNewVersion(false);
  }

  public void savePathwayDescription(String user) throws Exception {
    if (getSelectedPathwayDescription() != null && (getSelectedPathwayDescription().isEdited())) {
      if (getSelectedPathwayDescription().isNewVersion()) {
        setSelectedPathwayDescription(getSelectedPathwayDescription().getNewVersion(user,
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      } else {
        getSelectedPathwayDescription().setUser(user);
        getSelectedPathwayDescription().setKnowledgebase(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
        getSelectedPathwayDescription().setDate(LocalDateTime.now());
      }
      wdbCaller.savePathwayInformation(getSelectedPathwayDescription());
      setSelectedPathwayDescription(null);
      pathways = wdbCaller.getPathwayDescriptions(getBiomarker());
      MessageUtil.get().addInfoMessage("Pathway Description saved successfully.");
    }
    PrimeFaces.current()
        .executeScript("PF('pathway_info_dialog').hide();");
  }

  public void cancelPathwayDescription() {
    setSelectedPathwayDescription(null);
    PrimeFaces.current()
        .executeScript("PF('pathway_info_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void deletePathwayDescription() throws Exception {
    wdbCaller.deletePathwayInformation(getSelectedPathwayDescription());
    pathways = wdbCaller.getPathwayDescriptions(getBiomarker());
    MessageUtil.get().addInfoMessage("pathway Description saved successfully.");
    PrimeFaces.current()
        .executeScript("PF('pathway_info_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void openBeaInformation(WDB_EffectInformation bea, boolean editable, String user)
      throws CloneNotSupportedException {
    if (editable && moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_EffectInformation wdbEffectInformation = (WDB_EffectInformation) bea.clone();
    wdbEffectInformation.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedBeaObject(wdbEffectInformation);
    getSelectedBeaObject().setNewVersion(true);
  }

  public void copyBeaInformation(WDB_EffectInformation bea, String user) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_EffectInformation wdbEffectInformation = bea.getCopy(user,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
    wdbEffectInformation.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedBeaObject(wdbEffectInformation);
    getSelectedBeaObject().setNewVersion(false);
  }

  public void addNewBeaInformation(String user, BiomarkerDataTypeEnum type,
      List<String> types) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedBeaObject(new WDB_EffectInformation(types, null, null, null, null, type, "",
        this.biomarker, "", true, true, WDBStateEnum.PENDING,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        new WDB_Effect("", ""), new ArrayList<>(), user, "", "", LocalDateTime.now(), user,
        LocalDateTime.now(), null, false));

    addNewBeaReference(user);
    getSelectedBeaObject().setNewVersion(false);
  }

  public void saveBeaInformation(String user) throws Exception {
    if (getSelectedBeaObject() != null && (getSelectedBeaObject().isEdited()
        || getSelectedBeaObject().getReferences().stream().anyMatch(WDB_Reference::isEdited))) {
      getSelectedBeaObject().getReferences()
          .removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
      if (getSelectedBeaObject().isNewVersion()) {
        setSelectedBeaObject(getSelectedBeaObject().getNewVersion(user,
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      } else {
        getSelectedBeaObject().setUser(user);
        getSelectedBeaObject().setKnowledgebase(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
        getSelectedBeaObject().setDate(LocalDateTime.now());
      }
      getSelectedBeaObject().getReferences().forEach(a -> a.setLevel_of_evidence_source(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      getSelectedBeaObject().setSimpleEvidenceLevel(
          getSelectedBeaObject().getHighestEvidenceLevelFromReferences());
      wdbCaller.saveBeaInformation(getSelectedBeaObject());
      setSelectedBeaObject(null);
      beas = wdbCaller.getBea(this.biomarker, this.specificGeneTypes, getTags(), this.alteration1,
          this.alteration2, this.fusionPartner,
          this.exonicClassification, this.canonicalTranscript, this.foldchange, this.rpkm,
          this.zscore,
          this.cnPloidyRatio, this.cnvType, getBiomarkertypes());
      setEffect_knowledgebases(beas.stream().map(WDB_EffectInformation::getKnowledgebase)
          .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
      setEffect_evidence_level(
          beas.stream().map(WDB_EffectInformation::getSimpleEvidenceLevel)
              .filter(a -> a != null && a.getName() != null && !a.getName().contains("()"))
              .distinct().collect(Collectors.toList()));
      MessageUtil.get().addInfoMessage("Biological Effect of Biomarker saved successfully.");
    }
    PrimeFaces.current()
        .executeScript("PF('bea_dialog').hide();PF('beaInformationDataTable').clearFilters();");
  }

  public void cancelBeaInformation() {
    setSelectedBeaObject(null);
    PrimeFaces.current().executeScript("PF('bea_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void deleteBeaInformation() throws Exception {
    wdbCaller.deleteBeaInformation(getSelectedBeaObject());
    beas = wdbCaller.getBea(this.biomarker, this.specificGeneTypes, getTags(), this.alteration1,
        this.alteration2, this.fusionPartner,
        this.exonicClassification, this.canonicalTranscript, this.foldchange, this.rpkm,
        this.zscore,
        this.cnPloidyRatio, this.cnvType, getBiomarkertypes());
    MessageUtil.get().addInfoMessage("Biological Effect of Biomarker saved successfully.");
    PrimeFaces.current().executeScript("PF('bea_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void addNewBeaReference(String user) {
    getSelectedBeaObject().getReferences().add(new WDB_Reference("",
        "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "", "",
        "",
        "", "", null, null, null, null, "", WDBStateEnum.PENDING, user,
        LocalDateTime.now()));
    PrimeFaces.current().executeScript(
        "PF('tab_view_bea').select(" + (this.selectedBeaObject.getReferences().size() - 1)
            + ");");
  }

  public void openBiomarkerDescription(WDB_BiomarkerDescription biomarkerDescription,
      boolean editable, String user)
      throws CloneNotSupportedException {
    if (editable && moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_BiomarkerDescription wdbBiomarkerDescription = (WDB_BiomarkerDescription) biomarkerDescription.clone();
    wdbBiomarkerDescription.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedBiomarkerDescription(wdbBiomarkerDescription);
    getSelectedBiomarkerDescription().setNewVersion(true);
  }

  public void copyBiomarkerDescription(WDB_BiomarkerDescription biomarkerDescription, String user) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    WDB_BiomarkerDescription wdbBiomarkerDescription = biomarkerDescription.getCopy(user,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
    wdbBiomarkerDescription.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null,
        null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
    setSelectedBiomarkerDescription(wdbBiomarkerDescription);
    getSelectedBiomarkerDescription().setNewVersion(false);
  }

  public void addNewBiomarkerDescription(String user, BiomarkerDataTypeEnum type,
      List<String> types) {
    if (moreInfoController == null) {
      moreInfoController = new MoreInfoController();
    }
    setSelectedBiomarkerDescription(
        new WDB_BiomarkerDescription(this.biomarker, types, "", "", null, "", "",
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
            new ArrayList<>(), user, WDBStateEnum.PENDING, type,
            "", "", "", LocalDateTime.now(), user, LocalDateTime.now(), null, false));
    addBiomarkerDescriptionReference(user);
    getSelectedBiomarkerDescription().setNewVersion(false);
  }

  public void saveBiomarkerDescription(String user) throws Exception {
    if (getSelectedBiomarkerDescription() != null && (getSelectedBiomarkerDescription().isEdited()
        || getSelectedBiomarkerDescription().getReferences().stream()
        .anyMatch(WDB_Reference::isEdited))) {
      getSelectedBiomarkerDescription().getReferences()
          .removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
      if (getSelectedBiomarkerDescription().isNewVersion()) {
        setSelectedBiomarkerDescription(getSelectedBiomarkerDescription().getNewVersion(user,
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      } else {
        getSelectedBiomarkerDescription().setUser(user);
        getSelectedBiomarkerDescription().setKnowledgebase(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
        getSelectedBiomarkerDescription().setDate(LocalDateTime.now());
      }
      getSelectedBiomarkerDescription().getReferences().forEach(a -> a.setLevel_of_evidence_source(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      wdbCaller.saveBiomarkerDescription(getSelectedBiomarkerDescription());
      setSelectedBiomarkerDescription(null);
      biomarkerDescriptions = wdbCaller.getBiomarkerDescriptions(getBiomarker(),
          getBiomarkertypes(), getTags());
      MessageUtil.get().addInfoMessage("Biomarker Information saved successfully.");
    }
    PrimeFaces.current().executeScript(
        "PF('biomarkerDescriptionDialog').hide();PF('biomarkerDescriptionDataTable').clearFilters();");
  }

  public void assignBiomarkerDescription(WDB_BiomarkerDescription biomarkerDescription) {
    this.selectedBiomarkerDescription = biomarkerDescription;
  }

  public void assignEffectInformation(WDB_EffectInformation effectInformation) {
    this.selectedBeaObject = effectInformation;
  }

  public void assignPharmacogenomicRecommendation(
      WDB_PharmacogenomicRecommendation pharmacogenomic) {
    this.selectedPharmacogenomicRecommendation = pharmacogenomic;
  }

  public void cancelBiomarkerDescription() {
    setSelectedBiomarkerDescription(null);
    PrimeFaces.current()
        .executeScript("PF('biomarkerDescriptionDialog').hide();PF('blockUIWidget').unblock();");
  }

  public void deleteBiomarkerDescription() throws Exception {
    wdbCaller.deleteBiomarkerDescription(getSelectedBiomarkerDescription());
    biomarkerDescriptions = wdbCaller.getBiomarkerDescriptions(getBiomarker(), getBiomarkertypes(),
        getTags());
    MessageUtil.get().addInfoMessage("Biomarker Information deleted successfully.");
  }

  public void addBiomarkerDescriptionReference(String user) {
    getSelectedBiomarkerDescription().getReferences().add(new WDB_Reference("",
        "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "", "",
        "",
        "", "", null, null, null, null, "", WDBStateEnum.PENDING, user,
        LocalDateTime.now()));
    PrimeFaces.current().executeScript(
        "PF('tab_view_biomarker').select(" + (
            this.selectedBiomarkerDescription.getReferences().size() - 1) + ");");
  }

  public String buildPMIDUrl(String oldUrl, String refString) {
    String url = "https://pubmed.ncbi.nlm.nih.gov/";
    String url2 = "https://reactome.org/content/detail/R-HSA-";
    String refUrl = null;
    if (oldUrl == null || oldUrl.equals("")) {
      if (refString != null) {
        String referenceString = refString.replaceAll(" ", "");
        if (referenceString.matches("PMID:(.*)")) {
          String[] array = referenceString.split("PMID:", 2);
          try {
            String pmid = array[1].trim();
            Integer.parseInt(pmid);
            refUrl = url + pmid;
          } catch (NumberFormatException ignored) {
          }
        } else if (referenceString.matches("ReactomeID:R-HSA-(.*)")) {
          String[] array = referenceString.split("ReactomeID:R-HSA-", 2);
          try {
            String reatomeId = array[1].trim();
            Integer.parseInt(reatomeId);
            refUrl = url2 + reatomeId;
          } catch (NumberFormatException ignored) {
          }
        }
      }
    } else {
      refUrl = oldUrl;
    }
    return refUrl;
  }

  public List<WDB_BiomarkerDescription> getBiomarkerDescriptions() {
    if (biomarkerDescriptions == null) {
      return new ArrayList<>();
    } else {
      return biomarkerDescriptions;
    }
  }

  public void setBiomarkerDescriptions(List<WDB_BiomarkerDescription> biomarkerDescriptions) {
    this.biomarkerDescriptions = biomarkerDescriptions;
  }

  public List<WDB_PathwayDescription> getPathways() {
    if (pathways == null) {
      return new ArrayList<>();
    } else {
      return pathways;
    }
  }

  public void setPathways(List<WDB_PathwayDescription> pathways) {
    this.pathways = pathways;
  }

  public List<WDB_EffectInformation> getBeas() {
    if (beas == null) {
      return new ArrayList<>();
    } else {
      return beas;
    }
  }

  public void setBeas(List<WDB_EffectInformation> beas) {
    this.beas = beas;
  }

  public List<WDB_DrugInformation> getDrugInformations() {
    if (drugInformations == null) {
      return new ArrayList<>();
    } else {
      return drugInformations;
    }
  }

  public void setDrugInformations(List<WDB_DrugInformation> drugInformations) {
    this.drugInformations = drugInformations;
    PrimeFaces.current().executeScript("PF('drugInformationDataTable').clearFilters()");
  }

  public List<String> getAllGeneTypes() {
    return allGeneTypes;
  }

  public void setAllGeneTypes(List<String> allGeneTypes) {
    this.allGeneTypes = allGeneTypes;
  }

  public List<String> getAlteration1() {
    return alteration1;
  }

  public void setAlteration1(List<String> alteration1) {
    this.alteration1 = alteration1;
  }

  public List<String> getAlteration2() {
    return alteration2;
  }

  public void setAlteration2(List<String> alteration2) {
    this.alteration2 = alteration2;
  }

  public List<String> getFusionPartner() {
    return fusionPartner;
  }

  public void setFusionPartner(List<String> fusionPartner) {
    this.fusionPartner = fusionPartner;
  }

  public List<String> getSpecificGeneTypes() {
    return specificGeneTypes;
  }

  public void setSpecificGeneTypes(List<String> specificGeneTypes) {
    this.specificGeneTypes = specificGeneTypes;
  }

  public List<String> getExonicClassification() {
    return exonicClassification;
  }

  public void setExonicClassification(List<String> exonicClassification) {
    this.exonicClassification = exonicClassification;
  }

  public List<Transcript> getCanonicalTranscript() {
    return canonicalTranscript;
  }

  public void setCanonicalTranscript(List<Transcript> canonicalTranscript) {
    this.canonicalTranscript = canonicalTranscript;
  }

  public List<BigDecimal> getFoldchange() {
    return foldchange;
  }

  public void setFoldchange(List<BigDecimal> foldchange) {
    this.foldchange = foldchange;
  }

  public List<BigDecimal> getRpkm() {
    return rpkm;
  }

  public void setRpkm(List<BigDecimal> rpkm) {
    this.rpkm = rpkm;
  }

  public List<BigDecimal> getZscore() {
    return zscore;
  }

  public void setZscore(List<BigDecimal> zscore) {
    this.zscore = zscore;
  }

  public List<BigDecimal> getCnPloidyRatio() {
    return cnPloidyRatio;
  }

  public void setCnPloidyRatio(List<BigDecimal> cnPloidyRatio) {
    this.cnPloidyRatio = cnPloidyRatio;
  }

  public List<String> getCnvType() {
    return cnvType;
  }

  public void setCnvType(List<String> cnvType) {
    this.cnvType = cnvType;
  }

  public String getFusionPartners(GenomicData biomarker) {
    StringBuilder sb = new StringBuilder();

    for (String fusionPartner : biomarker.getGene_fusion()) {
      sb.append(fusionPartner);
      if (biomarker.getGene_fusion().indexOf(fusionPartner)
          < biomarker.getGene_fusion().size() - 1) {
        sb.append(", ");
      }
    }

    return sb.toString();
  }

  public List<WDB_DrugInformation> getFilteredDrugInformations() {
    return filteredDrugInformations;
  }

  public void setFilteredDrugInformations(List<WDB_DrugInformation> filteredDrugInformations) {
    this.filteredDrugInformations = filteredDrugInformations;
  }
}

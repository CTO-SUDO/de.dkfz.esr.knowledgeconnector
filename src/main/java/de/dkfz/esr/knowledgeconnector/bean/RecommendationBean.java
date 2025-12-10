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

import de.dkfz.esr.kc_dto.enums.AssignedRecommendationsEnum;
import de.dkfz.esr.kc_dto.enums.BiomarkerDataTypeEnum;
import de.dkfz.esr.kc_dto.enums.EvidenceBaseSourceTypeEnum;
import de.dkfz.esr.kc_dto.enums.EvidenceStateEnum;
import de.dkfz.esr.kc_dto.enums.WDBStateEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugExpressionLevel1;
import de.dkfz.esr.kc_dto.kc_pool.AssignedRecommendations;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerDataHistory;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerRecommendationShort;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceBase;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceBases;
import de.dkfz.esr.kc_dto.kc_pool.Recommendation;
import de.dkfz.esr.kc_dto.kc_pool.RecommendationTrial;
import de.dkfz.esr.kc_dto.kc_pool.ShortRecomendation;
import de.dkfz.esr.kc_dto.kdb.WDB_BiomarkerDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_DrugInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_EffectInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.kc_dto.kdb.WDB_Reference;
import de.dkfz.esr.knowledgeconnector.caller.RecommendationCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.utility.UUIDv5Generator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.faces.model.SelectItemGroup;
import javax.inject.Named;
import org.primefaces.PrimeFaces;

@Named
@SessionScoped
public class RecommendationBean implements Serializable {

  private static final long serialVersionUID = 1L;
  private final RecommendationCaller recommendationCaller = new RecommendationCaller();

  private List<UUID> decreased_recommendations;

  public List<UUID> getDecreased_recommendations() {
    return decreased_recommendations;
  }

  public void setDecreased_recommendations(List<UUID> decreased_recommendations) {
    this.decreased_recommendations = decreased_recommendations;
  }

  public boolean isDecreasedRecommendation(UUID recommendation_id) {
    return getDecreased_recommendations().contains(recommendation_id);
  }

  public void decreaseRecommendation(UUID recommendation_id) {
    getDecreased_recommendations().add(recommendation_id);
  }

  public void increaseRecommendation(UUID recommendation_id) {
    getDecreased_recommendations().remove(recommendation_id);
  }

  private List<BiomarkerRecommendationShort> biomarkerRecommendations;
  private List<Recommendation> recommendations;

  private List<BiomarkerData> biomarkerDataList;
  private List<RecommendationTrial> recommendationTrialList;
  private List<String> nctNumbers;
  private List<String> trialNames;
  private BiomarkerData selectedBiomarker;
  private BiomarkerRecommendationShort selectedBiomarkerRecommendationShort;
  private Recommendation selectedRecommendation;
  private RecommendationTrial selectedTrial;
  private AssignedRecommendations assignedRecommendations;
  private List<SelectItem> baskets;

  private List<BiomarkerDataHistory> biomarkerDataHistory;
  private BiomarkerData selectedBiomarkerForFinding;

  public List<BiomarkerDataHistory> getBiomarkerDataHistory() {
    return biomarkerDataHistory;
  }

  public void setBiomarkerDataHistory(List<BiomarkerDataHistory> biomarkerDataHistory) {
    this.biomarkerDataHistory = biomarkerDataHistory;
  }

  public List<String> getEvidenceLevelDropDown() {
    List<String> level = new ArrayList<>();
    level.add("m1A");
    level.add("m1B");
    level.add("m1C");
    level.add("m2A");
    level.add("m2B");
    level.add("m2C");
    level.add("m3");
    level.add("m4");
    level.add("m1A - m1B");
    level.add("m1A - m1C");
    level.add("m1A - m2A");
    level.add("m1A - m2B");
    level.add("m1A - m2C");
    level.add("m1A - m3");
    level.add("m1A - m4");
    level.add("m1B - m1C");
    level.add("m1B - m2A");
    level.add("m1B - m2B");
    level.add("m1B - m2C");
    level.add("m1B - m3");
    level.add("m1B - m4");
    level.add("m1C - m2A");
    level.add("m1C - m2B");
    level.add("m1C - m2C ");
    level.add("m1C - m3");
    level.add("m1C - m4");
    level.add("m2A - m2B");
    level.add("m2A - m2C");
    level.add("m2A - m3");
    level.add("m2A - m4");
    level.add("m2B - m2C");
    level.add("m2B - m3");
    level.add("m2B - m4");
    level.add("m2C - m3");
    level.add("m2C - m4");
    level.add("m3 - m4");
    level.add("m3 r - m4 r");
    level.add("m2C r - m4 r");
    level.add("m2C r - m3 r");
    level.add("m2B r - m4 r");
    level.add("m2B r - m3 r");
    level.add("m2B r - m2C r");
    level.add("m2A r - m4 r");
    level.add("m2A r - m3 r");
    level.add("m2A r - m2C r");
    level.add("m1C r - m4 r");
    level.add("m1C r - m3 r");
    level.add("m1C r - m2C r");
    level.add("m1C r - m2B r");
    level.add("m1C r - m2A r");
    level.add("m1B r - m4 r");
    level.add("m1B r - m3 r");
    level.add("m1B r - m2C r");
    level.add("m1B r - m2B r");
    level.add("m1B r - m2A r");
    level.add("m1B r - m1C r");
    level.add("m1A r - m4 r");
    level.add("m1A r - m3 r");
    level.add("m1A r - m2C r");
    level.add("m1A r - m2B r");
    level.add("m1A r - m2A r");
    level.add("m1A r - m1C r");
    level.add("m1A r - m1B r");
    level.add("m4 r");
    level.add("m3 r");
    level.add("m2C r");
    level.add("m2B r");
    level.add("m2A r");
    level.add("m1C r");
    level.add("m1B r");
    level.add("m1A r");
    return level;
  }

  public List<BiomarkerData> getBiomarkerDataList() {
    if (biomarkerDataList == null) {
      biomarkerDataList = new ArrayList<>();
    }
    biomarkerDataList.sort(null);
    return biomarkerDataList;
  }

  public void setBiomarkerDataList(
      List<BiomarkerData> biomarkerDataList) {
    this.biomarkerDataList = biomarkerDataList;
  }

  public boolean getStatus() {
    return true;
  }

  public void setStatus(boolean status) {
    status = true;
    //Primefaces hack for checkbox with always true
  }

  public Recommendation getSelectedRecommendation() {
    return selectedRecommendation;
  }

  public void setSelectedRecommendation(Recommendation selectedRecommendation) {
    this.selectedRecommendation = selectedRecommendation;
  }

  public BiomarkerRecommendationShort getSelectedBiomarkerRecommendationShort() {
    return selectedBiomarkerRecommendationShort;
  }

  public void setSelectedBiomarkerRecommendationShort(
      BiomarkerRecommendationShort selectedBiomarkerRecommendationShort) {
    this.selectedBiomarkerRecommendationShort = selectedBiomarkerRecommendationShort;
  }

  public BiomarkerData getSelectedBiomarker() {
    return selectedBiomarker;
  }

  public void setSelectedBiomarker(BiomarkerData selectedBiomarker) {
    this.selectedBiomarker = selectedBiomarker;
  }

  public List<Recommendation> getRecommendations() {
    if (recommendations == null) {
      recommendations = new ArrayList<>();
    }
    recommendations.sort(null);
    return recommendations;
  }

  public void setRecommendations(
      List<Recommendation> recommendations) {
    this.recommendations = recommendations;
  }

  public List<BiomarkerRecommendationShort> getBiomarkerRecommendations() {
    if (biomarkerRecommendations == null) {
      biomarkerRecommendations = new ArrayList<>();
    }
    return biomarkerRecommendations;
  }

  public void setBiomarkerRecommendations(
      List<BiomarkerRecommendationShort> biomarkerRecommendations) {
    this.biomarkerRecommendations = biomarkerRecommendations;
  }

  public AssignedRecommendations getAssignedRecommendations() {
    return assignedRecommendations;
  }

  public void setAssignedRecommendations(
      AssignedRecommendations assignedRecommendations) {
    this.assignedRecommendations = assignedRecommendations;
  }

  public RecommendationCaller getRecommendationCaller() {
    return recommendationCaller;
  }

  public void createAssignableRecommendations(AssignedRecommendationsEnum type) {
    this.assignedRecommendations = new AssignedRecommendations(this.recommendations.stream()
        .map(a -> new ShortRecomendation(a.getId(), a.getOrder_nr(), false))
        .collect(Collectors.toList()), type, EvidenceStateEnum.POSITIVE);
  }

  public void addBiomarkerRecommendationReference(EvidenceBase eb, String username) {
    eb.getReferences().add(new WDB_Reference(null, null,
        ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
        null, null, null, null, null, null, null, null,
        null, null, WDBStateEnum.PENDING, username,
        LocalDateTime.now()));
  }

  public void addBiomarkerRecommendationFindingsEvidence(String user) {
    EvidenceBase eb = new EvidenceBase(EvidenceStateEnum.POSITIVE, "", "",
        new ArrayList<>(),
        getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().size());
    addBiomarkerRecommendationReference(eb, user);
    if (!getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().contains(eb)) {
      getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().add(eb);
    }
  }

  public void addBiomarkerRecommendationGeneralsEvidence(String user) {
    EvidenceBase eb = new EvidenceBase(EvidenceStateEnum.UNKNOWN, "", "",
        new ArrayList<>(),
        getSelectedBiomarkerRecommendationShort().getEvidences().getGenerals().size());
    addBiomarkerRecommendationReference(eb, user);
    getSelectedBiomarkerRecommendationShort().getEvidences().getGenerals().add(eb);
  }

  public RecommendationTrial getSelectedTrial() {
    return selectedTrial;
  }

  public void setSelectedTrial(RecommendationTrial selectedTrial) {
    this.selectedTrial = selectedTrial;
  }

  public List<RecommendationTrial> getRecommendationTrialList() {
    if (recommendationTrialList == null) {
      recommendationTrialList = new ArrayList<>();
    }
    return recommendationTrialList;
  }

  public void setRecommendationTrialList(List<RecommendationTrial> recommendationTrialList) {
    this.recommendationTrialList = recommendationTrialList;
  }

  @PostConstruct
  public void init() {
    biomarkerRecommendations = new ArrayList<>();
    recommendations = new ArrayList<>();
    decreased_recommendations = new ArrayList<>();
  }

  public List<String> getAllNctNumbers(List<RecommendationTrial> trialsList) {
    return trialsList.stream()
        .map(RecommendationTrial::getNct_id)
        .distinct()
        .collect(Collectors.toList());
  }

  public List<String> getAllTrialNames(List<RecommendationTrial> trialsList) {
    return trialsList.stream()
        .map(RecommendationTrial::getTrial)
        .distinct()
        .collect(Collectors.toList());
  }

  public void loadBiomarkerRecommendations(String pid, String username) throws Exception {
    recommendationTrialList = recommendationCaller.getAllTrials();
    this.nctNumbers = getAllNctNumbers(this.recommendationTrialList);
    this.trialNames = getAllTrialNames(this.recommendationTrialList);
    this.selectedTrial = null;
    setBiomarkerRecommendations(recommendationCaller.getBiomarkerRecommendationsShort(pid));
    setRecommendations(recommendationCaller.getRecommendations(pid));
    if (getRecommendations().size() == 0) {
      Recommendation newRec = new Recommendation(pid,
          UUIDv5Generator.nameUUIDFromNamespaceAndString(UUIDv5Generator.NAMESPACE_OID,
              "New recommendation" + LocalDateTime.now()),
          0, 0, -1, "", new DrugExpressionLevel1(), "", "", new ArrayList<>(), true, username);
      getRecommendations().add(newRec);
      recommendationCaller.saveRecommendationShort(newRec);
    }
    setBiomarkerDataList(
        recommendationCaller.getBiomarker(pid).stream().filter(BiomarkerData::getUsed)
            .collect(Collectors.toList()));
    setSelectedBiomarker(null);
    setSelectedBiomarkerRecommendationShort(null);
    setSelectedRecommendation(null);
    setAssignedRecommendations(null);
  }

  public BiomarkerDataTypeEnum getSelectedBiomarkerType() {
    if (this.selectedBiomarker != null) {
      if (this.selectedBiomarker.getBiomarker() != null) {
        return this.selectedBiomarker.getBiomarker().getType();
      } else if (!this.selectedBiomarker.getIbms().isEmpty() && this.selectedBiomarker.getVariants()
          .isEmpty() && this.selectedBiomarker.getCustom().isEmpty()) {
        return BiomarkerDataTypeEnum.IBM;
      } else if (this.selectedBiomarker.getIbms().isEmpty() && !this.selectedBiomarker.getVariants()
          .isEmpty()
          && this.selectedBiomarker.getCustom().isEmpty()) {
        return BiomarkerDataTypeEnum.MBM;
      } else {
        return BiomarkerDataTypeEnum.FREE;
      }
    } else {
      return null;
    }
  }

  public BiomarkerRecommendationShort getBiomarkerRecommendation(UUID recommendation,
      UUID biomarker, String username, String pid) {
    BiomarkerRecommendationShort brs = getBiomarkerRecommendations().stream().filter(
        a -> a.getBiomarker_id().equals(biomarker) && a.getRecommendation_id()
            .equals(recommendation)).findFirst().orElseGet(
        () -> getNewBiomarkerRecommendationShort(recommendation, biomarker, username, pid));
    return brs != null ? brs
        : getNewBiomarkerRecommendationShort(recommendation, biomarker, username, pid);
  }

  public BiomarkerRecommendationShort getNewBiomarkerRecommendationShort(UUID recommendation,
      UUID biomarker, String username, String pid) {
    BiomarkerRecommendationShort bmr = new BiomarkerRecommendationShort(recommendation, biomarker,
        new EvidenceBases(), username, pid);
    getBiomarkerRecommendations().add(bmr);
    return bmr;
  }

  public void deleteBiomarker(BiomarkerData biomarker) {
    getBiomarkerDataList().remove(biomarker);
  }

  public void openSelectedBiomarkerRecommendation(
      BiomarkerRecommendationShort biomarkerRecommendationShort, String user)
      throws CloneNotSupportedException {
    setSelectedBiomarkerForFinding(null);
    setSelectedBiomarkerRecommendationShort(biomarkerRecommendationShort.clone());
    PrimeFaces.current().executeScript(
        "PF('biomarker_recommendation_edit_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void cancelBiomarkerRecommendation() {
    setSelectedBiomarkerRecommendationShort(null);
    PrimeFaces.current().executeScript(
        "PF('biomarker_recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveBiomarkerRecommendation() throws Exception {
    for (EvidenceBase eb : getSelectedBiomarkerRecommendationShort().getEvidences()
        .getReferences()) {
      eb.getReferences().removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
    }
    for (EvidenceBase eb : getSelectedBiomarkerRecommendationShort().getEvidences().getGenerals()) {
      eb.getReferences().removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
    }
    for (EvidenceBase eb : getSelectedBiomarkerRecommendationShort().getEvidences().getFindings()) {
      eb.getReferences().removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
    }
    recommendationCaller.saveBiomarkerRecommendation(getSelectedBiomarkerRecommendationShort());
    biomarkerRecommendations.removeIf(
        a -> a.getBiomarker_id() == selectedBiomarkerRecommendationShort.getBiomarker_id()
            && a.getRecommendation_id()
            == selectedBiomarkerRecommendationShort.getRecommendation_id());
    biomarkerRecommendations.add(selectedBiomarkerRecommendationShort.clone());
    setSelectedBiomarkerRecommendationShort(null);
    setSelectedBiomarkerForFinding(null);
    MessageUtil.get().addInfoMessage("Biomarker Recommendation saved successfully.");
    PrimeFaces.current().executeScript(
        "PF('biomarker_recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void deleteBiomarkerRecommendation() throws Exception {
    recommendationCaller.deleteBiomarkerRecommendation(selectedBiomarkerRecommendationShort);
    biomarkerRecommendations.removeIf(
        a -> a.getBiomarker_id() == selectedBiomarkerRecommendationShort.getBiomarker_id()
            && a.getRecommendation_id()
            == selectedBiomarkerRecommendationShort.getRecommendation_id());
    setSelectedBiomarkerRecommendationShort(null);
    MessageUtil.get().addInfoMessage("Biomarker Recommendation deleted successfully.");
    PrimeFaces.current().executeScript(
        "PF('biomarker_recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void moveRecommendationLeft(Recommendation recommendation) throws Exception {
    int sug_no_left = recommendation.getOrder_nr() - 1;
    for (Recommendation sug : recommendations) {
      if (sug.getOrder_nr() == sug_no_left) {
        sug.setOrder_nr(sug.getOrder_nr() + 1);
        recommendationCaller.saveRecommendationShort(sug);
      }
    }
    recommendation.setOrder_nr(recommendation.getOrder_nr() - 1);
    recommendationCaller.saveRecommendationShort(recommendation);
    recommendations.sort(null);
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  public void openSelectedRecommendation(Recommendation rec) throws CloneNotSupportedException {
    setSelectedRecommendation(rec.clone());
    PrimeFaces.current()
        .executeScript("PF('blockUIWidget').unblock();");
  }

  public List<SelectItem> getBaskets() {
    if (baskets == null) {
      generateBasketOptions();
    }
    return baskets;
  }

  public void setBaskets(List<SelectItem> baskets) {
    this.baskets = baskets;
  }

  private void generateBasketOptions() {
    baskets = new ArrayList<>();
    SelectItemGroup mainBaskets = new SelectItemGroup("Baskets");
    mainBaskets.setSelectItems(new SelectItem[]{
        new SelectItem("Developmental pathways", "Developmental pathways"),
        new SelectItem("Immuntherapie", "Immuntherapie"),
        new SelectItem("Cell cycle", "Cell cycle"),
        new SelectItem("PI3K-AKT-mTOR", "PI3K-AKT-mTOR"),
        new SelectItem("Tyrosine Kinases", "Tyrosine Kinases"),
        new SelectItem("RAF-MEK-ERK", "RAF-MEK-ERK"),
        new SelectItem("DNA damage response", "DNA damage response"),
        new SelectItem("Other", "Other"),
    });
    SelectItemGroup otherBaskets = new SelectItemGroup("Further Recommendations");
    otherBaskets.setSelectItems(new SelectItem[]{
        new SelectItem("Humangenetische Beratung", "Humangenetische Beratung"),
        new SelectItem("Rebiopsie", "Rebiopsie"),
        new SelectItem("Erweiterte Diagnostik mit einem RNA-basierten Fusionspanel",
            "Erweiterte Diagnostik mit einem RNA-basierten Fusionspanel"),
        new SelectItem("Diagnostische oder Histopathologische Reevaluation",
            "Diagnostische oder Histopathologische Reevaluation"),
        new SelectItem("Prognostic Biomarker", "Prognostic Biomarker"),
        new SelectItem("Diagnostic Biomarker", "Diagnostic Biomarker"),
        new SelectItem("Pharmacogenomic Biomarker", "Pharmacogenomic Biomarker"),
        new SelectItem("Keine Empfehlung für eine zielgerichtete Therapie",
            "Keine Empfehlung für eine zielgerichtete Therapie")
    });
    baskets.add(mainBaskets);
    baskets.add(otherBaskets);
  }

  public void moveRecommendationRight(Recommendation recommendation) throws Exception {
    int sug_no_right = recommendation.getOrder_nr() + 1;
    for (Recommendation sug : recommendations) {
      if (sug.getOrder_nr() == sug_no_right) {
        sug.setOrder_nr(sug.getOrder_nr() - 1);
        recommendationCaller.saveRecommendationShort(sug);
      }
    }
    recommendation.setOrder_nr(recommendation.getOrder_nr() + 1);
    recommendationCaller.saveRecommendationShort(recommendation);
    recommendations.sort(null);
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  public void moveEvidenceUp(List<EvidenceBase> evidencebaseslist, EvidenceBase evidencebase) {
    int old_index = evidencebase.getIndex();
    for (EvidenceBase base : evidencebaseslist) {
      if (base.getIndex() == (old_index - 1)) {
        base.setIndex(old_index);
      } else if (base.equals(evidencebase)) {
        base.setIndex(old_index - 1);
      } else {
        base.setIndex(base.getIndex());
      }
    }
  }

  public void moveEvidenceDown(List<EvidenceBase> evidencebaseslist, EvidenceBase evidencebase) {
    int old_index = evidencebase.getIndex();
    for (EvidenceBase base : evidencebaseslist) {
      if (base.getIndex() == (old_index + 1)) {
        base.setIndex(old_index);
      } else if (base.equals(evidencebase)) {
        base.setIndex(old_index + 1);
      } else {
        base.setIndex(base.getIndex());
      }
    }
  }

  public void deleteEvidence(List<EvidenceBase> evidencebaseslist, EvidenceBase evidencebase) {
    int old_index = evidencebase.getIndex();
    for (EvidenceBase base : evidencebaseslist) {
      if (base.getIndex() > old_index && base.getIndex() != 0) {
        base.setIndex(base.getIndex() - 1);
      }
    }
    evidencebaseslist.remove(evidencebase);
  }

  public void addNewRecommendation(String pid, String user) throws Exception {
    int order_no = recommendations.size();
    UUID id = UUIDv5Generator.nameUUIDFromNamespaceAndString(UUIDv5Generator.NAMESPACE_OID,
        LocalDateTime.now() + "Custom biomarker" + user + pid + order_no);
    Recommendation newRec = new Recommendation(pid, id, order_no, 0, -1, "",
        new DrugExpressionLevel1(), "", "", new ArrayList<>(), true, user);
    recommendations.add(newRec);
    recommendationCaller.saveRecommendationShort(newRec);
    setSelectedRecommendation(newRec);
    MessageUtil.get().addInfoMessage("New Recommendation saved successfully.");
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  public void deleteRecommendation(Recommendation rec, String pid, String user) throws Exception {
    int order_no = rec.getOrder_nr();
    recommendationCaller.deleteRecommendation(rec.getId());
    recommendations.remove(rec);
    if (recommendations.size() > 0) {
      for (Recommendation other_rec : recommendations) {
        if (other_rec.getOrder_nr() > order_no) {
          other_rec.setOrder_nr(other_rec.getOrder_nr() - 1);
          recommendationCaller.saveRecommendation(other_rec);
        }
      }
      recommendations.sort(null);
    } else {
      UUID id = UUIDv5Generator.nameUUIDFromNamespaceAndString(UUIDv5Generator.NAMESPACE_OID,
          LocalDateTime.now() + "Custom biomarker" + user + pid + order_no);
      Recommendation newRec = new Recommendation(pid, id, order_no, 0, -1, "",
          new DrugExpressionLevel1(), "", "", new ArrayList<>(), true, user);
      recommendations.add(newRec);
    }
    MessageUtil.get().addInfoMessage("Recommendation deleted successfully.");
    PrimeFaces.current()
        .executeScript("PF('recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public String getName() {
    BiomarkerRecommendationShort usedRecBio = selectedBiomarkerRecommendationShort;
    if (selectedBiomarkerRecommendationShort != null) {
      Recommendation usedRec = recommendations.stream()
          .filter(a -> a.getId().equals(usedRecBio.getRecommendation_id())).findFirst()
          .orElse(null);
      BiomarkerData usedBiomarker = biomarkerDataList.stream()
          .filter(a -> a.getId().equals(usedRecBio.getBiomarker_id())).findFirst().orElse(null);
      return "Recommendation " + (usedRec != null
          ? usedRec.getOrder_nr() + 1 : 0) + ": " + (
          usedBiomarker != null
              ? usedBiomarker.getName() : "");
    }
    return "";
  }

  public void changeBasket(String user) {
    if (selectedRecommendation.getBasket().equals("Humangenetische Beratung")) {
      selectedRecommendation.setFree_text(
          "Aufgrund der Ergebnisse der humangenetischen Analyse (siehe Befund) empfehlen wir eine zeitnahe humangenetische Beratung. Diese kann am NCT Heidelberg (Genetische Poliklinik, Terminvereinbarung: 06221-56 5087, sprechstunde.genetik@med.uni-heidelberg.de), am NCT Dresden (Spezialsprechstunde für Erbliche Tumorerkrankungen, Terminvereinbarung: 0351-458 2891, erbliche.tumorerkrankungen@nct-dresden.de) oder in einer humangenetischen Praxis/Fachabteilung Ihrer Wahl erfolgen.");
    } else if (selectedRecommendation.getBasket().equals("Pharmacogenomic Biomarker")) {
      selectedRecommendation.setFree_text(
          "Aktuelle Empfehlungen der CPIC (https://cpicpgx.org/) in Bezug auf die identifizierten Pharmakogene und den Phänotyp sind zu beachten.");
    }
    markEdited(user);
  }

  public void markEdited(String user) {
    if (!this.selectedRecommendation.isEdited()) {
      this.selectedRecommendation.setEdited(true);
      this.selectedRecommendation.setUser(user);
    }
  }

  public void saveRecommendation() throws Exception {
    if (this.selectedRecommendation != null && this.selectedRecommendation.isEdited()) {
      if (isFurtherRecommendation(this.selectedRecommendation.getBasket())) {
        this.selectedRecommendation.setCumulative_evidence(null);
        this.selectedRecommendation.setFunction(null);
        this.selectedRecommendation.getTrials().clear();
      }
      this.recommendationCaller.saveRecommendation(this.selectedRecommendation);
      String pid = this.selectedRecommendation.getPid();
      setSelectedRecommendation(null);
      this.recommendations = this.recommendationCaller.getRecommendations(pid);
    }
    MessageUtil.get().addInfoMessage("Recommendation saved successfully.");
    PrimeFaces.current()
        .executeScript("PF('recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void cancelRecommendation() {
    setSelectedRecommendation(null);
    PrimeFaces.current()
        .executeScript("PF('recommendation_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void createNewTrial(String user) {
    this.selectedRecommendation.getTrials()
        .add(new RecommendationTrial(UUIDv5Generator.nameUUIDFromNamespaceAndString
            (UUIDv5Generator.NAMESPACE_OID, user + LocalDateTime.now()), null, null, null,
            null, null, user, LocalDateTime.now()));
    markEdited(user);
  }

  public void addTrial(String user) throws CloneNotSupportedException {
    if (this.selectedTrial != null) {
      getSelectedRecommendation().getTrials().add(this.selectedTrial.clone());
      this.selectedTrial = null;
      markEdited(user);
    }
  }

  public void removeTrial(RecommendationTrial trial, String user) {
    this.selectedRecommendation.getTrials().remove(trial);
    markEdited(user);
  }

  public List<RecommendationTrial> completeTrial(String query) {
    return this.recommendationTrialList.stream()
        .filter(trial -> trial.getName().contains(query))
        .collect(Collectors.toList());
  }

  public List<String> completeNctNumber(String query) {
    return complete(this.nctNumbers, query);
  }

  public List<String> completeTrialName(String query) {
    return complete(this.trialNames, query);
  }

  private List<String> complete(List<String> list, String query) {
    String queryLowerCase = query.toLowerCase();
    if (list != null) {
      return list.stream()
          .filter(t -> t.toLowerCase().startsWith(queryLowerCase)).sorted()
          .collect(Collectors.toList());
    } else {
      return new ArrayList<>();
    }
  }

  public void copyToAssignedRecommendations(WDB_BiomarkerDescription biomarkerDescription,
      String user) {
    try {
      EvidenceStateEnum assignedEvidenceState = getAssignedRecommendations().getEvidence_state();

      // loop through assigned recommendations
      for (ShortRecomendation recommendation : getAssignedRecommendations().getRecommendations()) {
        if (recommendation.getSelected()) {
          WDB_BiomarkerDescription clonedBiomarkerDescription = (WDB_BiomarkerDescription) biomarkerDescription.clone();
          // get according biomarker recommendation
          BiomarkerRecommendationShort biomarkerRecommendation = getBiomarkerRecommendation(
              recommendation.getRecommendation_id(), getSelectedBiomarker().getId(), user,
              getSelectedBiomarker().getPid());

          EvidenceBase reference = getEvidenceBaseByBiomarkerDescription(clonedBiomarkerDescription,
              assignedEvidenceState,
              biomarkerRecommendation.getEvidences().getReferences().size());
          if (reference != null && !biomarkerRecommendation.getEvidences().getReferences()
              .contains(reference)) {
            biomarkerRecommendation.getEvidences().getReferences().add(reference);
          }

          List<EvidenceBase> findings = getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null) != null ? Objects.requireNonNull(getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null)).getEvidenceBases() : null;
          if (findings != null && findings.size() > 0) {
            for (EvidenceBase f : findings) {
              if (f != null && !biomarkerRecommendation.getEvidences().getFindings().contains(f)) {
                f.setIndex(biomarkerRecommendation.getEvidences().getFindings().size());
                biomarkerRecommendation.getEvidences().getFindings().add(f);
              }
            }
          }
          recommendationCaller.saveBiomarkerRecommendation(biomarkerRecommendation);
        }
      }
    } catch (Exception e) {
      //ToDo Error Handling
    }

    PrimeFaces.current()
        .executeScript("PF('assign_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void copyToAssignedRecommendations(WDB_DrugInformation drugInformation, String user) {
    try {
      EvidenceStateEnum assignedEvidenceState = getAssignedRecommendations().getEvidence_state();
      // loop through assigned recommendations
      for (ShortRecomendation recommendation : getAssignedRecommendations().getRecommendations()) {
        if (recommendation.getSelected()) {
          WDB_DrugInformation clonedDrugInformation = (WDB_DrugInformation) drugInformation.clone();
          // get according biomarker recommendation
          BiomarkerRecommendationShort biomarkerRecommendation = getBiomarkerRecommendation(
              recommendation.getRecommendation_id(), getSelectedBiomarker().getId(), user,
              getSelectedBiomarker().getPid());
          EvidenceBase reference = getEvidenceBaseByDrugInformation(clonedDrugInformation,
              assignedEvidenceState,
              biomarkerRecommendation.getEvidences().getReferences().size());
          if (reference != null && !biomarkerRecommendation.getEvidences().getReferences()
              .contains(reference)) {
            biomarkerRecommendation.getEvidences().getReferences().add(reference);
          }
          List<EvidenceBase> findings = getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null) != null ? Objects.requireNonNull(getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null)).getEvidenceBases() : null;
          if (findings != null && findings.size() > 0) {
            for (EvidenceBase f : findings) {
              if (f != null && !biomarkerRecommendation.getEvidences().getFindings().contains(f)) {
                f.setIndex(biomarkerRecommendation.getEvidences().getFindings().size());
                biomarkerRecommendation.getEvidences().getFindings().add(f);
              }
            }
          }
          recommendationCaller.saveBiomarkerRecommendation(biomarkerRecommendation);
        }
      }
    } catch (Exception e) {
      //ToDo Error Handling
    }
    PrimeFaces.current()
        .executeScript("PF('assign_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void copyToAssignedRecommendations(WDB_PharmacogenomicRecommendation pharmacogenomic,
      String user) {
    try {
      EvidenceStateEnum assignedEvidenceState = getAssignedRecommendations().getEvidence_state();
      // loop through assigned recommendations
      for (ShortRecomendation recommendation : getAssignedRecommendations().getRecommendations()) {
        if (recommendation.getSelected()) {
          WDB_PharmacogenomicRecommendation pharmacogenomicClone = (WDB_PharmacogenomicRecommendation) pharmacogenomic.clone();
          // get according biomarker recommendation
          BiomarkerRecommendationShort biomarkerRecommendation = getBiomarkerRecommendation(
              recommendation.getRecommendation_id(), getSelectedBiomarker().getId(), user,
              getSelectedBiomarker().getPid());
          EvidenceBase reference = getEvidenceBaseByPharmacogenomic(pharmacogenomicClone,
              assignedEvidenceState,
              biomarkerRecommendation.getEvidences().getReferences().size());
          if (reference != null && !biomarkerRecommendation.getEvidences().getReferences()
              .contains(reference)) {
            biomarkerRecommendation.getEvidences().getReferences().add(reference);
          }
          List<EvidenceBase> findings = getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null) != null ? Objects.requireNonNull(getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null)).getEvidenceBases() : null;
          if (findings != null && findings.size() > 0) {
            for (EvidenceBase f : findings) {
              if (f != null && !biomarkerRecommendation.getEvidences().getFindings().contains(f)) {
                f.setIndex(biomarkerRecommendation.getEvidences().getFindings().size());
                biomarkerRecommendation.getEvidences().getFindings().add(f);
              }
            }
          }
          recommendationCaller.saveBiomarkerRecommendation(biomarkerRecommendation);
        }
      }
    } catch (Exception e) {
      //ToDo Error Handling
    }
    PrimeFaces.current()
        .executeScript("PF('assign_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void copyToAssignedRecommendations(WDB_EffectInformation effectInformation, String user) {
    try {
      EvidenceStateEnum assignedEvidenceState = getAssignedRecommendations().getEvidence_state();
      // loop through assigned recommendations
      for (ShortRecomendation recommendation : getAssignedRecommendations().getRecommendations()) {
        if (recommendation.getSelected()) {
          WDB_EffectInformation clonedEffectInformation = (WDB_EffectInformation) effectInformation.clone();
          // get according biomarker recommendation
          BiomarkerRecommendationShort biomarkerRecommendation = getBiomarkerRecommendation(
              recommendation.getRecommendation_id(), getSelectedBiomarker().getId(), user,
              getSelectedBiomarker().getPid());
          EvidenceBase reference = getEvidenceBaseByEffectInformation(clonedEffectInformation,
              assignedEvidenceState,
              biomarkerRecommendation.getEvidences().getReferences().size());
          if (reference != null && !biomarkerRecommendation.getEvidences().getReferences()
              .contains(reference)) {
            biomarkerRecommendation.getEvidences().getReferences().add(reference);
          }
          List<EvidenceBase> findings = getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null) != null ? Objects.requireNonNull(getBiomarkerDataList().stream()
              .filter(a -> a.getId().equals(biomarkerRecommendation.getBiomarker_id())).findFirst()
              .orElse(null)).getEvidenceBases() : null;
          if (findings != null && findings.size() > 0) {
            for (EvidenceBase f : findings) {
              if (f != null && !biomarkerRecommendation.getEvidences().getFindings().contains(f)) {
                f.setIndex(biomarkerRecommendation.getEvidences().getFindings().size());
                biomarkerRecommendation.getEvidences().getFindings().add(f);
              }
            }
          }
          recommendationCaller.saveBiomarkerRecommendation(biomarkerRecommendation);
        }
      }
    } catch (Exception e) {
      //ToDo Error Handling
    }
    PrimeFaces.current()
        .executeScript("PF('assign_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public BiomarkerData getSelectedBiomarkerForFinding() {
    return selectedBiomarkerForFinding;
  }

  public void setSelectedBiomarkerForFinding(
      BiomarkerData selectedBiomarkerForFinding) {
    this.selectedBiomarkerForFinding = selectedBiomarkerForFinding;
  }

  public void addBiomarkerRecommendationFindingsEvidenceFromSelectedBiomarker(String user) {
    List<EvidenceBase> findings = getSelectedBiomarkerForFinding().getEvidenceBases();
    for (EvidenceBase f : findings) {
      if (!getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().contains(f)) {
        f.setIndex(getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().size());
        getSelectedBiomarkerRecommendationShort().getEvidences().getFindings().add(f);
      }
    }
    setSelectedBiomarkerForFinding(null);
  }

  public List<BiomarkerDataHistory> getBiomarkerHistory(UUID biomarkerId) {
    List<BiomarkerDataHistory> history = recommendationCaller.getBiomarkerHistory(biomarkerId);
    history.sort(null);
    return history;
  }

  public EvidenceBase getEvidenceBaseByDrugInformation(WDB_DrugInformation drugInfo,
      EvidenceStateEnum assignedEvidenceState, int new_index) {
    return new EvidenceBase(assignedEvidenceState, drugInfo.getEvidence_text(),
        drugInfo.getLevel_of_evidence(), drugInfo.getReferences(),
        drugInfo.getOrigin_id_readable() != null ? drugInfo.getOrigin_id_readable().toString()
            : null,
        drugInfo.getOrigin_id_readable() != null ? EvidenceBaseSourceTypeEnum.DRUG_ID
            : null, new_index);
  }

  public EvidenceBase getEvidenceBaseByPharmacogenomic(
      WDB_PharmacogenomicRecommendation pharmacogenomic,
      EvidenceStateEnum assignedEvidenceState, int new_index) {
    return new EvidenceBase(assignedEvidenceState, pharmacogenomic.getRecommendation(),
        pharmacogenomic.getLevel_of_evidence(), pharmacogenomic.getReferences(),
        pharmacogenomic.getOrigin_id_readable() != null ? pharmacogenomic.getOrigin_id_readable()
            .toString()
            : null,
        pharmacogenomic.getOrigin_id_readable() != null
            ? EvidenceBaseSourceTypeEnum.PHARMACOGENOMIC_ID
            : null, new_index);
  }

  public EvidenceBase getEvidenceBaseByEffectInformation(WDB_EffectInformation effectInfo,
      EvidenceStateEnum assignedEvidenceState, int new_index) {
    return new EvidenceBase(assignedEvidenceState, effectInfo.getFullEffect(),
        effectInfo.getLevel_of_evidence(), effectInfo.getReferences(),
        effectInfo.getOrigin_id_readable() != null ? effectInfo.getOrigin_id_readable().toString()
            : null,
        effectInfo.getOrigin_id_readable() != null ? EvidenceBaseSourceTypeEnum.BEA_ID
            : null, new_index);
  }

  public EvidenceBase getEvidenceBaseByBiomarkerDescription(
      WDB_BiomarkerDescription biomarkerDescription,
      EvidenceStateEnum assignedEvidenceState, int new_index) {
    return new EvidenceBase(assignedEvidenceState, biomarkerDescription.getDescription(),
        biomarkerDescription.getLevel_of_evidence(),
        biomarkerDescription.getReferences(), biomarkerDescription.getOrigin_id_readable() != null
        ? biomarkerDescription.getOrigin_id_readable().toString() : null,
        biomarkerDescription.getOrigin_id_readable() != null
            ? EvidenceBaseSourceTypeEnum.DESCRIPTION_ID : null, new_index);
  }

  public void cancelAssignedRecommendations() {
    setAssignedRecommendations(null);
    PrimeFaces.current()
        .executeScript("PF('assign_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public boolean isFurtherRecommendation(String basket) {
    return basket.equals("Humangenetische Beratung") || basket.equals("Rebiopsie") ||
        basket.equals("Erweiterte Diagnostik mit einem RNA-basierten Fusionspanel") ||
        basket.equals("Diagnostische oder Histopathologische Reevaluation") ||
        basket.equals("Prognostic Biomarker") || basket.equals("Diagnostic Biomarker")
        || basket.equals("Keine Empfehlung für eine zielgerichtete Therapie");
  }

  public Recommendation getRecommendationByID(UUID recommendation) {
    return recommendations.stream().filter(e -> e.getId().equals(recommendation)).findFirst()
        .orElse(null);
  }

  public String getRecommendationStringByID(UUID recommendation) {
    Recommendation rec = getRecommendationByID(recommendation);
    if (rec != null) {
      if (isFurtherRecommendation(rec.getBasket()) || rec.getFunction() == null || rec.getFunction()
          .getOutput().isEmpty()) {
        return rec.getBasket();
      } else {
        return rec.getBasket() + ": " + rec.getFunction().getOutput() + " ("
            + rec.getCumulative_evidence() + ")";
      }
    } else {
      return "";
    }
  }
}


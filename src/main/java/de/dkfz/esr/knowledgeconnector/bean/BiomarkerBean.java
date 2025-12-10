package de.dkfz.esr.knowledgeconnector.bean;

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

import de.dkfz.esr.kc_dto.biomarker.Biomarker;
import de.dkfz.esr.kc_dto.biomarker.ClinicalParameter;
import de.dkfz.esr.kc_dto.biomarker.Diagnosis;
import de.dkfz.esr.kc_dto.biomarker.IBiomarkerType;
import de.dkfz.esr.kc_dto.biomarker.Morphology;
import de.dkfz.esr.kc_dto.biomarker.OtherBiomarker;
import de.dkfz.esr.kc_dto.biomarker.PharmacogenomicRecommendation;
import de.dkfz.esr.kc_dto.biomarker.PharmacogenomicResult;
import de.dkfz.esr.kc_dto.biomarker.TopArt;
import de.dkfz.esr.kc_dto.comparator.BiomarkerNameComparator;
import de.dkfz.esr.kc_dto.enums.BiomarkerDataTypeEnum;
import de.dkfz.esr.kc_dto.enums.BiomarkerMessageTypeEnum;
import de.dkfz.esr.kc_dto.enums.BiomarkerStateEnum;
import de.dkfz.esr.kc_dto.enums.DrugTypeEnum;
import de.dkfz.esr.kc_dto.enums.WDBStateEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugExpressionLevel1;
import de.dkfz.esr.kc_dto.kdb.WDB_Drug;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.kc_dto.kdb.WDB_Reference;
import de.dkfz.esr.knowledgeconnector.caller.BiomarkerCaller;
import de.dkfz.esr.knowledgeconnector.config.KC_ControlElements;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.component.tabview.TabView;
import org.primefaces.event.TabChangeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class BiomarkerBean implements Serializable {

  private final Logger logger = LoggerFactory.getLogger(BiomarkerBean.class);
  private final KC_ControlElements control_elements_config = ServerConfig.get()
      .getKnowledgeconnector().getControl_elements();
  @Inject
  private FilterBean filterBean;
  private List<Biomarker> filterdPGBM;
  private Biomarker dialogBiomarker;
  private WDB_PharmacogenomicRecommendation selectedWDB_PharmacogenomicRecommendation;
  private List<Biomarker> pgbm;

  private List<Biomarker> filteredPGBM;
  private List<Biomarker> filteredOBM;
  private List<Biomarker> filteredIBM;
  private List<Biomarker> filteredMBM;

  public List<Biomarker> getFilteredIBM() {
    return filteredIBM;
  }

  public void setFilteredIBM(List<Biomarker> filteredIBM) {
    this.filteredIBM = filteredIBM;
  }

  public List<Biomarker> getFilteredMBM() {
    return filteredMBM;
  }

  public void setFilteredMBM(List<Biomarker> filteredMBM) {
    this.filteredMBM = filteredMBM;
  }

  public List<Biomarker> getFilteredOBM() {
    return filteredOBM;
  }

  public void setFilteredOBM(List<Biomarker> filteredOBM) {
    this.filteredOBM = filteredOBM;
  }

  public List<Biomarker> getFilteredPGBM() {
    return filteredPGBM;
  }

  public void setFilteredPGBM(List<Biomarker> filteredPGBM) {
    this.filteredPGBM = filteredPGBM;
  }

  public KC_ControlElements getControl_elements_config() {
    return control_elements_config;
  }

  public List<Biomarker> getFilterdPGBM() {
    return filterdPGBM;
  }

  public void setFilterdPGBM(List<Biomarker> filterdPGBM) {
    this.filterdPGBM = filterdPGBM;
  }

  public Biomarker getDialogBiomarker() {
    return dialogBiomarker;
  }

  public void setDialogBiomarker(Biomarker dialogBiomarker) {
    this.dialogBiomarker = dialogBiomarker;
  }

  public void preparePharmacogenomicParameterDialog(Biomarker biomarker) {
    this.dialogBiomarker = biomarker;
    PrimeFaces.current().executeScript(
        "PF('pharmacogenomic_biomarker_parameter_dialog').show();PF('blockUIWidget').unblock();");
  }

  public WDB_PharmacogenomicRecommendation getSelectedWDB_PharmacogenomicRecommendation() {
    return selectedWDB_PharmacogenomicRecommendation;
  }

  public void setSelectedWDB_PharmacogenomicRecommendation(
      WDB_PharmacogenomicRecommendation selectedWDB_PharmacogenomicRecommendation) {
    this.selectedWDB_PharmacogenomicRecommendation = selectedWDB_PharmacogenomicRecommendation;
  }

  public void openPharmacogenomicDialog(WDB_PharmacogenomicRecommendation recommendation,
      Biomarker biomarker,
      String user) throws ESRException {
    try {
      WDB_PharmacogenomicRecommendation wdbPharmacogenomicRecommendation = (WDB_PharmacogenomicRecommendation) recommendation.clone();
      wdbPharmacogenomicRecommendation.getReferences().add(new WDB_Reference(null, null,
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0),
          null, null, null, null, null, null, null,
          null, null, null, WDBStateEnum.PENDING, user, LocalDateTime.now()));
      setSelectedWDB_PharmacogenomicRecommendation(wdbPharmacogenomicRecommendation);
      getSelectedWDB_PharmacogenomicRecommendation().setOld_recommendation(
          getSelectedWDB_PharmacogenomicRecommendation().getRecommendation());
      getSelectedWDB_PharmacogenomicRecommendation().setNewVersion(true);
      getSelectedWDB_PharmacogenomicRecommendation().setDrug(null);
      biomarker.setShowDetails(true);
      PrimeFaces.current().executeScript(
          "PF('pharmacogenomic_biomarker_dialog').show();PF('blockUIWidget').unblock();");
    } catch (CloneNotSupportedException c) {
      throw new ESRException("Can not copy biomarker", c);
    }
  }

  public void openPharmacogenomicMoreInfoDialog(WDB_PharmacogenomicRecommendation recommendation)
      throws ESRException {
    try {
      setSelectedWDB_PharmacogenomicRecommendation(
          (WDB_PharmacogenomicRecommendation) recommendation.clone());
      getSelectedWDB_PharmacogenomicRecommendation().setOld_recommendation(
          getSelectedWDB_PharmacogenomicRecommendation().getRecommendation());
      getSelectedWDB_PharmacogenomicRecommendation().setNewVersion(true);
      getSelectedWDB_PharmacogenomicRecommendation().setDrug(null);
      PrimeFaces.current().executeScript(
          "PF('pharmacogenomic_more_info_dialog').show();PF('blockUIWidget').unblock();");
    } catch (CloneNotSupportedException c) {
      throw new ESRException("Can not copy biomarker", c);
    }
  }

  public void preparePharmacogenomicAsBockDialog(PharmacogenomicRecommendation recommendation,
      Biomarker biomarker, String user) throws ESRException {
    if (biomarker.getPharmacogenomic() != null) {
      WDB_PharmacogenomicRecommendation new_bock = new WDB_PharmacogenomicRecommendation(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), user, "",
          WDBStateEnum.PENDING, recommendation.getKnowledgebase(), LocalDateTime.now(), user,
          LocalDateTime.now(), null, false, new ArrayList<>(),
          biomarker.getPharmacogenomic().getGene(),
          biomarker.getPharmacogenomic().getHarmonized_genotype(),
          biomarker.getPharmacogenomic().getHarmonized_phenotype(),
          new WDB_Drug(DrugTypeEnum.DRUG, recommendation.getDrug()), new DrugExpressionLevel1(),
          "", null, null, null, null
      );
      new_bock.getReferences().add(new WDB_Reference("",
          "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "", "",
          "",
          "", "", null, null, null, null,
          "", WDBStateEnum.PENDING, user,
          LocalDateTime.now()));
      new_bock.getReferences().add(new WDB_Reference("",
          "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "", "",
          "",
          "", "", null, null, null, null,
          "", WDBStateEnum.PENDING, user,
          LocalDateTime.now()));
      new_bock.setOld_recommendation(recommendation.getRecommendation());
      new_bock.setNewVersion(false);

      setSelectedWDB_PharmacogenomicRecommendation(new_bock);
      biomarker.setShowDetails(true);
      PrimeFaces.current().executeScript(
          "PF('pharmacogenomic_biomarker_as_bock_dialog').show();PF('blockUIWidget').unblock();");
    } else {
      throw new ESRException("Biomarker is not of type pharmacogenomic");
    }
  }

  public void addWDBPharmacogenomicRecommendationReference(String user) {
    getSelectedWDB_PharmacogenomicRecommendation().getReferences()
        .add(getSelectedWDB_PharmacogenomicRecommendation().getReferences().size(),
            new WDB_Reference("",
                "", ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0), "",
                "",
                "",
                "", "", null, null, null, null,
                "", WDBStateEnum.PENDING, user,
                LocalDateTime.now()));
    PrimeFaces.current().executeScript(
        "PF('wdb_rec_tab_view_drug').select(" + (
            getSelectedWDB_PharmacogenomicRecommendation().getReferences().size() - 1)
            + ");");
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

  public void savePharmacogenomicRecommendation(String user) throws ESRException {
    List<String> samples = getPgbm().stream().map(Biomarker::getSample).distinct()
        .collect(Collectors.toList());
    if (getSelectedWDB_PharmacogenomicRecommendation().isEdited()
        || getSelectedWDB_PharmacogenomicRecommendation().getReferences().stream()
        .anyMatch(WDB_Reference::isEdited)) {
      getSelectedWDB_PharmacogenomicRecommendation().getReferences()
          .removeIf(b -> b.getReference() == null || b.getReference().isEmpty());
      if (getSelectedWDB_PharmacogenomicRecommendation().isNewVersion()) {
        setSelectedWDB_PharmacogenomicRecommendation(
            getSelectedWDB_PharmacogenomicRecommendation().getNewVersion(user,
                ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      } else {
        getSelectedWDB_PharmacogenomicRecommendation().setUser(user);
        getSelectedWDB_PharmacogenomicRecommendation().setKnowledgebase(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
        getSelectedWDB_PharmacogenomicRecommendation().setDate(LocalDateTime.now());
      }
      getSelectedWDB_PharmacogenomicRecommendation().setLevel_of_evidence_source(
          ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0));
      getSelectedWDB_PharmacogenomicRecommendation().getReferences()
          .forEach(a -> a.setLevel_of_evidence_source(
              ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)));
      getSelectedWDB_PharmacogenomicRecommendation().setSimpleEvidenceLevel(
          getSelectedWDB_PharmacogenomicRecommendation().getHighestEvidenceLevelFromReferences());

      biomarkerCaller.savePharmacogenomicInBoCKbase(getSelectedWDB_PharmacogenomicRecommendation());
      setSelectedWDB_PharmacogenomicRecommendation(null);
      if (getSelectedPGBiomarker() != null) {
        loadExternalPGBM(getSelectedPGBiomarker().getPid());
        filterPGDB(samples);
      }
      MessageUtil.get().addInfoMessage("Recommendation saved successfully.");
    }

    /* Dieses Skript darf nur nach der Methode ausgeführt werden. Die onComplete Methode würde es sonst auch bei gescheiterter validierung ausführen */
    PrimeFaces.current().executeScript("PF('pharmacogenomic_biomarker_as_bock_dialog').hide();"
        + "PF('pharmacogenomic_biomarker_dialog').hide();");
  }
  public void deletePharmacogenomicRecommendationAsBoCK(String username) throws Exception {
    List<String> samples = getPgbm().stream().map(Biomarker::getSample)
        .collect(Collectors.toList());
    String pid = getSelectedPGBiomarker().getPid();

    getSelectedWDB_PharmacogenomicRecommendation().setUser(username);
    getSelectedWDB_PharmacogenomicRecommendation().setDate(LocalDateTime.now());
    getSelectedWDB_PharmacogenomicRecommendation().setState(WDBStateEnum.DELETED);
    WDB_PharmacogenomicRecommendation rec = biomarkerCaller.savePharmacogenomicInBoCKbase(
        getSelectedWDB_PharmacogenomicRecommendation());
    getSelectedPGBiomarker().getPharmacogenomic().getWdb_recommendations().remove(rec);
    setSelectedWDB_PharmacogenomicRecommendation(null);
    setSelectedWDB_PharmacogenomicRecommendation(null);

    loadExternalPGBM(pid);
    filterPGDB(samples);
    MessageUtil.get().addInfoMessage("Pharmacogenomic BoCK deleted successfully.");
  }

  private List<Biomarker> ibm;
  private List<Biomarker> mbm;

  public void cancelPharmacogenomicRecommendationAsBoCK() {
    if (getSelectedPGBiomarker() != null) {
      getSelectedPGBiomarker().setShowDetails(false);
    }
    setSelectedWDB_PharmacogenomicRecommendation(null);
  }
  public void markWDB_PharmacogenomicRecommendationEdited(WDB_PharmacogenomicRecommendation rec) {
    rec.setEdited(true);
  }

  public List<Biomarker> getPgbm() {
    if (pgbm == null) {
      pgbm = new ArrayList<>();
    }
    pgbm.sort(new BiomarkerNameComparator());
    return pgbm;
  }

  public void setPgbm(List<Biomarker> pgbm) {
    this.pgbm = pgbm;
  }

  private List<Biomarker> other_biomarker;

  public void filterOBM(List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();

    if (getOther_biomarker() != null) {
      if (filterBean.getFilterValues().get("other_biomarker_filter") != null) {
        String filtervalue = (String) filterBean.getFilterValues().get("other_biomarker_filter");
        setFilteredOBM(getOther_biomarker().stream()
            .filter(
                a -> getControl_elements_config().getBiomarker().getUsed_groups()
                    .contains(a.getBiomarker_group())
                    && getControl_elements_config().getBiomarker().getUsed_types()
                    .contains(a.getSub_type())
            )
            .filter(
                a -> a.getSample() == null || selectedBioSamples.size() == 0
                    || selectedBioSamples.contains(a.getSample()))
            .filter(a -> filtervalue.isEmpty() || (a.getBiomarker().contains(filtervalue)
                || a.getBiomarker_group().contains(filtervalue)
                || a.getSample().contains(filtervalue)
            ))
            .collect(Collectors.toList()));
      } else {
        setFilteredOBM(getOther_biomarker().stream().filter(
                a -> getControl_elements_config().getBiomarker().getUsed_groups()
                    .contains(a.getBiomarker_group())
                    && getControl_elements_config().getBiomarker().getUsed_types()
                    .contains(a.getSub_type())
            )
            .filter(a -> a.getSample() == null || selectedBioSamples.size() == 0
                || selectedBioSamples.contains(a.getSample()))
            .collect(Collectors.toList()));
      }
    } else {
      setFilteredOBM(new ArrayList<>());
    }
  }

  public void filterIBM(List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();
    if (getIbm() != null) {
      if (filterBean.getFilterValues().get("ibm_filter") != null) {
        String filtervalue = (String) filterBean.getFilterValues().get("ibm_filter");
        setFilteredIBM(getIbm().stream()
            .filter(
                a -> selectedBioSamples.isEmpty() || selectedBioSamples.contains(a.getSample()))
            .filter(a -> filtervalue.isEmpty() || (a.getBiomarker().contains(filtervalue)
                || a.getBiomarker_group().contains(filtervalue)
                || a.getPharmacogenomic().getAllRecommendationsString().contains(filtervalue)
                || a.getSample().contains(filtervalue)
            ))
            .collect(Collectors.toList()));
      } else {
        setFilteredIBM(getIbm().stream().filter(
                a -> selectedBioSamples.isEmpty() || selectedBioSamples.contains(a.getSample()))
            .collect(Collectors.toList()));
      }
    } else {
      setFilteredIBM(new ArrayList<>());
    }
  }

  public void filterMBM(List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();
    if (getMbm() != null) {
      if (filterBean.getFilterValues().get("ibm_filter") != null) {
        String filtervalue = (String) filterBean.getFilterValues().get("mbm_filter");
        setFilteredMBM(getMbm().stream()
            .filter(
                a -> selectedBioSamples.size() == 0 || selectedBioSamples.contains(a.getSample()))
            .filter(a -> filtervalue.isEmpty() || (a.getBiomarker().contains(filtervalue)
                || a.getBiomarker_group().contains(filtervalue)
                || a.getPharmacogenomic().getAllRecommendationsString().contains(filtervalue)
                || a.getSample().contains(filtervalue)
            ))
            .collect(Collectors.toList()));
      } else {
        setFilteredMBM(getMbm().stream().filter(
                a -> selectedBioSamples.size() == 0 || selectedBioSamples.contains(a.getSample()))
            .collect(Collectors.toList()));
      }
    } else {
      setFilteredMBM(new ArrayList<>());
    }
  }

  public void filterPGDB(List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();

    if (getPgbm() != null) {
      if (filterBean.getFilterValues().get("pharmacogenomic_filter") != null) {
        String filtervalue = (String) filterBean.getFilterValues().get("pharmacogenomic_filter");
        setFilteredPGBM(getPgbm().stream()
            .filter(
                a -> selectedBioSamples.size() == 0 || selectedBioSamples.contains(a.getSample()))
            .filter(a -> filtervalue.isEmpty() || (
                a.getBiomarker().toLowerCase().contains(filtervalue.toLowerCase())
                    || a.getBiomarker_group().toLowerCase().toLowerCase()
                    .contains(filtervalue.toLowerCase())
                    || a.getPharmacogenomic().getAllRecommendationsString().toLowerCase()
                    .contains(filtervalue.toLowerCase())
                    || a.getSample().toLowerCase().contains(filtervalue.toLowerCase())
            ))
            .collect(Collectors.toList()));
      } else {
        setFilteredPGBM(getPgbm().stream().filter(
                a -> selectedBioSamples.size() == 0 || selectedBioSamples.contains(a.getSample()))
            .collect(Collectors.toList()));
      }
    } else {
      setFilterdPGBM(new ArrayList<>());
    }
  }

  private BiomarkerCaller biomarkerCaller;

  public Logger getLogger() {
    return logger;
  }

  public List<Biomarker> getIbm() {
    if (ibm == null) {
      ibm = new ArrayList<>();
    }
    ibm.sort(new BiomarkerNameComparator());
    return ibm;
  }

  public List<Biomarker> getSortedIbm() {
    return getIbm().stream().sorted().collect(Collectors.toList());
  }

  public void setIbm(List<Biomarker> ibm) {
    this.ibm = ibm;
  }

  public List<Biomarker> getMbm() {
    if (mbm == null) {
      mbm = new ArrayList<>();
    }
    mbm.sort(new BiomarkerNameComparator());
    return mbm;
  }

  public void setMbm(List<Biomarker> mbm) {
    this.mbm = mbm;
  }

  public List<Biomarker> getOther_biomarker() {
    if (other_biomarker == null) {
      other_biomarker = new ArrayList<>();
    }
    other_biomarker.sort(new BiomarkerNameComparator());
    return other_biomarker;
  }

  public void setOther_biomarker(List<Biomarker> other_biomarker) {
    this.other_biomarker = other_biomarker;
  }

  public Biomarker getSelectedPGBiomarker() {
    return getPgbm().stream().filter(Biomarker::isShowDetails).findFirst().orElse(null);
  }

  public Biomarker getSelectedMBiomarker() {
    return getMbm().stream().filter(Biomarker::isShowDetails).findFirst().orElse(null);
  }

  public Biomarker getSelectedIBiomarker() {
    return getIbm().stream().filter(Biomarker::isShowDetails).findFirst().orElse(null);
  }

  public Biomarker getSelectedOtherBiomarker() {
    return getOther_biomarker().stream().filter(Biomarker::isShowDetails).findFirst().orElse(null);
  }

  public void loadSelectedBiomarkerDetails(Biomarker biomarker) throws ESRException {
    if (biomarker.getBiomarker_data() == null) {
      biomarker = loadBiomarkerDetails(biomarker);
    }
    biomarker.setShowDetails(true);
  }

  public Biomarker getSelectedBiomarkerByType(BiomarkerDataTypeEnum type) {
    switch (type) {
      case MBM:
        return getSelectedMBiomarker();
      case IBM:
        return getSelectedIBiomarker();
      case PGBM:
        return getSelectedPGBiomarker();
      case OBM:
      case FREE:
      default:
        return getSelectedOtherBiomarker();
    }
  }

  public Biomarker loadBiomarkerDetails(Biomarker biomarker) throws ESRException {
    try {
      CompletableFuture<Biomarker> biomarker_data = CompletableFuture.supplyAsync(
          () -> {
            try {
              return this.biomarkerCaller.loadBiomarkerDetails(biomarker);
            } catch (ESRException e) {
              throw new RuntimeException(e);
            }
          });
      CompletableFuture<Biomarker> biomarker_comments = CompletableFuture.supplyAsync(
          () -> {
            try {
              return this.biomarkerCaller.loadBiomarkerComments(biomarker);
            } catch (ESRException e) {
              throw new RuntimeException(e);
            }
          });
      CompletableFuture<Biomarker> biomarker_history = CompletableFuture.supplyAsync(
          () -> {
            try {
              return this.biomarkerCaller.loadBiomarkerHistory(biomarker);
            } catch (ESRException e) {
              throw new RuntimeException(e);
            }
          });
      CompletableFuture<Void> allDoneFuture = CompletableFuture.allOf(
          biomarker_data, biomarker_comments, biomarker_history);
      allDoneFuture.get();
      biomarker.setBiomarker_data(biomarker_data.get().getBiomarker_data());
      biomarker.setDiscussion(biomarker_comments.get().getDiscussion());
      biomarker.setBiomarker_history(biomarker_history.get().getBiomarker_history());

    } catch (RuntimeException | ExecutionException | InterruptedException e) {
      throw new ESRException("Error loading biomarker details.", e);
    }
    return biomarker;
  }

  public List<String> getSamplesFromBiomarker(List<String> selectedSamples,
      BiomarkerDataTypeEnum type) {
    List<String> samples = new ArrayList<>();
    if (type == null) {
      samples.addAll(ibm.stream().map(Biomarker::getSample).distinct().filter(
          selectedSamples::contains).collect(Collectors.toList()));
      samples.addAll(mbm.stream().map(Biomarker::getSample).distinct().filter(
          selectedSamples::contains).collect(Collectors.toList()));
      samples.addAll(pgbm.stream().map(Biomarker::getSample).distinct().filter(
          selectedSamples::contains).collect(Collectors.toList()));
      samples.addAll(other_biomarker.stream().map(Biomarker::getSample).distinct().filter(
          selectedSamples::contains).collect(Collectors.toList()));
    } else {
      switch (type) {
        case OBM:
          samples.addAll(other_biomarker.stream().map(Biomarker::getSample).distinct().filter(
              selectedSamples::contains).collect(Collectors.toList()));
          break;
        case IBM:
          samples.addAll(ibm.stream().map(Biomarker::getSample).distinct().filter(
              selectedSamples::contains).collect(Collectors.toList()));
          break;
        case MBM:
          samples.addAll(mbm.stream().map(Biomarker::getSample).distinct().filter(
              selectedSamples::contains).collect(Collectors.toList()));
          break;
        case PGBM:
          samples.addAll(pgbm.stream().map(Biomarker::getSample).distinct().filter(
              selectedSamples::contains).collect(Collectors.toList()));
          break;
      }
    }
    samples = samples.stream().distinct().sorted().collect(Collectors.toList());
    samples.add(0, "Data without sample");
    return samples;
  }

  public List<Biomarker> getPGBMBySample(List<String> samples) {
    return samples != null && samples.size() > 0 ? getPgbm().stream()
        .filter(a -> samples.contains(a.getSample())).collect(
            Collectors.toList()) : getPgbm();
  }

  public List<Biomarker> getMBMBySample(List<String> samples) {
    return samples != null && samples.size() > 0 ? getMbm().stream()
        .filter(a -> samples.contains(a.getSample())).collect(
            Collectors.toList()) : getMbm();
  }

  public List<Biomarker> getIBMBySample(List<String> samples) {
    return samples != null && samples.size() > 0 ? getSortedIbm().stream()
        .filter(a -> samples.contains(a.getSample())).collect(
            Collectors.toList()) : getIbm();
  }

  public List<Biomarker> getOtherBiomarkerBySample(List<String> samples) {
    return samples != null && samples.size() > 0 ? getOther_biomarker().stream()
        .filter(a -> samples.contains(a.getSample())).collect(
            Collectors.toList()) : getOther_biomarker();
  }

  @PostConstruct
  public void init() {
    biomarkerCaller = new BiomarkerCaller();
    reset();
  }

  public void reset() {
    setIbm(new ArrayList<>());
    setMbm(new ArrayList<>());
    setPgbm(new ArrayList<>());
    setOther_biomarker(new ArrayList<>());
  }

  public void loadMBM(String pid) throws IOException {
    try {
        List<Biomarker> loadBM = biomarkerCaller.getMBM(pid);
        setMbm(loadBM);
    } catch (Exception e) {
      logger.error("Error loading molecular biomarker for patient '{}'", pid);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("../unprotected/error.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    }
  }

  public void loadOtherBM(String pid) throws IOException {
    try {
      List<Biomarker> loadBM = biomarkerCaller.getOBM(pid);
        setOther_biomarker(loadBM);
    } catch (Exception e) {
      logger.error("Error loading clinical biomarker for patient '{}'", pid);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("../unprotected/error.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    }
  }

  public void loadPGBM(String pid) throws IOException {
    if (pid != null && !pid.isEmpty()) {
      try {
          loadExternalPGBM(pid);
      } catch (Exception e) {
        logger.error("Error loading clinical biomarker for patient '{}'", pid);
        FacesContext.getCurrentInstance().getExternalContext()
            .redirect("../unprotected/error.xhtml?faces-redirect=true");
        FacesContext.getCurrentInstance().responseComplete();
      }
    }
  }

  public void loadExternalPGBM(String pid) throws ESRException {
    List<Biomarker> loadBM = biomarkerCaller.getPGBM(pid);
    List<Biomarker> fullBM = new ArrayList<>();
    for (Biomarker bm : loadBM) {
      Biomarker nbm = loadBiomarkerDetails(bm);
      if (control_elements_config != null && control_elements_config.getPharmacogenomic()
          .getUse_bockbase()) {
        PharmacogenomicResult r = biomarkerCaller.enrichPharmacogenomicFromKDB(
            nbm.getPharmacogenomic());
        if (r != null) {
          nbm.setPharmacogenomic(r);
        }
      }
      fullBM.add(nbm);
    }
    setPgbm(fullBM);
  }

  public void loadIBM(String pid) throws IOException {
    try {
      List<Biomarker> loadBM = biomarkerCaller.getIBM(pid);
      setIbm(loadBM);
    } catch (Exception e) {
      logger.error("Error loading integrated biomarker for patient '{}'", pid);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("../unprotected/error.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    }
  }

  public boolean isIBMSelectable(String subtype) {
    return control_elements_config != null
        && control_elements_config.getIntegrated_biomarker() != null &&
        control_elements_config.getIntegrated_biomarker().getSelectable_types() != null
        && control_elements_config.getIntegrated_biomarker().getSelectable_types()
        .contains(subtype);
  }

  public List<String> getIntegratedBiomarkerGroupsBySample(String sample) {
    if (sample == null || sample.equals("Data without sample")) {
      return getIbm().stream().filter(a -> a.getSample() == null)
          .map(Biomarker::getBiomarker_group).distinct().sorted().collect(
              Collectors.toList());
    } else {
      List<String> samples = new ArrayList<>();
      samples.add(sample);
      return getIBMBySample(samples) != null ? getIBMBySample(samples).stream()
          .map(Biomarker::getBiomarker_group)
          .filter(biomarkerGroup -> getControl_elements_config().getIntegrated_biomarker()
              .getUsed_groups()
              .contains(biomarkerGroup)).distinct().sorted().collect(
              Collectors.toList()) : new ArrayList<>();
    }
  }

  public List<Biomarker> getOBMByGroup(String group) {
    return getFilteredOBM() != null ? getFilteredOBM().stream()
        .filter(a -> a.getBiomarker_group().equals(group)).sorted(
            Comparator.reverseOrder()).collect(
            Collectors.toList()) : new ArrayList<>();
  }

  public List<Biomarker> getIBMBySampleAndGroup(String sample, String group) {
    List<Biomarker> result;
    if (sample == null || sample.equals("Data without sample")) {
      result = getSortedIbm().stream()
          .filter(a -> a.getSample() == null && a.getBiomarker_group().equals(group)).collect(
              Collectors.toList());
    } else {
      List<String> samples = new ArrayList<>();
      samples.add(sample);
      result = getIBMBySample(samples) != null ? getIBMBySample(samples).stream()
          .filter(a -> a.getBiomarker_group().equals(group)
              && getControl_elements_config().getIntegrated_biomarker().getUsed_types()
              .contains(a.getSub_type())).collect(
              Collectors.toList()) : new ArrayList<>();
    }
    result.sort(new BiomarkerNameComparator());
    return result;
  }

  public List<Biomarker> getpgBMBySampleAndGroup(String sample, String group) {
    if (sample == null || sample.equals("Data without sample")) {
      return getPgbm().stream()
          .filter(a -> a.getSample() == null && a.getBiomarker_group().equals(group)).sorted(
              Comparator.reverseOrder()).collect(
              Collectors.toList());
    } else {
      List<String> samples = new ArrayList<>();
      samples.add(sample);
      return getPGBMBySample(samples) != null ? getPGBMBySample(samples).stream()
          .filter(a -> a.getBiomarker_group().equals(group)
              && getControl_elements_config().getIntegrated_biomarker().getUsed_types()
              .contains(a.getSub_type())).sorted(
              Comparator.reverseOrder()).collect(
              Collectors.toList()) : new ArrayList<>();
    }
  }

  public Biomarker getMBiomarker(Biomarker bm) throws IOException {
    if (getMbm() == null || getMbm().size() == 0) {
      loadMBM(bm.getPid());
    }
    return getMbm().stream().filter(a -> a.equals(bm)).findFirst().orElse(null);
  }

  public Biomarker getOtherBiomarker(Biomarker bm) throws IOException {
    if (getOther_biomarker() == null || getOther_biomarker().size() == 0) {
      loadOtherBM(bm.getPid());
    }
    return getOther_biomarker().stream().filter(a -> a.equals(bm)).findFirst().orElse(null);
  }

  public Biomarker getPGBiomarker(Biomarker bm) throws IOException {
    if (getPgbm() == null || getPgbm().size() == 0) {
      loadPGBM(bm.getPid());
    }
    return getPgbm().stream().filter(a -> a.equals(bm)).findFirst().orElse(null);
  }

  public Biomarker getIBiomarker(Biomarker bm) throws IOException {
    if (getIbm() == null || getIbm().size() == 0) {
      loadIBM(bm.getPid());
    }
    return getIbm().stream().filter(a -> a.equals(bm)).findFirst().orElse(null);
  }


  /**
   * Primefaces Workaround We need an explicit field for ent JSONObject Entries in the biomarker to
   * update them in Frontend
   **/
  private IBiomarkerType editedBiomarkerType;

  public List<BiomarkerMessageTypeEnum> getBiomarkerMessageTypeEnums() {
    return BiomarkerMessageTypeEnum.getValues();
  }

  public IBiomarkerType getEditedBiomarkerType() {
    return editedBiomarkerType;
  }

  public void setEditedBiomarkerType(IBiomarkerType editedBiomarkerType) {
    this.editedBiomarkerType = editedBiomarkerType;
  }

  public void restoreBiomarker(Biomarker biomarker, Biomarker biomarker_parent)
      throws CloneNotSupportedException {
    biomarker_parent.getBiomarker_history().add(biomarker_parent.clone());

    biomarker_parent.setBiomarker(biomarker.getBiomarker());
    biomarker_parent.setMessage_type(biomarker.getMessage_type());
    biomarker_parent.setMessage_text(biomarker.getMessage_text());
    biomarker_parent.setState(BiomarkerStateEnum.RESTORED);
    biomarker_parent.setComment("Restored from version: " + biomarker.getBiomarker_version());
    biomarker_parent.setBiomarker_data(biomarker.getBiomarker_data());

    setEditBiomarkerType(biomarker_parent);
    biomarker_parent.setEdit(true);
  }

  public void setBiomarkerAndSubtypeByType(Biomarker biomarker) {
    switch (biomarker.getBiomarker_group()) {
      case "Morphology":
        biomarker.setSub_type(biomarker.getMorphology().getMorphology_type());
        biomarker.setBiomarker(
            biomarker.getMorphology().getMorphology_type() + ": " + biomarker.getMorphology()
                .getMorphology_value());
        break;
      case "Diagnosis":
        biomarker.setSub_type(biomarker.getDiagnosis().getDiagnosis_type());
        biomarker.setBiomarker(
            biomarker.getDiagnosis().getDiagnosis_type() + ": " + biomarker.getDiagnosis()
                .getDiagnosis_value());
        break;
      case "Biomarker Profiles":
        switch (biomarker.getSub_type()) {
          case "TopArt":
            biomarker.setBiomarker(biomarker.getTopArt().getName());
            break;
        }
        break;
    }
  }

  public void editBiomarker(Biomarker biomarker)
      throws CloneNotSupportedException {
    biomarker.getBiomarker_history().add(biomarker.clone());
    setEditBiomarkerType(biomarker);
    biomarker.setState(BiomarkerStateEnum.EDITED);
    biomarker.setEdit(true);
  }

  public void setEditBiomarkerType(Biomarker biomarker) {
    switch (biomarker.getBiomarker_group()) {
      case "Morphology":
        setEditedBiomarkerType(biomarker.getMorphology());
        break;
      case "Diagnosis":
        setEditedBiomarkerType(biomarker.getDiagnosis());
        break;
      case "Clinical Parameter":
        setEditedBiomarkerType(biomarker.getClinicalParameter());
        break;
      case "Other":
        setEditedBiomarkerType(biomarker.getOtherBiomarker());
        break;
      case "Biomarker Profiles":
        switch (biomarker.getSub_type()) {
          case "TopArt":
            setEditedBiomarkerType(biomarker.getTopArt());
            break;
        }
        break;
    }
  }

  public void setBiomarkerTypeData(Biomarker biomarker, IBiomarkerType editedBiomarkerType) {
    switch (biomarker.getBiomarker_group()) {
      case "Morphology":
        biomarker.setMorphology((Morphology) editedBiomarkerType);
        break;
      case "Diagnosis":
        biomarker.setDiagnosis((Diagnosis) editedBiomarkerType);
        break;
      case "Clinical Parameter":
        biomarker.setClinicalParameter((ClinicalParameter) editedBiomarkerType);
        break;
      case "Other":
        biomarker.setOtherBiomarker((OtherBiomarker) editedBiomarkerType);
        break;
      case "Biomarker Profiles":
        switch (biomarker.getSub_type()) {
          case "TopArt":
            biomarker.setTopArt((TopArt) editedBiomarkerType);
            break;
        }
        break;
    }
  }

  public void saveBiomarker(Biomarker biomarker, IBiomarkerType editedBiomarkerType, String user)
      throws ESRException {
    setBiomarkerTypeData(biomarker, editedBiomarkerType);
    if (!biomarker.equals(biomarker.getNewestHistoryEntry())) {
      biomarker.setBiomarker_version(biomarker.getBiomarker_version() + 1);
      biomarker.setBiomarker_data_version(biomarker.getBiomarker_data_version() + 1);
      biomarker.setEntry_date(LocalDateTime.now());
      biomarker.setEntry_user(user);
      setBiomarkerAndSubtypeByType(biomarker);
      biomarkerCaller.saveBiomarker(biomarker);
    }
    setEditedBiomarkerType(null);
    biomarker.setEdit(false);
  }

  public boolean isDrugInPharmacogenomic(String drug) {
    return getPgbm().stream().anyMatch(a -> a.getPharmacogenomic() != null &&
        (
            a.getPharmacogenomic().getWdb_recommendations() != null &&
                a.getPharmacogenomic().getWdb_recommendations().size() > 0 &&
                (a.getPharmacogenomic().getWdb_recommendations().stream()
                    .anyMatch(b -> b.getDrug_expression().getOutput().equalsIgnoreCase(drug))
                ))
        ||
        (
            a.getPharmacogenomic().getRecommendations() != null &&
                a.getPharmacogenomic().getRecommendations().size() > 0 &&
                (a.getPharmacogenomic().getRecommendations().stream().anyMatch(b -> b.getDrug()
                    .equalsIgnoreCase(drug))
                )
        )
    );
  }

  public void switchBiomarkerUsed(Biomarker bm, boolean used, String user)
      throws ESRException, CloneNotSupportedException {
    if (bm.getSelected() && bm.getBiomarker_data() == null) {
      bm.setSelected(used);
      loadBiomarkerDetails(bm);
    }
    bm.getBiomarker_history().add(bm.clone());
    bm.setSelected(!used);
    bm.setState(BiomarkerStateEnum.SELECTED);
    bm.setEntry_date(LocalDateTime.now());
    bm.setBiomarker_version(bm.getBiomarker_version() + 1);
    bm.setEntry_user(user);

    biomarkerCaller.changeBiomarkerSelect(bm);
  }

  public void saveValidateBiomarker(Biomarker biomarker) throws ESRException {
    biomarkerCaller.saveValidateBiomarker(biomarker);
  }

  public String getSpecificGroup(Biomarker biomarker) {
    if (biomarker != null) {
      switch (biomarker.getBiomarker_group()) {
        case "Diagnosis":
          return "Diagnosis";
        case "Morphology":
          return "Morphology";
        case "Clinical Parameter":
          return "Clinical Parameter";
        case "HLA Typing":
          return "HLA Typing";
        case "Biomarker Profiles":
          return "Biomarker Profiles";
        case "Pharmacogenomic":
          return "Pharmacogenomic";
        default:
          return "Other";
      }
    } else {
      return null;
    }
  }

  public List<String> getOtherBiomarkerGroups() {
    return getFilteredOBM() != null ? getFilteredOBM().stream().map(Biomarker::getBiomarker_group)
        .distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }
}

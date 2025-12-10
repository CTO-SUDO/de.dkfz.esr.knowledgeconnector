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

import com.google.gson.JsonObject;
import de.dkfz.esr.kc_dto.biomarker.Biomarker;
import de.dkfz.esr.kc_dto.enums.AssignedRecommendationsEnum;
import de.dkfz.esr.kc_dto.enums.BiomarkerDataTypeEnum;
import de.dkfz.esr.kc_dto.enums.BiomarkerStateEnum;
import de.dkfz.esr.kc_dto.enums.EvidenceBaseSourceTypeEnum;
import de.dkfz.esr.kc_dto.enums.GeneSummaryTypeEnum;
import de.dkfz.esr.kc_dto.enums.IBMTypeEnum;
import de.dkfz.esr.kc_dto.enums.KnowledgeBaseEnum;
import de.dkfz.esr.kc_dto.enums.TumorboardStateEnum;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.DumpOverview;
import de.dkfz.esr.kc_dto.kc_pool.DumpOverviewList;
import de.dkfz.esr.kc_dto.kc_pool.GeneSummary;
import de.dkfz.esr.kc_dto.kc_pool.GenomicData;
import de.dkfz.esr.kc_dto.kc_pool.IBMs;
import de.dkfz.esr.kc_dto.kc_pool.IntegratedBiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.kc_dto.kc_pool.Sample;
import de.dkfz.esr.kc_dto.kc_pool.Transcript;
import de.dkfz.esr.kc_dto.kdb.TagType;
import de.dkfz.esr.kc_dto.kdb.WDB_BiomarkerDescription;
import de.dkfz.esr.kc_dto.kdb.WDB_DrugInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_EffectInformation;
import de.dkfz.esr.kc_dto.kdb.WDB_PharmacogenomicRecommendation;
import de.dkfz.esr.kc_dto.kdb.WDB_Reference;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.knowledgeconnector.caller.BoCKBaseCaller;
import de.dkfz.esr.knowledgeconnector.caller.ClinicalDataCaller;
import de.dkfz.esr.knowledgeconnector.caller.DumpCaller;
import de.dkfz.esr.knowledgeconnector.caller.RecommendationCaller;
import de.dkfz.esr.knowledgeconnector.config.KC_ControlElements;
import de.dkfz.esr.knowledgeconnector.config.KC_Link;
import de.dkfz.esr.knowledgeconnector.config.KC_Logo;
import de.dkfz.esr.knowledgeconnector.config.KC_Report;
import de.dkfz.esr.knowledgeconnector.config.Knowledgeconnector;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.controller.SidebarController;
import de.dkfz.esr.knowledgeconnector.controller.TumorboardController;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.event.TabChangeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class KcBean implements Serializable {

  private static final long serialVersionUID = 1L;
  private final Logger logger = LoggerFactory.getLogger(KcBean.class);

  private TumorboardController tumorboardController;
  @Inject
  private CommentBean commentBean;
  @Inject
  private VariantBean variantBean;
  @Inject
  private BiomarkerOverviewBean biomarkerOverviewBean;
  @Inject
  private BiomarkerBean biomarkerBean;
  @Inject
  private RecommendationBean recommendationBean;
  @Inject
  private IntegratedBiomarkerBean integratedBiomarkerBean;
  @Inject
  private OrganisationSiteBean organisationSiteBean;
  @Inject
  private PresentationBean presentationBean;
  @Inject
  private MoreInfoBean moreInfoBean;
  @Inject
  private PatientOverviewBean patientOverviewBean;
  @Inject
  private AdministrationBean administrationBean;
  private DumpOverviewList dumpOverview;
  private String url_pid;
  //NAVIGATION
  private String view;
  private final ClinicalDataCaller clinicalDataCaller = new ClinicalDataCaller();
  private final BoCKBaseCaller boCKBaseCaller = new BoCKBaseCaller();
  private SidebarController sidebarController;
  private List<String> pids;
  private Patient patient;
  private String message;
  private String search;
  private List<Sample> selectedSamples;
  private List<TagType> tagTypes;

  private boolean showSidebar;

  public void toggleSidebar() {
    setShowSidebar(!isShowSidebar());
  }

  public boolean isShowSidebar() {
    return showSidebar;
  }

  public void setShowSidebar(boolean showSidebar) {
    this.showSidebar = showSidebar;
  }

  public List<Sample> getSelectedSamples() {
    return selectedSamples;
  }

  public void setSelectedSamples(List<Sample> selectedSamples) {
    this.selectedSamples = selectedSamples;
  }

  public List<String> getShortSelectedSamples() {
    return selectedSamples.stream().map(Sample::getSample).collect(Collectors.toList());
  }

  public List<String> getShortSequencedSelectedSamples() {
    return selectedSamples.stream().map(Sample::getSample)
        .collect(Collectors.toList());
  }

  private KC_Link kc_word_js_word;

  public List<TagType> getTagTypes() {
    return tagTypes;
  }

  public void setTagTypes(List<TagType> tagTypes) {
    this.tagTypes = tagTypes;
  }

  public KC_Link getKc_word_js_word() {
    return kc_word_js_word;
  }

  public void setKc_word_js_word(KC_Link kc_word_js_word) {
    this.kc_word_js_word = kc_word_js_word;
  }

  public String getAdministraionEMail() {
    return getConfig().getBase().getAdministration_email() != null ? getConfig().getBase()
        .getAdministration_email() : "";
  }

  public List<KC_Report> getReports() {
    List<KC_Report> reports = new ArrayList<>();
    for (KC_Report r : getConfig().getBase().getReports()) {
      reports.add(new KC_Report(r.getName(), r.getUrl() + "/" + patient.getPid() + "/1"));
    }
    return reports;
  }

  @PostConstruct
  public void init() throws ESRException {
    setShowSidebar(true);
    this.sidebarController = new SidebarController();
    this.tumorboardController = new TumorboardController();
    if (getPids() == null || getPids().isEmpty()) {
      setPids(new ArrayList<>());
      initPids();
    }
    setTagTypes(boCKBaseCaller.getAllTags());
    setKc_word_js_word(
        ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_report_js());
  }

  public String getWordJSFile() throws ESRException {
    try {
      HttpURLConnection httpURLConnection;
      if (ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_report_js() != null &&
          ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_report_js().getUse_proxy() &&
          ServerConfig.get().getKnowledgeconnector().getProxy().getHttps() != null &&
          ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl() != null) {
        Proxy proxy = new Proxy(Type.HTTP,
            new InetSocketAddress(
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl().getHost(),
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl()
                    .getPort()));
        logger.debug("Get Report JS with proxy '{}' and URL '{}'.",
            ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                .getUrl().getHost(),
            ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_report_js().getUrl());
        httpURLConnection = (HttpURLConnection) ServerConfig.get().getKnowledgeconnector()
            .getLinks().getMtb_report_js().getUrl().openConnection(proxy);
      } else {
        logger.debug("Get Report JS without proxy and URL '{}'.",
            ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_report_js().getUrl());
        httpURLConnection = (HttpURLConnection) ServerConfig.get().getKnowledgeconnector()
            .getLinks().getMtb_report_js().getUrl().openConnection();
      }
      if (httpURLConnection.getResponseCode() == HttpURLConnection.HTTP_OK) {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(httpURLConnection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
          response.append(line);
          response.append(System.lineSeparator());
        }
        reader.close();
        httpURLConnection.disconnect();
        return response.toString();
      } else {
        throw new ESRException(
            "Error getting Report JS file with '" + httpURLConnection.getResponseCode() + "'.");
      }
    } catch (Exception e) {
      throw new ESRException("Error getting Report JS file.", e);
    }
  }

  public void openMTBParticipantsManagement() {
    setShowSidebar(false);
    clearSidebar();
    administrationBean.openMTBParticipantsManagement();
  }

  public void openCommentMailGroupsManagement() {
    setShowSidebar(false);
    clearSidebar();
    administrationBean.openCommentMailGroupsManagement();
  }

  public String getAnalysisBySample(String sample) {
    return sample != null ? getSelectedSamples().stream()
        .filter(a -> a.getSample().contains(sample)).map(
            Sample::getSequencing).findFirst().orElse("") : "";
  }

  public void initPids() {
    setPids(
        (getPids() == null || getPids().isEmpty()) ? clinicalDataCaller.getPids() : getPids());
  }

  public List<String> completePids(String query) {
    String queryLowerCase = query.trim().toLowerCase();
    return getPids().stream().filter(pid -> pid.toLowerCase().startsWith(queryLowerCase)).sorted()
        .collect(Collectors.toList());
  }

  public void clearSidebar() {
    patient = null;
    search = "";
    selectedSamples = new ArrayList<>();
  }

  public String searchPatient() {
    if (getPatient(search)) {
      message = "";
    } else {
      message = "Error searching for patient.";
    }
    return patient != null ? patient.getPid() : null;
  }

  public boolean getPatient(String search) {
    patient = sidebarController.getPatient(search);
    selectedSamples = patient.getSamples();
    return patient != null;
  }

  public List<String> getPids() {
    return pids;
  }

  public void setPids(List<String> pids) {
    this.pids = pids;
  }

  public Patient getPatient() {
    return patient;
  }

  public void setPatient(Patient patient) {
    this.patient = patient;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getSearch() {
    return search;
  }

  public void setSearch(String search) {
    this.search = search;
  }

  public String getName() {
    return getConfig().getBase().getName();
  }

  public boolean useTags() {
    return getConfig().getControl_elements().getGeneral().getUse_tags() != null
        ? getConfig().getControl_elements().getGeneral().getUse_tags() : false;
  }

  public String getPageName(String viewId) {
    switch (viewId) {
      case "/user/comments.xhtml":
        return getName() + " Comments";
      case "/user/integratedBiomarker.xhtml":
        return getName() + " Integrated Biomarker";
      case "/user/variants.xhtml":
        return getName() + " Genomic Biomarker";
      case "/user/biomarkerOverview.xhtml":
        return getName() + " Biomarker Overview";
      case "/user/recommendations.xhtml":
        return getName() + " Recommendations";
      case "/user/pharmaconegnomic.xhtml":
        return getName() + " Pharmaconegnomic";
      case "/user/otherBiomarker.xhtml":
        return getName() + " Other Biomarker";
      case "/user/presentation.xhtml":
        return getName() + " Presentation";
      default:
        return getName();
    }
  }

  public void openVariantsWithRedirectWithType(String pid, GeneSummaryTypeEnum type)
      throws Exception {
    biomarkerBean.setEditedBiomarkerType(null);
    openVariantsWithRedirect(pid, type);
  }

  public void openVariantsWithRedirect(String pid, GeneSummaryTypeEnum type)
      throws Exception {
    openVariants(pid, type);
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("variants.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void openVariants(String pid, GeneSummaryTypeEnum type) throws Exception {
    biomarkerOverviewBean.loadBiomarker(pid);
    variantBean.loadVariants(pid, biomarkerOverviewBean.getBiomarkerDataList(), type,
        getShortSelectedSamples());
    integratedBiomarkerBean.loadIBMs(pid);
    moreInfoBean.resetMoreInfo();
    filterGenomicDataBySample();
  }

  public void resetSelections() {
    variantBean.setCurrentGeneSummary(null);
    variantBean.selectGeneSummary(null);
    variantBean.selectGene(null);
    if (biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.MBM) != null) {
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.MBM).setShowDetails(false);
    }
    if (biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.OBM) != null) {
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.OBM).setShowDetails(false);
    }
    if (biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.PGBM) != null) {
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.PGBM).setShowDetails(false);
    }
    resetSelectedIBMs();
  }

  public void openIBMsWithRedirect(String pid) throws ESRException {
    try {
      biomarkerBean.setEditedBiomarkerType(null);
    openIBMs(pid);
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("integratedBiomarker.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      throw new ESRException("Error in open IBMs with redirect.", e);
    }
  }

  public void openIBMs(String pid) throws ESRException {
    try {
      biomarkerOverviewBean.loadBiomarker(pid);
    biomarkerBean.setEditedBiomarkerType(null);
    loadIBMs(pid);
    loadBMs(pid);
    filterIntegratedBiomarkerDataBySample();
    } catch (Exception e) {
      throw new ESRException("Error in open IBMs.", e);
    }
  }

  public void openOBMsWithRedirect(String pid) throws IOException {
    biomarkerBean.setEditedBiomarkerType(null);
    loadBMs(pid);
    biomarkerBean.setEditedBiomarkerType(null);
    filterOtherBiomarkerDataBySample();
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("otherBiomarker.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void openPharmacogenomicWithRedirect(String pid) throws IOException {
    biomarkerBean.setEditedBiomarkerType(null);
    loadBMs(pid);
    filterPharmacogenomicDataBySample();
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("pharmacogenomic.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void loadBMs(String pid) throws IOException {
    biomarkerBean.reset();
    if (pid != null && !pid.isEmpty()) {
      biomarkerBean.loadOtherBM(pid);
      biomarkerBean.loadIBM(pid);
      biomarkerBean.loadPGBM(pid);
      biomarkerBean.filterOBM(getShortSelectedSamples());
    }
  }

  private final List<String> mtbPreparationSides = Arrays.asList("/user/comments.xhtml",
      "/user/integratedBiomarker.xhtml", "/user/variants.xhtml", "/user/presentation.xhtml",
      "/user/recommendations.xhtml");
  private final List<String> mtbOrganisationSides = Arrays.asList("/user/organisation_index.xhtml",
      "/user/organisation_read.xhtml");
  private final List<String> patientOverviewSides = Collections.singletonList(
      "/user/patient_overview.xhtml");
  private final List<String> administrationSides = Collections.singletonList(
      "/user/mtb_participants_management.xhtml");

  public void loadIBMs(String pid) {
    integratedBiomarkerBean.reset();
    integratedBiomarkerBean.loadIBMs(pid);
    integratedBiomarkerBean.loadCnvPlots(pid);
    moreInfoBean.resetMoreInfo();
    setIBMSelectedBiomarkerByType(null, getShortSelectedSamples());
  }

  public boolean isMTBPreparation(String viewId) {
    return mtbPreparationSides.contains(viewId);
  }

  public boolean isMTBOrganisation(String viewId) {
    return mtbOrganisationSides.contains(viewId);
  }

  public boolean ispatientOverview(String viewId) {
    return patientOverviewSides.contains(viewId);
  }

  public boolean isMaintenanceMode() {
    return ServerConfig.get().getKnowledgeconnector().getBase().getMaintenance() != null
        ? ServerConfig.get().getKnowledgeconnector().getBase().getMaintenance() : false;
  }
  private void setIBMSelectedBiomarkerByType(IBMTypeEnum type, List<String> sample) {
    if (type == null) {
      type = IBMTypeEnum.getEnumByName(
          ServerConfig.get().getKnowledgeconnector().getControl_elements()
              .getIntegrated_biomarker()
              .getDefault_biomarker());
    }
    if (type != null && sample != null && !sample.isEmpty()
        && integratedBiomarkerBean.getIbms() != null
        && !integratedBiomarkerBean.getIbms().isEmpty()) {
      switch (type) {
        case CNV:
          integratedBiomarkerBean.getIbms().forEach(
              a -> a.setSelectedBiomarker(new IntegratedBiomarkerData((UUID) null, (UUID) null,
                  integratedBiomarkerBean.getUsableIBMs(sample) != null
                      && !integratedBiomarkerBean.getUsableIBMs(
                      sample).isEmpty()
                      ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getBiosample_id()
                      : null,
                  IBMTypeEnum.CNV,
                  "CNV Plot",
                  new ArrayList<>(), LocalDateTime.now(), "System", "",
                  integratedBiomarkerBean.getUsableIBMs(sample).get(0).getPid(), false)));
          openSelectedIBM(new IntegratedBiomarkerData((UUID) null, (UUID) null,
              (integratedBiomarkerBean.getUsableIBMs(sample) != null
                  && !integratedBiomarkerBean.getUsableIBMs(
                  sample).isEmpty()
                  ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getBiosample_id() : null),
              IBMTypeEnum.CNV,
              "CNV Plot",
              new ArrayList<>(), LocalDateTime.now(), "System", "",
              integratedBiomarkerBean.getUsableIBMs(sample).get(0).getPid(), false));
          break;
        case LST:
        case TAI:
        case HRD:
        case HRD_LST_TAI:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestHrd_lst_tai()));
          openSelectedIBM(
              integratedBiomarkerBean.getUsableIBMs(sample) != null
                  && !integratedBiomarkerBean.getUsableIBMs(
                  sample).isEmpty()
                  ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestHrd_lst_tai()
                  : null);
          break;
        case MSI:
          integratedBiomarkerBean.getIbms().forEach(a -> a.setSelectedBiomarker(a.getNewestMsi()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestMsi() : null);
          break;
        case TMB:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestMutational_load()));
          openSelectedIBM(
              integratedBiomarkerBean.getUsableIBMs(sample) != null
                  && !integratedBiomarkerBean.getUsableIBMs(
                  sample).isEmpty()
                  ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestMutational_load()
                  : null);
          break;
        case INFO:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestAdditionalInformation()));
          openSelectedIBM(
              integratedBiomarkerBean.getUsableIBMs(sample) != null
                  && !integratedBiomarkerBean.getUsableIBMs(
                  sample).isEmpty()
                  ? integratedBiomarkerBean.getUsableIBMs(sample).get(0)
                  .getNewestAdditionalInformation() : null);
          break;
        case TUBO:
        case TOPART:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestTop_art()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestTop_art() : null);
          break;
        case BASKET:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestBasket()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestBasket() : null);
          break;
        case ENTITY:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestEntity()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestEntity() : null);
          break;
        case QUALITY:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestQuality()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestQuality() : null);
          break;
        case PLOIDY:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestPloidy()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestPloidy() : null);
          break;
        case PURITY:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestPurity()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestPurity() : null);
          break;
        case ALTSCORE:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestAltscore()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ? integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestAltscore() : null);
          break;
        case MUT_SIGNATURE:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestMutational_signature()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ?
              integratedBiomarkerBean.getUsableIBMs(sample).get(0).getNewestMutational_signature()
              : null);
          break;
        case MUT_SIGNATURES:
          integratedBiomarkerBean.getIbms()
              .forEach(a -> a.setSelectedBiomarker(a.getNewestMutational_signatures()));
          openSelectedIBM(integratedBiomarkerBean.getUsableIBMs(sample) != null
              && !integratedBiomarkerBean.getUsableIBMs(
              sample).isEmpty()
              ?
              integratedBiomarkerBean.getUsableIBMs(sample).get(0)
                  .getNewestMutational_signatures() : null);
          break;
      }
    }
  }

  public void openSelectedCBM(Biomarker selectedBiomarker) throws ESRException {
    biomarkerBean.setEditedBiomarkerType(null);
    if (biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.OBM) != null) {
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.OBM).setEdit(false);
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.OBM).setShowDetails(false);
    }
    selectedBiomarker.setShowDetails(true);
    selectedBiomarker.setEdit(false);
    biomarkerBean.loadSelectedBiomarkerDetails(selectedBiomarker);
    moreInfoBean.loadInformationForBM(selectedBiomarker);
  }

  public List<KC_Link> getLogosIndex() {
    return getConfig().getLinks().getLogos_index() != null
        ? getConfig().getLinks().getLogos_index()
        : new ArrayList<>();
  }

  public List<KC_Logo> getLogosPages() {
    return getConfig().getLinks().getLogos_pages() != null
        ? getConfig().getLinks().getLogos_pages()
        : new ArrayList<>();
  }

  public void openSelectedIBM(IntegratedBiomarkerData selectedBiomarker) {
    resetSelectedIBMs();
    if (selectedBiomarker != null) {
      integratedBiomarkerBean.getIbms().stream()
          .filter(a -> a.getBiosample_id().equals(selectedBiomarker.getBiosample_id()))
          .findFirst().ifPresent(ibms -> ibms.setSelectedBiomarker(selectedBiomarker));
      List<BiomarkerDataTypeEnum> biomarkertypes = new ArrayList<>();
      List<String> tags = new ArrayList<>();
      if (getWDBTypeTagsEnumFromString(selectedBiomarker.getType().toString())
          != null) {
        tags.add(
            getWDBTypeTagsEnumFromString(selectedBiomarker.getType().toString()));
      }
      biomarkertypes.add(BiomarkerDataTypeEnum.IBM);
      String alteration;
      if (selectedBiomarker.getType() == IBMTypeEnum.MUT_SIGNATURE) {
        alteration = selectedBiomarker.getName().split(" ")[0];
      } else {
        alteration = selectedBiomarker.getType().toString();
      }
      moreInfoBean.loadInformationForIBM(selectedBiomarker.getName(), alteration, biomarkertypes,
          tags);
    } else {
      moreInfoBean.resetMoreInfo();
    }
  }

  private void resetSelectedIBMs() {
    if (biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.IBM) != null) {
      biomarkerBean.getSelectedBiomarkerByType(BiomarkerDataTypeEnum.IBM).setShowDetails(false);
    }
    if (integratedBiomarkerBean.getIbms() != null) {
      integratedBiomarkerBean.getIbms().forEach(a -> a.setSelectedBiomarker(null));
    }
  }

  public void openSelectedIBM_(Biomarker selectedBiomarker) throws ESRException {
    if (selectedBiomarker != null) {
      resetSelectedIBMs();

      biomarkerBean.loadSelectedBiomarkerDetails(selectedBiomarker);
      moreInfoBean.loadInformationForBM(selectedBiomarker);
    } else {
      moreInfoBean.resetMoreInfo();
    }
  }

  public void switchIBMBiomarkerTab(TabChangeEvent<IBMs> event) {
    IBMs ibms = event.getData();
    if (ibms.getSelectedBiomarker() == null) {
      setIBMSelectedBiomarkerByType(null,
          getShortSelectedSamples().stream().filter(a -> a.equals(ibms.getBiosample_id()))
              .collect(Collectors.toList()));
      openSelectedIBM(integratedBiomarkerBean.getSelectedBiomarker());
    } else {
      openSelectedIBM(ibms.getSelectedBiomarker());
    }
  }

  public String[] getTypeTagsArray(BiomarkerDataTypeEnum type) {
    if (type.equals(BiomarkerDataTypeEnum.MBM) || type.equals(BiomarkerDataTypeEnum.IBM)) {
      return tagTypes.stream()
          .filter(alterationType -> alterationType.getBiomarker_type() != null
              && alterationType.getBiomarker_type().equals(type))
          .map(TagType::getBiomarker_tag).toArray(String[]::new);
    }

    return tagTypes.stream()
        .map(TagType::getBiomarker_tag)
        .toArray(String[]::new);
  }

  public String getbiosampleIdShort(String biosample_id) {
    if (biosample_id != null && biosample_id.contains("-") && biosample_id.split("-").length == 4) {
      return biosample_id.split("-")[2] + "-" + biosample_id.split("-")[3];
    } else if (biosample_id != null && biosample_id.contains("-")
        && biosample_id.split("-").length == 3) {
      return biosample_id.split("-")[2];
    } else if (biosample_id != null) {
      return biosample_id;
    } else {
      return "";
    }
  }

  public void switchBiomarkerUsed(Biomarker bm, boolean used, String pid, String user)
      throws Exception {

    biomarkerBean.switchBiomarkerUsed(bm, !used, user);
    if (bm.getBiomarker_data() == null && bm.isShowDetails()) {
      biomarkerBean.loadSelectedBiomarkerDetails(bm);
    }
    biomarkerOverviewBean.switchBMBiomarkerUsed(bm, used, pid, user);
  }

  public void openBiomarkerOverviewWithRedirect(String pid) throws IOException {
    biomarkerOverviewBean.loadBiomarker(pid);
    moreInfoBean.resetMoreInfo();
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("biomarkerOverview.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void openPresentationWithRedirect(String pid, String username) throws Exception {
    biomarkerBean.setEditedBiomarkerType(null);
    biomarkerOverviewBean.loadBiomarker(pid);
    presentationBean.loadPresentationData(pid, username);
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("presentation.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void openPresentationFromMTB(String pid, String username) throws Exception {
    setSearch(pid);
    loadPatient("/user/presentation.xhtml", username);
  }

  public void openRecommendationFromMTB(String pid, String username) throws Exception {
    setSearch(pid);
    loadPatient("/user/recommendations.xhtml", username);
  }

  public void openRecommendationsWithRedirect(String pid, String username) throws Exception {
    biomarkerBean.setEditedBiomarkerType(null);
    biomarkerOverviewBean.loadBiomarker(pid);
    recommendationBean.loadBiomarkerRecommendations(pid, username);
    moreInfoBean.resetMoreInfo();
    loadBMs(pid);
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("recommendations.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public void openMoreInfoBiomarkerOverview(BiomarkerData biomarkerData) {
    this.biomarkerOverviewBean.setSelectedBiomarkerData(biomarkerData);
    BiomarkerDataTypeEnum biomarkerDataType = this.biomarkerOverviewBean.getSelectedBiomarkerType();
    openMoreInfoByType(biomarkerData, biomarkerDataType);
  }

  public Knowledgeconnector getConfig() {
    return ServerConfig.get().getKnowledgeconnector();
  }

  public void openMoreInfoBiomarkerRecommendation(BiomarkerData biomarkerData) {
    this.recommendationBean.setSelectedBiomarker(biomarkerData);
    BiomarkerDataTypeEnum biomarkerDataType = this.recommendationBean.getSelectedBiomarkerType();
    openMoreInfoByType(biomarkerData, biomarkerDataType);
  }

  private void openMoreInfoByType(BiomarkerData biomarkerData,
      BiomarkerDataTypeEnum biomarkerDataType) {
    if (biomarkerDataType != null) {
      if (biomarkerDataType.equals(BiomarkerDataTypeEnum.PGBM)) {
        moreInfoBean.loadInformationForBM(biomarkerData.getBiomarker());
        PrimeFaces.current()
            .executeScript("PrimeFaces.scrollTo(PF('pharmacogenomic_more_info_tab').id);"
                + " PF('pharmacogenomic_more_info_tab').select(0);"
                + "PF('drug_tab').unselect(0);"
                + "PF('bea_tab').unselect(0);"
                + "PF('biomarkerTab').unselect(0);"
                + "PF('blockUIWidget').unblock();");
      } else {
        moreInfoBean.setPharmacogenomics(null);
        if (biomarkerDataType.equals(BiomarkerDataTypeEnum.OBM)) {
          moreInfoBean.loadInformationForBM(biomarkerData.getBiomarker());
        }
        if (biomarkerDataType.equals(BiomarkerDataTypeEnum.MBM)) {
          openMoreInfoGenomicData(biomarkerData.getVariants().get(0));
        } else if (biomarkerDataType.equals(BiomarkerDataTypeEnum.IBM)) {
          if (biomarkerData.getIbms() != null && biomarkerData.getIbms().size() > 0) {
            openSelectedIBM(biomarkerData.getIbms().get(0));
          } else {
            moreInfoBean.loadInformationForBM(biomarkerData.getBiomarker());
          }
        } else if (biomarkerDataType.equals(BiomarkerDataTypeEnum.FREE)) {
          openMoreInfoFreeText(biomarkerData.getCustom().get(0));
        }
        PrimeFaces.current().executeScript(
            "PrimeFaces.scrollTo(PF('drug_tab').id); "
                + "PF('drug_tab').select(0);"
                + "PF('bea_tab').unselect(0);"
                + "PF('biomarkerTab').unselect(0);"
                + "PF('blockUIWidget').unblock();"
                + "PF('pharmacogenomic_more_info_tab').unselect(0);");
      }
    }
  }
  public void deletePharmacogenomicRecommendation(String username) throws Exception {
    biomarkerBean.deletePharmacogenomicRecommendationAsBoCK(username);
    moreInfoBean.loadInformationForBM(recommendationBean.getSelectedBiomarker().getBiomarker());
    PrimeFaces.current().executeScript("PF('pharmacogenomic_more_info_dialog').hide();");
  }
  public void savePharmacogenomicRecommendation(String user) throws ESRException {
    biomarkerBean.savePharmacogenomicRecommendation(user);
    moreInfoBean.loadInformationForBM(recommendationBean.getSelectedBiomarker().getBiomarker());
    PrimeFaces.current().executeScript("PF('pharmacogenomic_more_info_dialog').hide();");
  }
  private void openMoreInfoFreeText(String biomarker) {
    List<BiomarkerDataTypeEnum> biomarkertypes = new ArrayList<>();
    biomarkertypes.add(BiomarkerDataTypeEnum.FREE);
    this.moreInfoBean.loadInformationForBiomarkerOverviewFreeText(biomarker, new ArrayList<>(),
        biomarkertypes);
  }
  private String getWDBTypeTagsEnumFromString(String s) {
    switch (s) {
      case "indel":
        return "Indel";
      case "snv":
        return "SNV";
      case "indel_germline":
        return "Indel Germline";
      case "gsmvs":
        return "gSmVs";
      case "snv_germline":
        return "SNV Germline";
      case "fusion":
        return "Fusion";
      case "cnv":
        return "CNV";
      case "sv":
        return "SV";
      case "rna":
        return "RNA";
      case "mnv":
        return "MNV";
      case "HRD / LST / TAI":
      case "TAI":
      case "LST":
      case "HRD":
        return "HRD/LST/TAI";
      case "TuBoSlides":
        return "TopArt";
      case "Signatures":
      case "Signature":
        return "Mutational Signature";
      case "Additional Information":
      case "ALT-Score / Telomere Content Ratio (log2)":
        return "ALT-Score/Telomere-Content";
      default:
        return s;
    }
  }

  public List<String> getTagsForType(BiomarkerDataTypeEnum biomarkerDataTypeEnum) {
    return getTagTypes().stream().filter(a -> a.getBiomarker_type().equals(biomarkerDataTypeEnum))
        .map(
            TagType::getBiomarker_tag).collect(Collectors.toList());
  }

  public void changePresentationStatus(String user, boolean status) throws Exception {
    this.presentationBean.getPresentation().setFinished(!status);
    getPatient().setPatient_finished(!status);
    this.presentationBean.savePresentation(user);
    this.organisationSiteBean.changePatientPresentationState(getPatient().getPid(), !status);
  }

  public void openMoreInfoGeneSummary(GeneSummary gs) {
    variantBean.setCurrentGeneSummary(gs);
    variantBean.setCurrentAlterationId(null);
    variantBean.selectGeneSummary(gs);
    List<BiomarkerDataTypeEnum> biomarkertypes = new ArrayList<>();
    biomarkertypes.add(BiomarkerDataTypeEnum.MBM);
    List<Transcript> ct = new ArrayList<>();
    List<String> tags = new ArrayList<>();
    for (String t : gs.getTypes(getShortSelectedSamples())) {
      if (getWDBTypeTagsEnumFromString(t) != null) {
        tags.add(getWDBTypeTagsEnumFromString(t));
      }
    }
    if (gs.getCanonical_transcript(getShortSelectedSamples()) != null) {
      ct.add(gs.getCanonical_transcript(getShortSelectedSamples()));
    }
    List<String> alteration1 = new ArrayList<>();
    if (gs.getVariant_on_gene(getShortSelectedSamples(), null) != null) {
      alteration1.addAll(gs.getVariant_on_gene(getShortSelectedSamples(), null));
    }
    if (gs.getPositions(getShortSelectedSamples()) != null && gs.getAlterations_overview() != null
        &&
        gs.getAlterations_overview().stream().anyMatch(
            a -> a.get("chrom") != null && a.get("position") != null && a.get("position") != null
                && a.get("base_ref") != null && a.get("base_alt") != null)) {
      for (JsonObject alteration_overview : gs.getAlterations_overview().stream().filter(
              a -> a.get("chrom") != null && a.get("position") != null && a.get("position") != null
                  && a.get("base_ref") != null && a.get("base_alt") != null)
          .collect(Collectors.toList())) {
        alteration1.add(
            alteration_overview.get("chrom").getAsString() + ":" + alteration_overview.get(
                "position").getAsString() + ":"
                + alteration_overview.get("base_ref").getAsString() + ":" + alteration_overview.get(
                "base_alt").getAsString());
      }
    }
    moreInfoBean.loadInformationFromVariants(gs.getGene(), null,
        gs.getTypes(getShortSelectedSamples()), tags,
        alteration1, gs.getVariant_on_protein(getShortSelectedSamples(), null),
        gs.getFusion_partner(getShortSelectedSamples()),
        gs.getExonic_classification(getShortSelectedSamples()),
        ct,
        gs.getFoldchange(getShortSelectedSamples()),
        gs.getRank(getShortSelectedSamples()),
        gs.getExpression(getShortSelectedSamples()),
        gs.getZscore(getShortSelectedSamples()),
        gs.getTcn_ploidy_ratio(getShortSelectedSamples()),
        gs.getCnv_types(getShortSelectedSamples()),
        gs.getSv_type(getShortSelectedSamples()),
        gs.getSamples(),
        gs.getTcn(getShortSelectedSamples()),
        biomarkertypes);
  }

  public void openMoreInfoGenomicData(GeneSummary gs, GenomicData gd) {
    variantBean.setCurrentGeneSummary(gs);
    variantBean.selectGeneSummary(gs);
    variantBean.selectGene(gd);
    openMoreInfoGenomicData(gd);
  }

  public void openMoreInfoGenomicData(GenomicData gd) {
    variantBean.setCurrentAlterationId(gd.getId().toString());
    List<String> tags = new ArrayList<>();
    if (getWDBTypeTagsEnumFromString(gd.getType()) != null) {
      tags.add(getWDBTypeTagsEnumFromString(gd.getType()));
    }
    List<String> geneTypes = new ArrayList<>();
    if (gd.getType() != null) {
      geneTypes.add(gd.getType());
    }
    List<String> alteration1 = new ArrayList<>();
    if (gd.getVariant_on_gene() != null) {
      alteration1.add(gd.getVariant_on_gene());
    }
    if (gd.getAlterations() != null && gd.getAlterations().get("chrom") != null
        && gd.getAlterations() != null && gd.getAlterations().get("position") != null
        && gd.getAlterations().get("base_alt") != null
        && gd.getAlterations().get("base_ref") != null) {
      alteration1.add(
          gd.getAlterations().get("chrom").getAsString() + ":" + gd.getAlterations().get("position")
              .getAsString() + ":" + gd.getAlterations().get("base_ref").getAsString() + ":"
              + gd.getAlterations().get("base_alt").getAsString());
    }
    List<String> alteration2 = new ArrayList<>();
    if (gd.getVariant_on_protein() != null) {
      alteration2.add(gd.getVariant_on_protein());
    }
    List<String> exonicClassification = new ArrayList<>();
    if (gd.getExonic_classification() != null) {
      exonicClassification.add(gd.getExonic_classification());
    }
    List<Transcript> canonicalTranscript = new ArrayList<>();
    if (gd.getCanonical_transcript() != null) {
      canonicalTranscript.add(gd.getCanonical_transcript());
    }
    List<BigDecimal> foldchange = new ArrayList<>();
    if (gd.getFoldchange() != null) {
      foldchange.add(gd.getFoldchange());
    }
    List<Integer> rank = new ArrayList<>();
    if (gd.getRank() != null) {
      rank.add(gd.getRank());
    }
    List<BigDecimal> rpkm = new ArrayList<>();
    if (gd.getExpression() != null) {
      rpkm.add(gd.getExpression());
    }
    List<BigDecimal> zscore = new ArrayList<>();
    if (gd.getZ_score() != null) {
      zscore.add(gd.getZ_score());
    }
    List<BigDecimal> tcnPloidyRatio = new ArrayList<>();
    if (gd.getTcn_ploidy_ratio() != null) {
      tcnPloidyRatio.add(gd.getTcn_ploidy_ratio());
    }
    List<String> cnvType = new ArrayList<>();
    if (gd.getCnv_types() != null) {
      cnvType.addAll(gd.getCnv_types());
    }
    List<String> svType = new ArrayList<>();
    if (gd.getSv_type() != null) {
      svType.add(gd.getSv_type());
    }
    List<BigDecimal> tcn = new ArrayList<>();
    if (gd.getTcn() != null) {
      tcn.add(gd.getTcn());
    }
    List<String> biosampleIds = new ArrayList<>();
    if (gd.getSample() != null) {
      biosampleIds.add(gd.getSample());
    }
    List<BiomarkerDataTypeEnum> biomarkertypes = new ArrayList<>();
    biomarkertypes.add(BiomarkerDataTypeEnum.MBM);
    moreInfoBean.loadInformationFromVariants(gd.getGene(), geneTypes, geneTypes, tags, alteration1,
        alteration2,
        gd.getGene_fusion(), exonicClassification, canonicalTranscript, foldchange, rank, rpkm,
        zscore,
        tcnPloidyRatio,
        cnvType, svType, biosampleIds, tcn, biomarkertypes);
  }

  public void openPatientFromUser(String pid) {
    clearSidebar();
    setShowSidebar(true);
    if (pid != null && !pid.isEmpty()) {
      setSearch(pid);
      searchPatient();
      commentBean.reloadComments(pid);
    }
    openPreparationSiteFromUser(pid);
  }

  public void openPatientFromIndex(String pid) {
    clearSidebar();
    if (pid != null && !pid.isEmpty()) {
      setSearch(pid);
      searchPatient();
      commentBean.reloadComments(pid);
    }
    openPreparationFromIndex(pid);
  }

  public void openPreparationFromIndex(String pid) {
    resetSelections();
    if (useIBMs()) {
      openIBMsFromIndex(pid);
    } else if (useVariants()) {
      openVariantsFromIndex(pid);
    }
  }

  public void openPreparationSiteFromUser(String pid) {
    resetSelections();
    if (useIBMs()) {
      openIBMsFromUser(pid);
    } else if (useVariants()) {
      openVariantsFromUser(pid);
    }
  }

  public boolean useIBMs() {
    return getConfig().getControl_elements().getGeneral().getUsed_views()
        .contains("Integrated Biomarker");
  }

  public boolean useVariants() {
    return getConfig().getControl_elements().getGeneral().getUsed_views()
        .contains("Genetic Biomarker");
  }

  public String getPreparationSite() {
    if (useIBMs()) {
      return "Integrated Biomarker";
    } else if (useVariants()) {
      return "Genetic Biomarker";
    }
    return "";
  }

  public void openIBMsFromIndex(String pid) {
    try {
      openIBMs(pid);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("user/integratedBiomarker.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening integrated biomarker.", e);
    }
  }

  public void openIBMsFromUser(String pid) {
    try {
      openIBMs(pid);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("integratedBiomarker.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening integrated biomarker.", e);
    }
  }

  public void openVariantsFromIndex(String pid) {
    try {
      openVariants(pid, GeneSummaryTypeEnum.LIMITED);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("user/variants.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening genetic biomarker.", e);
    }
  }

  public void openVariantsFromUser(String pid) {
    try {
      clearSidebar();
      openVariants(pid, GeneSummaryTypeEnum.LIMITED);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("variants.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening genetic biomarker.", e);
    }
  }

  public void openHome() {
    try {
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("../index.xhtml?faces-redirect=true");
    } catch (Exception e) {
      logger.error("Error opening home.", e);
    }
  }

  public void openMTBSite(List<Tumorboard> tumorboards, boolean fromKC) {
    try {
      setShowSidebar(false);
      clearSidebar();
      organisationSiteBean.initParticipants();
      organisationSiteBean.initPatients();
      boolean overview = false;
      if (tumorboards != null && !tumorboards.isEmpty()) {
        List<Tumorboard> boards = new ArrayList<>();
        for (Tumorboard tb : tumorboards) {
          if (tb.getState() == TumorboardStateEnum.Open) {
            boards.add(tb);
          }
        }
        if (!boards.isEmpty()) {
          Tumorboard board = tumorboardController
              .getSpecificTumorboard(boards.get(0).getTumorboard_id());
          if (board != null) {
            organisationSiteBean.openTumorboardRead(board);
            overview = true;
          }
        }
      }
      if (!overview) {
        organisationSiteBean.openTumorbordOverview(fromKC);
      }
    } catch (Exception e) {
      logger.error("Error opening MTB Organisation.", e);
    }
  }

  public void openPatientOverview(boolean fromIndex) {
    try {
      clearSidebar();
      patientOverviewBean.openPatientOverview(fromIndex);

    } catch (Exception e) {
      logger.error("Error opening Patients Overview.", e);
    }
  }

  public void openComments(String pid, String username) {
    try {
      biomarkerBean.setEditedBiomarkerType(null);
      commentBean.reloadComments(pid);
      commentBean.openComments(username);
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("comments.xhtml?faces-redirect=true");
    } catch (Exception e) {
      logger.error("Error opening comments.", e);
    }
  }

  public void loadPatient(String view, String username) throws Exception {
    String pid = searchPatient();
    // necessary for comment badge to work without visiting comments page
    commentBean.reloadComments(pid);
    resetSelections();

    switch (view) {
      case "/user/comments.xhtml":
        commentBean.openComments(username);
        break;
      case "/user/variants.xhtml":
        openVariantsWithRedirect(pid, GeneSummaryTypeEnum.LIMITED);
        break;
      case "/user/biomarkerOverview.xhtml":
        openBiomarkerOverviewWithRedirect(pid);
        break;
      case "/user/recommendations.xhtml":
        openRecommendationsWithRedirect(pid, username);
        break;
      case "/user/presentation.xhtml":
        openPresentationWithRedirect(pid, username);
        break;
      case "/user/otherBiomarker.xhtml":
        openOBMsWithRedirect(pid);
        break;
      case "/user/pharmacogenomic.xhtml":
        openPharmacogenomicWithRedirect(pid);
        break;
      default:
        openIBMsWithRedirect(pid);
        break;
    }
  }

  public String getView() {
    return view;
  }

  public void setView(String view) {
    this.view = view;
  }

  public String getUrl_pid() {
    return url_pid;
  }

  public void setUrl_pid(String url_pid) {
    this.url_pid = url_pid;
  }

  public String getShareSide(String pid, String view) {
    String url = getConfig().getBase().getUrl();
    switch (view) {
      case "/user/otherBiomarker.xhtml":
        url = url + "?view=cbms";
        break;
      case "/user/integratedBiomarker.xhtml":
        url = url + "?view=ibms";
        break;
      case "/user/comments.xhtml":
        url = url + "?view=comments";
        break;
      case "/user/variants.xhtml":
        url = url + "?view=variants";
        break;
      case "/user/recommendations.xhtml":
        url = url + "?view=recommendations";
        break;
      case "/user/presentation.xhtml":
        url = url + "?view=presentation";
        break;
      case "/user/pharmacogenomic.xhtml":
        url = url + "?view=pharmacogenomic";
        break;
      default:
        url = url + "?view=" + getConfig().getControl_elements().getGeneral().getStart_view();
        break;
    }
    if (pid != null) {
      url = url + "&pid=" + pid;
    }
    return url;
  }

  public void filterDataBySample() {
    filterGenomicDataBySample();
    filterPharmacogenomicDataBySample();
    filterOtherBiomarkerDataBySample();
    filterIntegratedBiomarkerDataBySample();
    moreInfoBean.resetMoreInfo();
  }

  public void filterGenomicDataBySample() {
    variantBean.filterGeneSummary(biomarkerOverviewBean.getBiomarkerDataList(),
        getShortSelectedSamples());
    biomarkerBean.filterMBM(getShortSelectedSamples());
  }

  public void filterPharmacogenomicDataBySample() {
    biomarkerBean.filterPGDB(getShortSelectedSamples());
  }

  public void filterOtherBiomarkerDataBySample() {
    biomarkerBean.filterOBM(getShortSelectedSamples());
  }

  public void filterIntegratedBiomarkerDataBySample() {
    biomarkerBean.filterIBM(getShortSelectedSamples());
    setIBMSelectedBiomarkerByType(null, getShortSelectedSamples());
  }

  public String getKDBLink(String source_id, EvidenceBaseSourceTypeEnum source_type) {
    String url =
        getConfig().getLinks().getKdbView() != null ? getConfig().getLinks().getKdbView().getUrl()
            .toString() : null;
    if (url != null && !url.isEmpty()) {
      if (source_id != null && source_type != null) {
        switch (source_type) {
          case BEA_ID:
            url = url + "beas&id=" + source_id;
            break;
          case DESCRIPTION_ID:
            url = url + "biomarker&id=" + source_id;
            break;
          case DRUG_ID:
            url = url + "drugs&id=" + source_id;
            break;
          case PATHWAY_ID:
            url = url + "pathways&id=" + source_id;
            break;
        }
        return url;
      } else {
        return url + "drugs";
      }
    } else {
      return null;
    }
  }

  public List<IntegratedBiomarkerData> getIntegratedBiomarkerByType(String subtype,
      List<String> samples) {
    List<IntegratedBiomarkerData> integratedBiomarkerData = new ArrayList<>();
    for (IBMs ibms : integratedBiomarkerBean.getUsableIBMs(samples)) {
      switch (subtype) {
        case "Basket":
          integratedBiomarkerData.add(ibms.getNewestBasket());
          break;
        case "TMB":
          integratedBiomarkerData.add(ibms.getNewestMutational_load());
          break;
      }
    }
    return integratedBiomarkerData;
  }

  public void loadPatientFromIndex(String username) throws Exception {
    if (!FacesContext.getCurrentInstance().isPostback() && view != null && !view.isEmpty()) {
      String pid = url_pid;
      if (pid != null && !pid.isEmpty()) {
        if (getPatient(pid)) {
          commentBean.reloadComments(pid);
          biomarkerOverviewBean.loadBiomarker(pid);
          switch (view) {
            case "cbms":
              loadBMs(pid);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/otherBiomarker.xhtml?faces-redirect=true");
              break;
            case "ibms":
              loadIBMs(pid);
              loadBMs(pid);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/integratedBiomarker.xhtml?faces-redirect=true");
              break;
            case "comments":
              commentBean.openComments(username);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/comments.xhtml?faces-redirect=true");
              break;
            case "variants":
              variantBean.loadVariants(pid, biomarkerOverviewBean.getBiomarkerDataList(),
                  GeneSummaryTypeEnum.LIMITED, getShortSelectedSamples());
              integratedBiomarkerBean.loadIBMs(pid);
              moreInfoBean.resetMoreInfo();
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/variants.xhtml?faces-redirect=true");
              break;
            case "recommendations":
              recommendationBean.loadBiomarkerRecommendations(pid, username);
              moreInfoBean.resetMoreInfo();
              loadBMs(pid);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/recommendations.xhtml?faces-redirect=true");
              break;
            case "presentation":
              presentationBean.loadPresentationData(pid, username);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/presentation.xhtml?faces-redirect=true");
              break;
            case "pharmacogenomic":
              loadBMs(pid);
              FacesContext.getCurrentInstance().getExternalContext()
                  .redirect("user/pharmacogenomic.xhtml?faces-redirect=true");
              break;
            default:
              switch (getConfig().getControl_elements().getGeneral().getStart_view()) {
                case "Integrated Biomarker":
                  loadIBMs(pid);
                  loadBMs(pid);
                  FacesContext.getCurrentInstance().getExternalContext()
                      .redirect("user/integratedBiomarker.xhtml?faces-redirect=true");
                  break;
                case "Genetic Biomarker":
                  variantBean.loadVariants(pid, biomarkerOverviewBean.getBiomarkerDataList(),
                      GeneSummaryTypeEnum.LIMITED, getShortSelectedSamples());
                  integratedBiomarkerBean.loadIBMs(pid);
                  moreInfoBean.resetMoreInfo();
                  FacesContext.getCurrentInstance().getExternalContext()
                      .redirect("user/variants.xhtml?faces-redirect=true");
                  break;
              }
          }
        } else {
          FacesContext.getCurrentInstance()
              .addMessage(null, new FacesMessage("Invalid Patient ID"));
        }
      } else {
        String spec_view = (view.equalsIgnoreCase("ibms") || view.equalsIgnoreCase("variants"))
            ? view.toLowerCase()
            : getConfig().getControl_elements().getGeneral().getStart_view();
        switch (spec_view) {
          case "ibms":
            clearSidebar();
            openIBMs(null);
            FacesContext.getCurrentInstance().getExternalContext()
                .redirect("user/integratedBiomarker.xhtml?faces-redirect=true");
            break;
          case "variants":
            clearSidebar();
            openVariants(null, GeneSummaryTypeEnum.LIMITED);
            FacesContext.getCurrentInstance().getExternalContext()
                .redirect("user/variants.xhtml?faces-redirect=true");
            break;
        }
      }
      url_pid = null;
      view = null;
      FacesContext.getCurrentInstance().responseComplete();
    }
  }

  public boolean isViewUsed(String view) {
    return getConfig().getControl_elements().getGeneral().getUsed_views().contains(view);
  }

  public boolean isPub() {
    return getConfig().getBase().getPub() != null && getConfig().getBase().getPub() ? true : false;
  }

  public KC_ControlElements getControlElements(){
    return getConfig().getControl_elements();
  }

  public boolean isKDBLinked() {
    return getConfig().getLinks().getKdbView() != null;
  }

  public void openKDB() {
    try {
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect(getConfig().getLinks().getKdbView().getUrl().toString());
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening BoCKbase.", e);
    }
  }

  public void checkIfURL(WDB_Reference ref) {
    if (ref != null && (ref.getUrl() == null || ref.getUrl().isEmpty())) {
      ref.setUrl(buildPMIDUrl(ref.getUrl(), ref.getReference()));
    }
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

  public void markReferenceEdited(WDB_Reference ref) {
    if (ref != null) {
      ref.setEdited(true);
    }
  }

  public boolean checkIfCustomProject(String project) {
    return getConfig().getBase().getProjects().contains(project);
  }

  public List<String> getCustomProjects() {
    return getConfig().getBase().getProjects();
  }

  public DumpOverview getCivicOverview() {
    if (dumpOverview == null) {
      try {
        DumpCaller dumpCaller = new DumpCaller();
        dumpOverview = dumpCaller.getDumpOverview();
      } catch (Exception e) {
        dumpOverview = new DumpOverviewList();
      }
    }
    return this.dumpOverview.getOverview(KnowledgeBaseEnum.CIVIC);
  }

  public DumpOverview getReactomOverview() {
    if (dumpOverview == null) {
      try {
        DumpCaller dumpCaller = new DumpCaller();
        dumpOverview = dumpCaller.getDumpOverview();
      } catch (Exception e) {
        dumpOverview = new DumpOverviewList();
      }
    }
    return this.dumpOverview.getOverview(KnowledgeBaseEnum.REACTOME);
  }

  public DumpOverview getEnsemblOverview() {
    if (dumpOverview == null) {
      try {
        DumpCaller dumpCaller = new DumpCaller();
        dumpOverview = dumpCaller.getDumpOverview();
      } catch (Exception e) {
        dumpOverview = new DumpOverviewList();
      }
    }
    return this.dumpOverview.getOverview(KnowledgeBaseEnum.ENSEMBL);
  }

  public DumpOverview getJaxOverview() {
    if (dumpOverview == null) {
      try {
        DumpCaller dumpCaller = new DumpCaller();
        dumpOverview = dumpCaller.getDumpOverview();
      } catch (Exception e) {
        dumpOverview = new DumpOverviewList();
      }
    }
    return this.dumpOverview.getOverview(KnowledgeBaseEnum.JAX);
  }

  public DumpOverview getOncoKBOverview() {
    if (dumpOverview == null) {
      try {
        DumpCaller dumpCaller = new DumpCaller();
        dumpOverview = dumpCaller.getDumpOverview();
      } catch (Exception e) {
        dumpOverview = new DumpOverviewList();
      }
    }
    return this.dumpOverview.getOverview(KnowledgeBaseEnum.ONCOKB);
  }

  public int checkIfVTagRequired(String element) {
    if (element.contains("00C- ")) {
      return 1;
    } else if (element.contains("00P- ")) {
      return 2;
    } else if (element.contains("00A- ")) {
      return 3;
    } else if (element.contains("00F- ")) {
      return 4;
    } else {
      return 0;
    }
  }

  public boolean isKnowledgeBaseCustom(String knowledgebase) {
    return getConfig().getBase().getProjects()
        .contains(knowledgebase);
  }

  public String getKnowledgebaseLink(String knowledgebase) {
    switch (knowledgebase) {
      case "MASTER":
        return "https://onkostar-master-neu.dkfz-heidelberg.de/onkostar-master/";
      case "CKB-JAX":
        return "https://ckb.jax.org/";
      case "Reactome":
        return "https://reactome.org/";
      case "OncoKB":
        return "https://www.oncokb.org/";
      case "CIViC":
        return "https://civicdb.org/";
      case "Ensembl":
        return "https://www.ensembl.org/index.html";
      default:
        return null;
    }
  }

  public void saveNewBiomarker() throws Exception {
    BiomarkerData newBiomarker = this.biomarkerOverviewBean.getNewBiomarkerData();
    newBiomarker.getCustom().set(0, this.biomarkerOverviewBean.getNewBiomarker());
    this.biomarkerOverviewBean.saveNewBiomarker();
    if (this.recommendationBean.getBiomarkerDataList() != null) {
      this.recommendationBean.getBiomarkerDataList().add(newBiomarker);
    }
  }

  public void deleteBiomarker(BiomarkerData biomarker) throws Exception {
    RecommendationCaller recommendationCaller = new RecommendationCaller();
    this.biomarkerOverviewBean.deleteBiomarker(biomarker);
    this.recommendationBean.deleteBiomarker(biomarker);
    recommendationCaller.deleteBiomarker(biomarker);
  }

  public void deleteBiomarker_(BiomarkerData biomarker, String user) {
    try {//36
      RecommendationCaller recommendationCaller = new RecommendationCaller();
      this.biomarkerOverviewBean.deleteBiomarker(biomarker);
      this.recommendationBean.deleteBiomarker(biomarker);
      recommendationCaller.deleteBiomarker(biomarker);
      biomarkerBean.switchBiomarkerUsed(biomarker.getBiomarker(), true, user);
    } catch (Exception e) {
      logger.error("Error deleting biomarker", e);
    }
  }

  public void switchBiomarkerValidation_(BiomarkerData biomarker, String user) throws Exception {
    biomarkerOverviewBean.getBiomarkerDataList().remove(biomarker);

    // get object reference from biomarker data list
    int indexOfCurrentBiomarker = recommendationBean.getBiomarkerDataList().indexOf(biomarker);
    BiomarkerData currentBiomarker = recommendationBean.getBiomarkerDataList()
        .get(indexOfCurrentBiomarker);
    currentBiomarker.getBiomarker().getBiomarker_history().add(biomarker.getBiomarker().clone());

    if (currentBiomarker.getBiomarker().getValidatedString().equals("0")) {
      currentBiomarker.getBiomarker().setValidation_user(user);
      currentBiomarker.getBiomarker().setValidation_date(LocalDateTime.now());
      currentBiomarker.getBiomarker().setValidated(null);
    } else if (currentBiomarker.getBiomarker().getValidatedString().equals("1")) {
      currentBiomarker.getBiomarker().setValidation_user(user);
      currentBiomarker.getBiomarker().setValidation_date(LocalDateTime.now());
      currentBiomarker.getBiomarker().setValidated(true);
    } else if (currentBiomarker.getBiomarker().getValidatedString().equals("2")) {
      currentBiomarker.getBiomarker().setValidation_user(user);
      currentBiomarker.getBiomarker().setValidation_date(LocalDateTime.now());
      currentBiomarker.getBiomarker().setValidated(false);
    }
    if (currentBiomarker.getValidatedString().equals("0")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(null);
    } else if (currentBiomarker.getValidatedString().equals("1")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(true);
    } else if (currentBiomarker.getValidatedString().equals("2")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(false);
    }
    currentBiomarker.getBiomarker().setState(BiomarkerStateEnum.VALIDATED);
    currentBiomarker.getBiomarker()
        .setBiomarker_version(biomarker.getBiomarker().getBiomarker_version() + 1);
    currentBiomarker.getBiomarker().setEntry_date(LocalDateTime.now());
    currentBiomarker.getBiomarker().setEntry_user(user);

    biomarkerOverviewBean.getBiomarkerDataList().add(currentBiomarker);
    biomarkerBean.saveValidateBiomarker(currentBiomarker.getBiomarker());

    new RecommendationCaller().saveValidateBiomarker(currentBiomarker);
  }

  public void switchBiomarkerValidation(BiomarkerData biomarker, String user) throws Exception {
    biomarkerOverviewBean.getBiomarkerDataList().remove(biomarker);

    // get object reference from biomarker data list
    int indexOfCurrentBiomarker = recommendationBean.getBiomarkerDataList().indexOf(biomarker);
    BiomarkerData currentBiomarker = recommendationBean.getBiomarkerDataList()
        .get(indexOfCurrentBiomarker);

    if (currentBiomarker.getValidatedString().equals("0")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(null);
    } else if (currentBiomarker.getValidatedString().equals("1")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(true);
    } else if (currentBiomarker.getValidatedString().equals("2")) {
      currentBiomarker.setValidation_user(user);
      currentBiomarker.setValidation_date(LocalDateTime.now());
      currentBiomarker.setValidated(false);
    }

    biomarkerOverviewBean.getBiomarkerDataList().add(currentBiomarker);

    new RecommendationCaller().saveValidateBiomarker(currentBiomarker);
  }

  public void saveDrugInformationAndCallAssignDialog(String user) throws Exception {
    WDB_DrugInformation drugInformation = this.moreInfoBean.getSelectedDrugInformation();
    this.moreInfoBean.saveDrugInformation(user);
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.DRUG);
    this.moreInfoBean.assignDrugInformation(drugInformation);
    PrimeFaces.current().executeScript(
        "PF('drug_info_dialog').hide();PF('drugInformationDataTable').clearFilters();PF('assign_dialog').show();");
  }

  public void saveEffectInformationAndCallAssignDialog(String user) throws Exception {
    WDB_EffectInformation effectInformation = this.moreInfoBean.getSelectedBeaObject();
    this.moreInfoBean.saveBeaInformation(user);
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.EFFECT);
    this.moreInfoBean.assignEffectInformation(effectInformation);
    PrimeFaces.current().executeScript(
        "PF('bea_dialog').hide();PF('beaInformationDataTable').clearFilters();PF('assign_dialog').show();");
  }

  public void saveBiomarkerDescriptionAndCallAssignDialog(String user) throws Exception {
    WDB_BiomarkerDescription biomarkerDescription = this.moreInfoBean.getSelectedBiomarkerDescription();
    this.moreInfoBean.saveBiomarkerDescription(user);
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.BIOMARKER);
    this.moreInfoBean.assignBiomarkerDescription(biomarkerDescription);
    PrimeFaces.current().executeScript(
        "PF('biomarkerDescriptionDialog').hide();PF('biomarkerDescriptionDataTable').clearFilters();PF('assign_dialog').show();");
  }

  public void callAssignDialog(WDB_DrugInformation drugInformation) {
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.DRUG);
    this.moreInfoBean.assignDrugInformation(drugInformation);
  }

  public void callAssignDialog(WDB_PharmacogenomicRecommendation pharmacogenomic) {
    this.recommendationBean.createAssignableRecommendations(
        AssignedRecommendationsEnum.PHARMACOGENOMIC);
    this.moreInfoBean.assignPharmacogenomicRecommendation(pharmacogenomic);
  }

  public void callAssignDialog(WDB_BiomarkerDescription biomarkerDescription) {
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.BIOMARKER);
    this.moreInfoBean.assignBiomarkerDescription(biomarkerDescription);
  }

  public void callAssignDialog(WDB_EffectInformation effectInformation) {
    this.recommendationBean.createAssignableRecommendations(AssignedRecommendationsEnum.EFFECT);
    this.moreInfoBean.assignEffectInformation(effectInformation);
  }
}

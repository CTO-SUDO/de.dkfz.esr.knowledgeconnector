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

import com.google.gson.Gson;
import de.dkfz.esr.kc_dto.biomarker.Diagnosis;
import de.dkfz.esr.kc_dto.biomarker.Morphology;
import de.dkfz.esr.kc_dto.enums.IBMEntryTypeEnum;
import de.dkfz.esr.kc_dto.enums.IBMTypeEnum;
import de.dkfz.esr.kc_dto.kc_pool.CnvPlots;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceBase;
import de.dkfz.esr.kc_dto.kc_pool.IBMs;
import de.dkfz.esr.kc_dto.kc_pool.IntegratedBiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.Lesion;
import de.dkfz.esr.kc_dto.kc_pool.MBMFile;
import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.kc_dto.kc_pool.Presentation;
import de.dkfz.esr.kc_dto.kc_pool.PresentationGene;
import de.dkfz.esr.kc_dto.kc_pool.PresentationGenes;
import de.dkfz.esr.kc_dto.kc_pool.RecommendationTrial;
import de.dkfz.esr.kc_dto.kc_pool.RecommendationWithEvidences;
import de.dkfz.esr.kc_dto.kc_pool.Sample;
import de.dkfz.esr.kc_dto.kc_pool.Therapy;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participant;
import de.dkfz.esr.kc_dto.tumorboard.TB_Patient;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.knowledgeconnector.caller.ClinicalDataCaller;
import de.dkfz.esr.knowledgeconnector.caller.GenomicDataCaller;
import de.dkfz.esr.knowledgeconnector.caller.IBMCaller;
import de.dkfz.esr.knowledgeconnector.caller.MTBCaller;
import de.dkfz.esr.knowledgeconnector.caller.PresentationCaller;
import de.dkfz.esr.knowledgeconnector.caller.RecommendationCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.utility.Tuple;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.timeline.TimelineEvent;
import org.primefaces.model.timeline.TimelineEvent.Builder;
import org.primefaces.model.timeline.TimelineModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class PresentationBean implements Serializable {

  private static final long serialVersionUID = 4L;
  private final Logger logger = LoggerFactory.getLogger(PresentationBean.class);

  private final RecommendationCaller recommendationCaller = new RecommendationCaller();
  private final PresentationCaller presentationCaller = new PresentationCaller();
  private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
  private Presentation presentation;
  private List<RecommendationWithEvidences> recommendations;
  private List<RecommendationWithEvidences> diagnosticBiomarkers;
  private List<RecommendationWithEvidences> prognosticBiomarkers;
  private List<IBMs> ibms;
  private List<CnvPlots> plots;
  private Patient patient;
  private String selectedSample;
  private String pid;
  private String editingUser;
  private String username;
  private TimelineModel<String, ?> model;
  private boolean selectable = true;
  private boolean zoomable = true;
  private boolean moveable = true;
  private boolean stackEvents = true;
  private String eventStyle = "box";
  private boolean showCurrentTime = true;
  private boolean showNavigation = false;
  private LocalDateTime start;
  private LocalDateTime end;
  private String sampleForReport;
  private boolean download;
  private float fontSize;
  private List<String> mtb_files;
  private String mtb_file;

  public TimelineModel<String, ?> getModel() {
    return model;
  }

  public void setModel(TimelineModel<String, ?> model) {
    this.model = model;
  }

  public boolean isSelectable() {
    return selectable;
  }

  public void setSelectable(boolean selectable) {
    this.selectable = selectable;
  }

  public boolean isZoomable() {
    return zoomable;
  }

  public void setZoomable(boolean zoomable) {
    this.zoomable = zoomable;
  }

  public boolean isMoveable() {
    return moveable;
  }

  public void setMoveable(boolean moveable) {
    this.moveable = moveable;
  }

  public boolean isStackEvents() {
    return stackEvents;
  }

  public void setStackEvents(boolean stackEvents) {
    this.stackEvents = stackEvents;
  }

  public String getEventStyle() {
    return eventStyle;
  }

  public void setEventStyle(String eventStyle) {
    this.eventStyle = eventStyle;
  }

  public boolean isShowCurrentTime() {
    return showCurrentTime;
  }

  public void setShowCurrentTime(boolean showCurrentTime) {
    this.showCurrentTime = showCurrentTime;
  }

  public boolean isShowNavigation() {
    return showNavigation;
  }

  public void setShowNavigation(boolean showNavigation) {
    this.showNavigation = showNavigation;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public void setStart(LocalDateTime start) {
    this.start = start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public void setEnd(LocalDateTime end) {
    this.end = end;
  }

  public String getPid() {
    return pid;
  }

  public void setPid(String pid) {
    this.pid = pid;
  }

  private List<String> downloadsAvailable;

  public List<String> getDownloadsAvailable() {
    return downloadsAvailable;
  }


  public void setDownloadsAvailable(List<String> downloadsAvailable) {
    this.downloadsAvailable = downloadsAvailable;
  }

  public List<String> hasDownloadsCheck(String pid) {
    GenomicDataCaller genomicDataCaller = new GenomicDataCaller();
    return genomicDataCaller.getDownloadNames(pid);
  }

  public StreamedContent getStreamedContentForFile(String name) {
    GenomicDataCaller genomicDataCaller = new GenomicDataCaller();
    MBMFile file = genomicDataCaller.getMBMFile(name);
    ByteArrayInputStream s = new ByteArrayInputStream(file.getFile());
    return DefaultStreamedContent.builder()
        .contentType(file.getFile_type())
        .name(file.getFile_name())
        .stream(() -> s)
        .build();
  }
  public List<PresentationGene> getSelectedGenesBySample(List<String> samples) {
    return samples != null && !samples.isEmpty() ? presentation.getGenes().getGenes().stream()
        .filter(a -> a.getSample() == null || samples.contains(a.getSample()))
        .collect(Collectors.toList()) : new ArrayList<>();
  }

  public String buildTrialUrl(RecommendationTrial trial) {
    if (trial.getUrl() == null || trial.getUrl().isEmpty()) {
      if (trial.getNct_id() != null) {
        String nctString = trial.getNct_id().trim();
        if (nctString.matches("NCT(.*)")) {
          String[] array = nctString.split("NCT", 2);
          try {
            String nct = array[1].trim();
            Integer.parseInt(nct);
            return "https://www.clinicaltrials.gov/ct2/show/NCT" + nct;
          } catch (NumberFormatException ignored) {
            return trial.getUrl();
          }
        }
      }
    }
    return trial.getUrl();
  }

  public void updateFontSize(float fontSize) throws Exception {
    setFontSize(fontSize);
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("presentation.xhtml?faces-redirect=true");
    FacesContext.getCurrentInstance().responseComplete();
  }

  public float getFontSizeS() {
    return (float) 1;
  }

  public float getFontSizeM() {
    return 1.5f;
  }

  public float getFontSizeL() {
    return (float) 2;
  }

  public float getFontSize() {
    return fontSize;
  }

  public void setFontSize(float fontSize) {
    this.fontSize = fontSize;
  }



  public String getSampleForReport() {
    return sampleForReport;
  }

  public void setSampleForReport(String sampleForReport) {
    this.sampleForReport = sampleForReport;
  }

  public String getSelectedSample() {
    return selectedSample;
  }

  public void setSelectedSample(String selectedSample) {
    this.selectedSample = selectedSample;
  }

  public Patient getPatient() {
    return patient;
  }

  public void setPatient(Patient patient) {
    this.patient = patient;
  }

  public Presentation getPresentation() {
    return presentation;
  }

  public void setPresentation(Presentation presentation) {
    this.presentation = presentation;
  }

  public List<RecommendationWithEvidences> getRecommendations() {
    return recommendations;
  }

  public void setRecommendations(
      List<RecommendationWithEvidences> recommendations) {
    this.recommendations = recommendations;
  }

  public List<IBMs> getIbms() {
    return ibms;
  }

  public void setIbms(List<IBMs> ibms) {
    this.ibms = ibms;
  }

  public String getEditingUser() {
    return editingUser;
  }

  public void setEditingUser(String editingUser) {
    this.editingUser = editingUser;
  }

  public String getAllSignaturesAsString(List<IntegratedBiomarkerData> signatures) {
    StringBuilder sigs = new StringBuilder();
    for (IntegratedBiomarkerData s : signatures) {
      if (sigs.length() != 0) {
        sigs.append(", ");
      }
      sigs.append(s.getName());
    }
    return sigs.toString();
  }

  public List<CnvPlots> loadCnvPlots(String pid) {
    if (pid != null && !pid.isEmpty()) {
      IBMCaller ibmCaller = new IBMCaller();
      return ibmCaller.getCnvPlots(pid);
    } else {
      return new ArrayList<>();
    }
  }

  public void loadPresentationData(String pid, String username)
      throws ExecutionException, InterruptedException {
    if (pid != null && !pid.isEmpty()) {
      ClinicalDataCaller clinicalDataCaller = new ClinicalDataCaller();
      IBMCaller ibmCaller = new IBMCaller();
      CompletableFuture<List<String>> hasDownloadsCheck = CompletableFuture.supplyAsync(
          () -> hasDownloadsCheck(pid));
      CompletableFuture<List<CnvPlots>> loadCNV = CompletableFuture.supplyAsync(
          () -> loadCnvPlots(pid));
      CompletableFuture<Presentation> loadPresentation = CompletableFuture.supplyAsync(
          () -> presentationCaller.getPresentation(pid));

      CompletableFuture<Patient> loadPatient = CompletableFuture.supplyAsync(
          () -> clinicalDataCaller.getPatient(pid));

      CompletableFuture<List<IBMs>> loadIBMs = CompletableFuture.supplyAsync(
          () -> ibmCaller.getIBMs(pid));

      CompletableFuture<Void> allFinished = CompletableFuture.allOf(hasDownloadsCheck, loadCNV,
          loadPresentation, loadPatient, loadIBMs);
      allFinished.get();

      setPatient(loadPatient.get());
      setPresentation(loadPresentation.get());
      setDownloadsAvailable(hasDownloadsCheck.get());
      setPlots(loadCNV.get());
      setIbms(loadIBMs.get());

      editingUser = username;
      List<RecommendationWithEvidences> recs = recommendationCaller.getRecommendationsWithEvidences(
          pid);
      recommendations = recs.stream().filter(
          a -> !a.getBasket().equals("Diagnostic Biomarker") && !a.getBasket()
              .equals("Prognostic Biomarker")).collect(Collectors.toList());
      diagnosticBiomarkers = recs.stream().filter(a -> a.getBasket().equals("Diagnostic Biomarker"))
          .collect(Collectors.toList());
      prognosticBiomarkers = recs.stream().filter(a -> a.getBasket().equals("Prognostic Biomarker"))
          .collect(Collectors.toList());
      handleNewPriorityIndices();

      if (ibms != null && !ibms.isEmpty()) {
        setSelectedSample(ibms.get(0).getBiosample_id());
        Sample bs = this.patient.getSamples().stream()
            .filter(a -> a.getSample().equals(selectedSample)).findFirst()
            .orElse(null);
        if (bs != null && this.presentation != null) {
          this.presentation.setAnalysis(bs.getSequencing());
        }
      } else {
        setSelectedSample(null);
        this.presentation.setAnalysis("");
      }
    } else {
      this.ibms = new ArrayList<>();
      presentation = null;
      this.recommendations = new ArrayList<>();
    }
    this.pid = pid;
    model = new TimelineModel<>();
    end = LocalDateTime.now();
    List<Therapy> therapies = patient.getTherapies();
    if (therapies != null && !therapies.isEmpty()) {
      therapies.sort(null);
      start = therapies.get(0).getTherapy_start();
      for (Therapy t : therapies) {
        String name = (t.getTherapy_start() != null ? t.getTherapy_start().format(dateTimeFormatter) : "") + (
            t.getTherapy_end() != null ? " - " + t.getTherapy_end()
                .format(dateTimeFormatter) : "") + " "
            + t.getTherapy();
        if(t.getTherapy_start() != null){
        Builder eventBuilder = TimelineEvent.builder()
            .startDate(t.getTherapy_start()).data(name);

        if (t.getTherapy_end() != null) {
          eventBuilder.endDate(t.getTherapy_end());
        }
        TimelineEvent event = eventBuilder.build();
        model.add(event);
        }
      }
    } else {
      start = LocalDateTime.now();
    }
  }

  public List<String> getSelectedSampleList() {
    List<String> l = new ArrayList<>();
    l.add(selectedSample);
    return l;
  }

  public String getTumorboard(List<Tumorboard> tb) {
    if (tb != null && !tb.isEmpty()) {
      tb.sort(null);
      return tb.get(0).getDate() != null ? tb.get(0).getDate()
          .format(dateTimeFormatter) : "";
    } else {
      return "";
    }
  }

  public String getDateFormated(LocalDateTime date) {
    return date != null ? date.format(dateTimeFormatter) : " - ";
  }

  public int totalTopArtScore(IntegratedBiomarkerData biomarkerData) {
    int hrd = biomarkerData.getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() == null
        ? 0
        : biomarkerData.getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue();
    int germline =
        biomarkerData.getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue() == null
            ? 0
            : biomarkerData.getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue();
    int mutSigs =
        biomarkerData.getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue() == null
            ? 0
            : biomarkerData.getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue();
    int somatic =
        biomarkerData.getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue() == null
            ? 0
            : biomarkerData.getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue();

    return hrd + germline + mutSigs + somatic;
  }

  public boolean isP_Tag(IntegratedBiomarkerData data) {
    if (data == null || data.getType() != IBMTypeEnum.TOPART) {
      return false;
    }

    int mutSig = data.getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue() == null
        ? 0
        : data.getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue();
    int hrdLst = data.getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() == null
        ? 0
        : data.getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue();
    int somatic = data.getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue() == null
        ? 0
        : data.getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue();
    int germline = data.getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue() == null
        ? 0
        : data.getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue();

    return (mutSig > 0 || hrdLst > 0) && ((mutSig + hrdLst + somatic + germline) == 3);
  }

  public List<String> getSampleIDs() {
    if (ibms != null) {
      return ibms.stream().map(IBMs::getBiosample_id).distinct().collect(Collectors.toList());
    } else {
      return new ArrayList<>();
    }
  }

  public void savePresentation(String user) throws Exception {
    this.presentation.setUser(user);
    this.presentationCaller.savePresentation(this.presentation);

    for (RecommendationWithEvidences recommendation : recommendations) {
      this.recommendationCaller.saveRecommendationWithEvidences(recommendation);
    }

    for (RecommendationWithEvidences recommendation : diagnosticBiomarkers) {
      this.recommendationCaller.saveRecommendationWithEvidences(recommendation);
    }

    for (RecommendationWithEvidences recommendation : prognosticBiomarkers) {
      this.recommendationCaller.saveRecommendationWithEvidences(recommendation);
    }
    loadPresentationData(pid, username);
    MessageUtil.get().addInfoMessage("Presentation saved successfully.");
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  public List<Lesion> getLesions() {
    return this.patient != null ? this.patient.getLesions() : new ArrayList<>();
  }

  public void lowerPriorityIndex(RecommendationWithEvidences recommendation) {
    for (RecommendationWithEvidences rec : recommendations) {
      if (rec.getPriority_index() == recommendation.getPriority_index() - 1
          && !rec.getId().equals(recommendation.getId())) {
        rec.setPriority_index(rec.getPriority_index() + 1);
      }
    }
    recommendation.setPriority_index(recommendation.getPriority_index() - 1);
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  public void raisePriorityIndex(RecommendationWithEvidences recommendation) {
    for (RecommendationWithEvidences rec : recommendations) {
      if (rec.getPriority_index() == recommendation.getPriority_index() + 1
          && !rec.getId().equals(recommendation.getId())) {
        rec.setPriority_index(rec.getPriority_index() - 1);
      }
    }
    recommendation.setPriority_index(recommendation.getPriority_index() + 1);
    PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
  }

  private void sortRecommendations() {
    this.recommendations.sort(Comparator.comparing(RecommendationWithEvidences::getOrder_nr));
  }

  public List<RecommendationWithEvidences> getRecommendationsByPriorityIndex() {
    return this.recommendations.stream()
        .sorted(Comparator.comparing(RecommendationWithEvidences::getPriority_index))
        .collect(Collectors.toList());
  }


  public List<Tuple<RecommendationWithEvidences, RecommendationWithEvidences>> getSortedRecommendationsAsTuples() {
    List<Tuple<RecommendationWithEvidences, RecommendationWithEvidences>> data = new ArrayList<>();
    List<RecommendationWithEvidences> recommendations = getRecommendationsByPriorityIndex();
    for (int i = 0; i < recommendations.size(); i++) {
      if (i % 2 != 0) {
        continue;
      }
      Tuple<RecommendationWithEvidences, RecommendationWithEvidences> tuple = new Tuple<>();
      tuple.setX(recommendations.get(i));
      if (i + 1 < recommendations.size()) {
        tuple.setY(recommendations.get(i + 1));
      } else {
        tuple.setY(null);
      }
      data.add(tuple);
    }

    return data;
  }

  private int getHighestPriorityIndex() {
    return this.recommendations.stream()
        .mapToInt(RecommendationWithEvidences::getPriority_index)
        .max()
        .orElse(-1);
  }

  private boolean containsNewRecommendation() {
    return this.recommendations.stream()
        .anyMatch(rec -> rec.getPriority_index().equals(-1));
  }

  private void handleNewPriorityIndices() {
    // set each priority index to order number if no index is set
    if (getHighestPriorityIndex() == -1) {
      for (RecommendationWithEvidences rec : recommendations) {
        rec.setPriority_index(rec.getOrder_nr());
      }
    } else {
      // set highest priority for new index
      while (containsNewRecommendation()) {
        this.recommendations.stream()
            .filter(rec -> rec.getPriority_index().equals(-1))
            .findAny().ifPresent(newRec -> newRec.setPriority_index(getHighestPriorityIndex() + 1));
      }
    }
    sortRecommendations();
  }

  public String findPloidy(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.PLOIDY) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.PLOIDY).getEntryByType(IBMEntryTypeEnum.PLOIDY)
        != null
        && ibm.getNewestEntryByType(IBMTypeEnum.PLOIDY).getEntryByType(IBMEntryTypeEnum.PLOIDY)
        .getStringValue() != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.PLOIDY).getEntryByType(IBMEntryTypeEnum.PLOIDY)
          .getStringValue();
    } else {
      return "";
    }
  }

  public String findPurity(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.PURITY) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.PURITY).getEntryByType(IBMEntryTypeEnum.PURITY)
        != null
        && ibm.getNewestEntryByType(IBMTypeEnum.PURITY).getEntryByType(IBMEntryTypeEnum.PURITY)
        .getStringValue() != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.PURITY).getEntryByType(IBMEntryTypeEnum.PURITY)
          .getStringValue() + "%";
    } else {
      return "";
    }
  }

  public float findTMB(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);

    Float TMB = (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.TMB) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.TMB) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.TMB)
        .getFloatValue() != null)
        ? ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.TMB)
        .getFloatValue() : null;

    if (TMB != null) {
      return TMB;
    } else {
      return -1;
    }
  }

  public String findHRD(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.HRD)
        != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.HRD)
        .getStringValue() != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.HRD)
          .getStringValue();
    } else {
      return "";
    }
  }

  public String findLST(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.LST)
        != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.LST)
        .getStringValue() != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.LST)
          .getStringValue();
    } else {
      return "";
    }
  }

  public String getHLATypesFromSample(String sampleID) {
    return "";
  }
  public String findTAI(String sampleID) {
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI) != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.TAI)
        != null
        && ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.TAI)
        .getStringValue() != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.HRD_LST_TAI).getEntryByType(IBMEntryTypeEnum.TAI)
          .getStringValue();
    } else {
      return "";
    }
  }

  public void startDownload(String username) {
    this.sampleForReport = this.selectedSample;
    this.download = true;
    this.username = username.replaceAll("\\s+", "");
  }


  public boolean existCNVImage(String sample_id) {
    return getPlots().stream().anyMatch(
        a -> a.getSample_id().equals(sample_id) && a.isCnv_plot_baf() != null
            && !a.isCnv_plot_baf());
  }

  public StreamedContent getCnvImage() {
    byte[] buffer;
    FacesContext fc = FacesContext.getCurrentInstance();
    String sample_id = fc.getExternalContext().getRequestParameterMap().get("cnv_sample_id");
    if (fc.getRenderResponse()) {
      // Rendering the HTML. Return a stub StreamedContent so
      // that it will generate right URL.
      return new DefaultStreamedContent();
    } else {
      // Browser is requesting the image. Return a real
      // StreamedContent with the image bytes.
      buffer = plots.stream().filter(
          a -> a.getSample_id().equals(sample_id) && (a.isCnv_plot_baf() == null
              || !a.isCnv_plot_baf())).map(
          CnvPlots::getFile).findFirst().orElse(null);
      if (buffer != null) {
        InputStream input = new ByteArrayInputStream(buffer);
        return DefaultStreamedContent.builder().contentType("image/png").name("CNV")
            .stream(() -> input).build();
      } else {
        return null;
      }
    }
  }

  public StreamedContent getCnvBafImage() {
    byte[] buffer;
    FacesContext fc = FacesContext.getCurrentInstance();
    String sample_id = fc.getExternalContext().getRequestParameterMap().get("cnv_sample_id");
    if (fc.getRenderResponse()) {
      // Rendering the HTML. Return a stub StreamedContent so
      // that it will generate right URL.
      return new DefaultStreamedContent();
    } else {
      // Browser is requesting the image. Return a real
      // StreamedContent with the image bytes.
      buffer = plots.stream().filter(
          a -> a.getSample_id().equals(sample_id) && a.isCnv_plot_baf() != null
              && a.isCnv_plot_baf()).map(
          CnvPlots::getFile).findFirst().orElse(null);
      if (buffer != null) {
        InputStream input = new ByteArrayInputStream(buffer);
        return DefaultStreamedContent.builder().contentType("image/png").name("CNV")
            .stream(() -> input).build();
      } else {
        return null;
      }
    }
  }

  public boolean existCNVBafImage(String sample_id) {
    return getPlots().stream().anyMatch(
        a -> a.getSample_id().equals(sample_id) && a.isCnv_plot_baf() != null
            && a.isCnv_plot_baf());
  }

  public List<CnvPlots> getPlots() {
    return plots;
  }

  public void setPlots(List<CnvPlots> plots) {
    this.plots = plots;
  }

  @PostConstruct
  public void init() {
    this.recommendations = new ArrayList<>();
    this.ibms = new ArrayList<>();
    this.download = false;
    this.fontSize = 1;
    try {
      setMtb_files(getMTBTemplateFiles());
      if (getMtb_files() != null && !getMtb_files().isEmpty()) {
        setMtb_file(getMtb_files().get(getMtb_files().size() - 1));
      }
    } catch (Exception e) {
      //ToDo Errorhandling
    }
  }

  public List<String> getMtb_files() {
    return mtb_files;
  }

  public void setMtb_files(List<String> mtb_files) {
    this.mtb_files = mtb_files;
  }

  public String getMtb_file() {
    return mtb_file;
  }

  public void setMtb_file(String mtb_file) {
    this.mtb_file = mtb_file;
  }

  public List<String> getMTBTemplateFiles() throws IOException {
    List<String> files = new ArrayList<>();
    Document doc;
    if (ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_reports().getUse_proxy()
        && ServerConfig.get().getKnowledgeconnector().getProxy() != null
        && ServerConfig.get().getKnowledgeconnector().getProxy().getHttps() != null
        && ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl() != null) {
      doc = Jsoup.connect(
              ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_reports().getUrl()
                  .toString())
          .proxy(
              ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                  .getUrl().getHost(),
              ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                  .getUrl().getPort()).get();
    } else {
      doc = Jsoup.connect(
          ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_reports().getUrl()
              .toString()).get();
    }
    for (Element file : doc.select("html body table tbody tr td a tt")) {
      files.add(file.text());
    }
    return files;
  }

  public boolean useQuestion() {
    return ServerConfig.get().getKnowledgeconnector().getBase().getMtb_question() != null
        ? ServerConfig.get().getKnowledgeconnector().getBase().getMtb_question() : false;
  }

  public String getSelectedMTBReportFile(String template_file) throws ESRException {
    try {
      URL url = new URL(
          ServerConfig.get().getKnowledgeconnector().getLinks().getMtb_reports().getUrl() + "/"
              + template_file);
      HttpURLConnection httpURLConnection;
      //Interal Proxy:Local + Path to Server; Docker with ${KC_URL}; KC und Word js Server identisch über URL;
      //External Proxy:
      if (ServerConfig.get().getKnowledgeconnector()
          .getLinks().getMtb_report_js().getUse_proxy() &&
          ServerConfig.get().getKnowledgeconnector().getProxy() != null &&
          ServerConfig.get().getKnowledgeconnector().getProxy().getHttps() != null
          && ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl() != null) {
        Proxy proxy = new Proxy(Type.HTTP,
            new InetSocketAddress(
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                    .getUrl().getHost(),
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                    .getUrl().getPort()));
        logger.debug("Get Selected MTB Report File with proxy '{}' and URL '{}'.",
            ServerConfig.get().getKnowledgeconnector().getProxy().getHttps()
                .getUrl().getHost(), ServerConfig.get().getKnowledgeconnector()
                .getLinks().getMtb_report_js().getUrl());
        httpURLConnection = (HttpURLConnection) url.openConnection(proxy);
      } else {
        logger.debug("Get Selected MTB Report File without proxy and URL '{}'.",
            ServerConfig.get().getKnowledgeconnector()
                .getLinks().getMtb_report_js().getUrl());
        httpURLConnection = (HttpURLConnection) url.openConnection();
      }
      if (httpURLConnection.getResponseCode() == HttpURLConnection.HTTP_OK) {
        InputStream inputStream = httpURLConnection.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
          byteArrayOutputStream.write(buffer, 0, bytesRead);
        }
        inputStream.close();
        byteArrayOutputStream.close();
        httpURLConnection.disconnect();
        return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
      } else {
        throw new ESRException(
            "Error getting MTB Report file with '" + httpURLConnection.getResponseCode() + "'.");
      }
    } catch (Exception e) {
      throw new ESRException("Error getting MTB Report file.", e);
    }
  }

  public String getOutput() {
    return getPid() + "_" + getMtb_file();
  }

  public String getReportAnalysis() {
    if (getPresentation() == null) {
      return "-";
    }
    String analysis = "";
    if (getSampleIDs() != null && getSampleIDs().size() > 1) {
      Sample bs = this.patient.getSamples().stream()
          .filter(a -> a.getSample().equals(sampleForReport)).findFirst()
          .orElse(null);
      if (bs != null) {
        analysis = bs.getSequencing();
      }
    } else {
      analysis = presentation.getAnalysis();
    }

    if (StringUtils.isNotBlank(analysis)) {
      return analysis.replace("WES", "Whole-Exome-Sequenzierung")
          .replace("WGS", "Whole-Genome-Sequenzierung")
          .replace("RNA", "Transkriptom-Sequenzierung")
          .replace("+", " und ");
    } else {
      return "-";
    }
  }

  public String getReportAdditionalInformation() {
    if (presentation == null) {
      return "";
    }
    return replaceHTMLTagsInFreetexts(
        presentation.getAdditional_information());
  }

  public String getReportComment() {
    if (presentation == null) {
      return "";
    }
    return replaceHTMLTagsInFreetexts(presentation.getComment());
  }

  public String getSuggestions() {
    return getJsonRecommendation(getRecommendationsByPriorityIndex());
  }

  public String getJsonPrognosticBiomarkers() {
    return getJsonRecommendation(getPrognosticBiomarkers());
  }

  public String getJsonDiagnosticBiomarkers() {
    return getJsonRecommendation(getDiagnosticBiomarkers());
  }

  private String getJsonRecommendation(List<RecommendationWithEvidences> allRecommendations) {
    List<RecommendationWithEvidences> recommendations = new ArrayList<>();
    if (allRecommendations != null && !allRecommendations.isEmpty()) {
      for (RecommendationWithEvidences rec : allRecommendations) {
        if (rec.getSelected()) {
          recommendations.add(rec);
        }
      }
    }
    if (!recommendations.isEmpty()) {
      //Map to create Suggestion Table
      List<Map<String, Object>> suggestionList = new ArrayList<>();
      for (RecommendationWithEvidences recommendation : recommendations) {
        String suggestionString = recommendation.getBasket();
        if (recommendation.getFunction() != null && StringUtils.isNotBlank(
            recommendation.getFunction().getOutput())) {
          suggestionString = recommendation.getFunction().getOutput_DE();
        }
        suggestionString = suggestionString.replace(" or ", " oder ");
        suggestionString = suggestionString.replace(" + ", " und ");
        Map<String, Object> replace = new HashMap<>();
        replace.put("name", suggestionString);
        replace.put("ebase", recommendation.getCumulative_evidence());
        replace.put("freetext", replaceHTMLTagsInFreetexts(recommendation.getFree_text()));
        replace.put("priority", recommendation.getPriority().toString());
        List<Map<String, String>> evidencesList = new ArrayList<>();
        for (EvidenceBase eb : recommendation.getAllFindings()) {
          evidencesList.add(getEvidenceMap(eb, "Findings,"));
        }
        for (EvidenceBase eb : recommendation.getAllReferences()) {
          evidencesList.add(getEvidenceMap(eb, "Reference,"));
        }
        for (EvidenceBase eb : recommendation.getAllGenerals()) {
          evidencesList.add(getEvidenceMap(eb, "General Information"));
        }
        for (RecommendationTrial eb : recommendation.getTrials()) {
          evidencesList.add(getEvidenceMap(eb, "Study,"));
        }
        replace.put("evidences", evidencesList);
        suggestionList.add(replace);
      }
      Gson gson = new Gson();
      return gson.toJson(suggestionList);
    }
    return "[]";
  }

  public String getDiagnostics() {
    List<RecommendationWithEvidences> allRecommendations = getRecommendationsByPriorityIndex();
    List<String> diagnostics = new ArrayList<>();
    diagnostics.add("Humangenetische Beratung");
    diagnostics.add("Rebiopsie");
    diagnostics.add("Erweiterte Diagnostik mit einem RNA-basierten Fusionspanel");
    diagnostics.add("Diagnostische oder Histopathologische Reevaluation");
    diagnostics.add("Prognostic Biomarker");
    diagnostics.add("Diagnostic Biomarker");
    diagnostics.add("Pharmacogenomic Biomarker");
    diagnostics.add("Keine Empfehlung für eine zielgerichtete Therapie");

    List<String> recommendations = new ArrayList<>();
    if (allRecommendations != null && !allRecommendations.isEmpty()) {
      for (RecommendationWithEvidences rec : allRecommendations.stream()
          .filter(a -> diagnostics.contains(a.getBasket())).collect(Collectors.toList())) {
        recommendations.add(rec.getBasket());
      }
    }
    Gson gson = new Gson();
    return gson.toJson(recommendations.stream().distinct().collect(Collectors.toList()));
  }

  public String getJsonTrials() {
    List<RecommendationWithEvidences> allRecommendations = getRecommendationsByPriorityIndex();
    List<Map<String, Object>> trials = new ArrayList<>();
    if (allRecommendations != null && !allRecommendations.isEmpty()) {
      List<List<RecommendationTrial>> recommendationTrials = allRecommendations.stream()
          .filter(a -> a.getTrials() != null && !a.getTrials()
              .isEmpty()).map(RecommendationWithEvidences::getTrials).collect(Collectors.toList());
      for (List<RecommendationTrial> rcs : recommendationTrials) {
        for (RecommendationTrial rc : rcs) {
          Map<String, Object> trial = new HashMap<>();
          trial.put("trial", rc.getTrial());
          trial.put("registry_id", rc.getNct_id());
          trial.put("description", rc.getDescription());
          trials.add(trial);
        }
      }
    }
    Gson gson = new Gson();
    return gson.toJson(trials);
  }

  public String getComplexTherapies() {
    if (getPatient() != null && getPatient().getTherapies() != null
        && !getPatient().getTherapies().isEmpty()) {
      List<Map<String, Object>> therapies = new ArrayList<>();
      for (Therapy therapy : getPatient().getTherapies()) {
        Map<String, Object> replace = new HashMap<>();
        replace.put("therapy", therapy.getTherapy());
        replace.put("best_response", therapy.getBest_response());
        StringBuilder date = new StringBuilder();
        if (therapy.getTherapy_start() != null && therapy.getTherapy_end() != null) {
          date.append(therapy.getTherapy_start().format(dateTimeFormatter))
              .append(" - ")
              .append(therapy.getTherapy_end().format(dateTimeFormatter));
        } else if (therapy.getTherapy_start() != null) {
          date.append(therapy.getTherapy_start().format(dateTimeFormatter));
        }
        replace.put("date", date.toString());
        therapies.add(replace);
      }
      Gson gson = new Gson();
      return gson.toJson(therapies);
    } else {
      return "[]";
    }
  }
  private Map<String, String> getEvidenceMap(EvidenceBase eb, String prefix) {
    String state = "";
    Map<String, String> singleEvidenceMap = new HashMap<>();
    if ("General Information".equals(prefix)) {
      if (StringUtils.isBlank(eb.getReport_textWithoutTags())) {
        return singleEvidenceMap;
      }
      singleEvidenceMap.put("type", prefix);
    } else if (eb.getEvidence_state() == null) {
      return singleEvidenceMap;
    } else {
      state = eb.getEvidence_state().toString();
      singleEvidenceMap.put("type", prefix + state);
    }
    if (eb.getReport_textWithoutTags() != null && !eb.getReport_textWithoutTags().equals("")) {
      StringBuilder repreftext = new StringBuilder(eb.getReport_textWithoutTags());
      if (eb.getReferences() != null && eb.getReferences().size() > 0 && !eb
          .getReferences().get(0).getReference().equals("")) {
        repreftext.append(" (").append(eb.getReferences().get(0).getReference());
        if (eb.getReferences().size() > 1) {
          for (int i = 1; i < eb.getReferences().size(); i++) {
            if (eb.getReferences().get(i).getReference() != null && !eb.getReferences()
                .get(i).getReference().equals("")) {
              repreftext.append(", ").append(eb.getReferences().get(i).getReference());
            }
          }
        }
        repreftext.append(")");
      }
      singleEvidenceMap.put("text",
          replaceHTMLTagsInFreetexts(repreftext.toString()));
    }

    return singleEvidenceMap;
  }

  private Map<String, String> getEvidenceMap(RecommendationTrial trial, String prefix) {
    String state = "";
    Map<String, String> singleEvidenceMap = new HashMap<>();
    if (trial.getAvailability() != null) {
      state = trial.getAvailability().toString();
      singleEvidenceMap.put("type", prefix + state);
      String repreftext = "";
      if (trial.getNct_id() != null && !trial.getNct_id().isEmpty()) {
        repreftext = repreftext + trial.getNct_id();
        if (trial.getTrial() != null && !trial.getTrial().isEmpty()) {
          repreftext = repreftext + ", " + trial.getTrial();
        } else if (trial.getUrl() != null && !trial.getUrl().isEmpty()) {
          repreftext = repreftext + ", " + trial.getUrl();
        }
      } else if (trial.getTrial() != null && !trial.getTrial().isEmpty()) {
        repreftext = repreftext + trial.getTrial();
        if (trial.getUrl() != null && !trial.getUrl().isEmpty()) {
          repreftext = repreftext + ", " + trial.getUrl();
        }
      } else if (trial.getUrl() != null && !trial.getUrl().isEmpty()) {
        repreftext = repreftext + trial.getUrl();
      }

      if (trial.getDescription() != null && !trial.getDescription().isEmpty()
          && !repreftext.isEmpty()) {
        repreftext = repreftext + ": " + trial.getDescription();
      } else if (trial.getDescription() != null && !trial.getDescription().isEmpty()) {
        repreftext = repreftext + trial.getDescription();
      }

      singleEvidenceMap.put("text",
          replaceHTMLTagsInFreetexts(repreftext));
      singleEvidenceMap.put("registry_id", trial.getNct_id());
      singleEvidenceMap.put("trial", trial.getTrial());
    }
    return singleEvidenceMap;
  }

  private String replaceHTMLTagsInFreetexts(String freeText) {
    Document doc = Jsoup.parse(freeText);
    return doc.text();
  }

  public String getGermlines() {
    if (getPresentation() == null) {
      return "";
    }
    String sampleForReport = getSampleForReport();
    PresentationGenes germlineGenes = getPresentation().getGenes();
    //prepare germlines from presentation to table values
    List<Map<String, String>> germlinesList = new ArrayList<>();
    if (germlineGenes != null
        && !germlineGenes.getGenes().isEmpty()) {
      for (PresentationGene germline : germlineGenes.getGenes()) {
        if (germline.getSelected() && (StringUtils.isBlank(sampleForReport)
            || sampleForReport.equalsIgnoreCase(germline.getSample()))) {
          HashMap<String, String> germlinesMap = new HashMap<>();
          if (germline.getGene() != null) {
            germlinesMap.put("gene", germline.getGene());
            germlinesMap.put("sample", germline.getSample());
          }
          if (germline.getComment() != null) {
            germlinesMap.put("comment", germline.getComment());
          } else {
            germlinesMap.put("comment", "");
          }
          germlinesList.add(germlinesMap);
        }
      }

      Gson gson = new Gson();
      return gson.toJson(germlinesList);
    }
    return "[]";
  }

  public String getTumorboardApplicant(List<Tumorboard> tb) {
    Tumorboard board = null;
    if (tb != null && !tb.isEmpty()) {
      tb.sort(null);
      board = tb.get(0);
    }
    String applicant = "";

    if (board != null && board.getPatients() != null
        && !board.getPatients().getPatients().isEmpty()) {
      for (TB_Patient patient : board.getPatients().getPatients()) {
        if (patient.getPid().equals(getPid())) {
          if (patient.getApplicant() != null && !patient.getApplicant().isEmpty()) {
            applicant = patient.getApplicant();
          }
        }
      }
    }
    return applicant;
  }

  public String getTumorboardParticipants(String pid) {
    Tumorboard board = null;
    MTBCaller mtbCaller = new MTBCaller();
    List<Tumorboard> tb = mtbCaller.getTumorboardsByPatient(pid);
    if (tb != null && !tb.isEmpty()) {
      tb.sort(null);
      board = tb.get(0);
    }

    if (board != null) {
      List<String> reportPersons = new ArrayList<>();
      List<TB_Participant> participants = new ArrayList<>();

      participants.addAll(board.getParticipants().getParticipants());
      participants.addAll(board.getParticipants().getGuests());

      for (TB_Participant participant : participants) {
        StringBuilder person = new StringBuilder();
        if (StringUtils.isNotBlank(participant.getTitle())) {
          person.append(participant.getTitle()).append(" ");
        }

        if (StringUtils.isNotBlank(participant.getFirstname())) {
          person.append(participant.getFirstname()).append(" ");
        }
        person.append(participant.getLastName());

        if ((participant.getGuest() != null && participant.getGuest()) || StringUtils.isNotBlank(
            participant.getInstitute()) || StringUtils.isNotBlank(participant.getSite())) {
          person.append(" (");
        }

        if (StringUtils.isNotBlank(participant.getInstitute())) {
          person.append(participant.getInstitute());
          if (StringUtils.isNotBlank(participant.getSite())) {
            person.append(", ");
          }
        }

        if (StringUtils.isNotBlank(participant.getSite())) {
          person.append(participant.getSite());
        }

        if (participant.getGuest() != null && participant.getGuest()) {
          if (StringUtils.isNotBlank(participant.getInstitute()) || StringUtils.isNotBlank(
              participant.getSite())) {
            person.append(", ");
          }
          person.append("Gast");
        }

        if ((participant.getGuest() != null && participant.getGuest()) || StringUtils.isNotBlank(
            participant.getInstitute()) || StringUtils.isNotBlank(participant.getSite())) {
          person.append(")");
        }
        reportPersons.add(person.toString());
      }

      return String.join(", ", reportPersons);
    }
    return "";
  }

  public String getTherapies() {
    if (getPatient() != null && getPatient().getTherapies() != null
        && !getPatient().getTherapies().isEmpty()) {
      List<String> list = new ArrayList<>();
      for (int i = 0; i < getPatient().getTherapies().size(); i++) {
        StringBuilder therapy = new StringBuilder();
        therapy.append(getPatient().getTherapies().get(i).getTherapy());
        if (getPatient().getTherapies().get(i).getTherapy_start() != null
            && getPatient().getTherapies().get(i).getTherapy_end() != null) {
          therapy.append(" (")
              .append(
                  getPatient().getTherapies().get(i).getTherapy_start().format(dateTimeFormatter))
              .append(" - ")
              .append(getPatient().getTherapies().get(i).getTherapy_end().format(dateTimeFormatter))
              .append(")");
        } else if (getPatient().getTherapies().get(i).getTherapy_start() != null) {
          therapy.append(" (")
              .append(
                  getPatient().getTherapies().get(i).getTherapy_start().format(dateTimeFormatter))
              .append(")");
        }
        list.add(therapy.toString());
      }
      return String.join("; ", list);
    } else {
      return "";
    }
  }

  public List<IBMs> getIBMsBySample(List<String> samples) {
    return samples != null && !samples.isEmpty() ?
        getIbms().stream().filter(
            (a) -> samples.contains(a.getBiosample_id()) || a.getBiosample_id() == null
                || a.getBiosample_id().isEmpty()).collect(Collectors.toList()) : this.getIbms();
  }

  public String getDiagnosis() {
    if (getPatient() != null && getPatient().getDiagnosis() != null
        && getPatient().getDiagnosis().size() > 0) {
      List<String> diagnosisList = new ArrayList<>();
      for (Diagnosis dia : getPatient().getDiagnosis()) {
        StringBuilder diagnosis = new StringBuilder();
        if (StringUtils.isNotBlank(dia.getName())) {
          diagnosis.append(dia.getName());
        }
        if (StringUtils.isNotBlank(dia.getName()) && dia.getDocumentation_date() != null) {
          diagnosis.append(" ");
        }
        if (dia.getDocumentation_date() != null) {
          diagnosis.append("(");
          diagnosis.append(dia.getDocumentation_date().format(dateTimeFormatter));
          diagnosis.append(")");
        }
        diagnosisList.add(diagnosis.toString());
      }
      return String.join("; ", diagnosisList);
    } else {
      return "";
    }
  }

  public String getMorphologies() {

    if (getPatient() != null && getPatient().getMorphologies() != null
        && getPatient().getMorphologies().size() > 0) {
      List<String> list = new ArrayList<>();
      for (Morphology morphology : getPatient().getMorphologies()) {
        StringBuilder morph = new StringBuilder();
        if (StringUtils.isNotBlank(morphology.getName())) {
          morph.append(" ");
          morph.append(morphology.getName());
        }
        list.add(morph.toString());
      }
      return String.join("; ", list);
    } else {
      return "";
    }
  }

  public String getTopologies() {
    if (getPatient() != null && getPatient().getLesions() != null
        && !getPatient().getLesions().isEmpty()) {
      List<String> topologies = new ArrayList<>();
      for (Lesion lesion : getPatient().getLesions()) {
        StringBuilder topology = new StringBuilder();
        if (StringUtils.isNotBlank(lesion.getLesion())) {
          topology.append(" ");
          topology.append(lesion.getLesion());
        }
        if (StringUtils.isNotBlank(lesion.getLesion_type())) {
          topology.append(" (");
          topology.append(lesion.getLesion_type());
          topology.append(")");
        }
        topologies.add(topology.toString());
      }
      return String.join("; ", topologies);
    } else {
      return "";
    }
  }

  public void showInfo(String username) throws Exception {
    savePresentation(username);
  }

  public String getReportSNV() {
    String sampleID = getSampleForReport();
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null) {
      return ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.SNVS) != null
          && ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.SNVS)
          .getIntegerValue() != null
          ?
          ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.SNVS)
              .getIntegerValue().toString() : "NA";
    } else {
      return "NA";
    }
  }

  public String getReportIndel() {
    String sampleID = getSampleForReport();
    IBMs ibm = ibms.stream().filter(a -> a.getBiosample_id().equals(sampleID)).findFirst()
        .orElse(null);
    if (ibm != null) {
      return
          ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.INDELS) != null
              && ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.INDELS)
              .getIntegerValue() != null
              ?
              ibm.getNewestEntryByType(IBMTypeEnum.TMB).getEntryByType(IBMEntryTypeEnum.INDELS)
                  .getIntegerValue().toString() : "NA";
    } else {
      return "NA";
    }
  }

  public List<RecommendationWithEvidences> getDiagnosticBiomarkers() {
    return diagnosticBiomarkers;
  }

  public void setDiagnosticBiomarkers(
      List<RecommendationWithEvidences> diagnosticBiomarkers) {
    this.diagnosticBiomarkers = diagnosticBiomarkers;
  }

  public List<RecommendationWithEvidences> getPrognosticBiomarkers() {
    return prognosticBiomarkers;
  }

  public void setPrognosticBiomarkers(
      List<RecommendationWithEvidences> prognosticBiomarkers) {
    this.prognosticBiomarkers = prognosticBiomarkers;
  }
}

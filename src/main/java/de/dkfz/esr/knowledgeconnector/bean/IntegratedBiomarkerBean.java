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

import de.dkfz.esr.kc_dto.comparator.MutSigComparator;
import de.dkfz.esr.kc_dto.enums.IBMEntryTypeEnum;
import de.dkfz.esr.kc_dto.enums.IBMTypeEnum;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerEntries;
import de.dkfz.esr.kc_dto.kc_pool.CnvPlots;
import de.dkfz.esr.kc_dto.kc_pool.IBMTuple;
import de.dkfz.esr.kc_dto.kc_pool.IBMs;
import de.dkfz.esr.kc_dto.kc_pool.IntegratedBiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.MethylationClassifier;
import de.dkfz.esr.kc_dto.kc_pool.MutSig;
import de.dkfz.esr.knowledgeconnector.caller.IBMCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.utility.Tuple;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.jsoup.Jsoup;
import org.primefaces.PrimeFaces;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

@Named
@SessionScoped
public class IntegratedBiomarkerBean implements Serializable {
  private final IBMCaller ibmCaller = new IBMCaller();
  private List<IBMs> ibms;
  private IBMs selectedIbmEntries;
  private List<CnvPlots> plots;
  private String currentUser;
  private String pid;
  private List<MethylationClassifier> methylationClassifier;
  private List<MutSig> mutSigs;
  private List<String> purityPloidyWarningTexts;
  private List<String> msiWarningTexts;
  private List<String> hrdlsttaiWarningTexts;
  private List<String> qualityWarningTexts;

  public void setMethylationClassifier(
      List<MethylationClassifier> methylationClassifier) {
    this.methylationClassifier = methylationClassifier;
  }

  public List<MethylationClassifier> getMethylationClassifier(String pid, String sample_id,
      String pipeline, String version) {
    if (methylationClassifier == null || methylationClassifier.isEmpty() ||
        methylationClassifier.stream().noneMatch(
            a -> a.getVersion().equals(version) && a.getType().equals(pipeline) && a.getSample_id()
                .equals(sample_id))) {
      methylationClassifier = ibmCaller.getMethylationScores(pid, sample_id, pipeline,
          version);
    }
    if (methylationClassifier != null) {
      methylationClassifier.sort(Collections.reverseOrder());
      return methylationClassifier;
    } else {
      return new ArrayList<>();
    }
  }

  public void setMutSigs(
      List<MutSig> mutSigs) {
    this.mutSigs = mutSigs;
  }

  public boolean checkMutSigSamples(List<String> samples, String sequencing) {
    return (sequencing != null && samples != null && sequencing.contains("WES")
        && samples.stream().noneMatch(a -> a.equalsIgnoreCase("Valid_norm"))
        && samples.stream().noneMatch(a -> a.equalsIgnoreCase("Artif_norm"))) ||
        (sequencing != null && samples != null && sequencing.contains("WGS")
            && samples.stream().noneMatch(a -> a.equalsIgnoreCase("Valid_norm"))
            && samples.stream().noneMatch(a -> a.equalsIgnoreCase("Artif_abs")));
  }

  public List<MutSig> getMutSigs(String pid, String sample_id, String signature) {
    if (mutSigs == null || mutSigs.isEmpty() ||
        mutSigs.stream().noneMatch(
            a -> a.getMutational_signature().equals(signature) && a.getSample()
                .equals(sample_id))) {
      mutSigs = ibmCaller.getMutSigs(pid, sample_id, signature);
    }
    if (mutSigs != null) {
      mutSigs.sort(new MutSigComparator());
      return mutSigs;
    } else {
      return new ArrayList<>();
    }
  }

  public List<String> getPurityPloidyWarningTexts() {
    if (purityPloidyWarningTexts == null) {
      this.purityPloidyWarningTexts = this.ibmCaller.getPurityPloidyWarnings();
    }
    return purityPloidyWarningTexts;
  }

  public List<String> getMsiWarningTexts() {
    if (msiWarningTexts == null) {
      this.msiWarningTexts = this.ibmCaller.getMSIWarnings();
    }
    return msiWarningTexts;
  }

  public List<String> getHrdlsttaiWarningTexts() {
    if (hrdlsttaiWarningTexts == null) {
      this.hrdlsttaiWarningTexts = this.ibmCaller.getHRDLSTTAIWarnings();
    }
    return hrdlsttaiWarningTexts;
  }

  public List<String> getQualityWarningTexts() {
    if (qualityWarningTexts == null) {
      this.qualityWarningTexts = this.ibmCaller.getRNAQualityWarnings();
    }
    return qualityWarningTexts;
  }

  public boolean isBiomarkerHistoriezed(IntegratedBiomarkerData ib_data) {
    return ibms.stream().noneMatch(a -> a.getAllEntries().stream()
        .anyMatch(b -> b.getIntegratedBiomarkerData().equals(ib_data)));
  }

  public void cancelIbmBiomarkerEdit() {
    this.selectedIbmEntries = null;
    PrimeFaces.current().executeScript("PF('ibm_biomarker_edit_dialog').hide();");
  }

  public void cancelIbmScoresEdit() {
    this.selectedIbmEntries = null;
    PrimeFaces.current().executeScript("PF('ibm_scores_edit_dialog').hide();");
  }

  public void cancelIbmQualityEdit() {
    this.selectedIbmEntries = null;
    PrimeFaces.current().executeScript("PF('ibm_quality_edit_dialog').hide();");
  }

  public void cancelIbmMTBInformationEdit() {
    this.selectedIbmEntries = null;
    PrimeFaces.current().executeScript("PF('ibm_mtb_information_edit_dialog').hide();");
  }

  public void restoreBiomarker(IntegratedBiomarkerData history, String user)
      throws Exception {
    setSelectedIbmEntries(getIbms().stream()
        .filter(a -> a.getSelectedBiomarker().getBiomarker_id().equals(history.getBiomarker_id()))
        .findFirst().orElse(null));
    if (getSelectedIbmEntries() != null) {

      IntegratedBiomarkerData new_ibm = new IntegratedBiomarkerData(null, history.getBiomarker_id(),
          history.getBiosample_id(), history.getType(), history.getName(),
          history.getEntries(), LocalDateTime.now(), user, "Restored from previous version",
          history.getPid(), history.getBiomarker(), history.getWarning());

      switch (new_ibm.getType()) {
        case TMB:
          getSelectedIbmEntries().getMutational_load().add(new_ibm);
          break;
        case ENTITY:
          getSelectedIbmEntries().getEntity().add(new_ibm);
          break;
        case QUALITY:
          getSelectedIbmEntries().getQuality().add(new_ibm);
          break;
        case HRD_LST_TAI:
          getSelectedIbmEntries().getMutational_signature().add(new_ibm);
        case HRD:
          getSelectedIbmEntries().getHrd_lst_tai().add(new_ibm);
          break;
        case LST:
          getSelectedIbmEntries().getHrd_lst_tai().add(new_ibm);
          break;
        case TAI:
          getSelectedIbmEntries().getHrd_lst_tai().add(new_ibm);
          break;
        case MSI:
          getSelectedIbmEntries().getMsi().add(new_ibm);
          break;
        case TOPART:
          getSelectedIbmEntries().getTop_art().add(new_ibm);
          break;
        case MUT_SIGNATURES:
          getSelectedIbmEntries().getMutational_signatures().add(new_ibm);
          break;
        case PURITY:
          getSelectedIbmEntries().getPurity().add(new_ibm);
          break;
        case PLOIDY:
          getSelectedIbmEntries().getPloidy().add(new_ibm);
          break;
        case BASKET:
          getSelectedIbmEntries().getBasket().add(new_ibm);
          break;
        case INFO:
          getSelectedIbmEntries().getAdditional_information().add(new_ibm);
          break;
        case METHYLATION_SCORE:
          getSelectedIbmEntries().getMethylation_score().add(new_ibm);
          break;
        case ALTSCORE:
          getSelectedIbmEntries().getAltscore().add(new_ibm);
          break;
        case MUT_SIGNATURE:
          getSelectedIbmEntries().getMutational_signature().add(new_ibm);
          break;
      }

      getSelectedIbmEntries().setSelectedBiomarker(new_ibm);

      getSelectedIbmEntries().setEdited(true);
      saveIbmBiomarkerEdit();
    }
  }

  public void saveIbmBiomarkerEdit() throws Exception {
    if (this.selectedIbmEntries != null && this.selectedIbmEntries.isEdited()) {
      prepareSelectedIbmEntriesForSaving();

      // ploidy
      String value =
          (this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
                  .getIntegerValue() != null) ? String.valueOf(
              this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
                  .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
          .setStringValue(value);
      String name = "Ploidy: " + (
          this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
              .getAvailable() != null &&
              this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
                  .getAvailable() ?
              (this.selectedIbmEntries.getNewestPloidy().getEntryByType(IBMEntryTypeEnum.PLOIDY)
                  .getIntegerValue() != null
                  ? this.selectedIbmEntries.getNewestPloidy()
                  .getEntryByType(IBMEntryTypeEnum.PLOIDY).getIntegerValue() : " -") : "NA");
      this.selectedIbmEntries.getNewestPloidy().setName(name);

      // mutational load
      String tmb =
          this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.TMB)
              .getAvailable() != null
              && this.selectedIbmEntries.getNewestMutational_load()
              .getEntryByType(IBMEntryTypeEnum.TMB).getAvailable() ? (
              this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.TMB)
                  .getFloatValue() != null ? ""
                  + this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.TMB).getFloatValue() : "-") : "NA";
      name = "TMB: " + tmb;
      this.selectedIbmEntries.getNewestMutational_load().setName(name);

      // snvs
      value =
          this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.SNVS)
              .getAvailable() ? String.valueOf(
              this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.SNVS)
                  .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.SNVS)
          .setStringValue(value);

      // indels
      value =
          this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.INDELS)
              .getAvailable() ? String.valueOf(
              this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.INDELS).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.INDELS)
          .setStringValue(value);

      // tmb
      value =
          this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.TMB)
              .getAvailable() ? String.valueOf(
              this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.TMB)
                  .getFloatValue()) : "NA";
      this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.TMB)
          .setStringValue(value);

      // tmb high
      value =
          this.selectedIbmEntries.getNewestMutational_load()
              .getEntryByType(IBMEntryTypeEnum.TMBHIGH)
              .getAvailable() ? String.valueOf(
              this.selectedIbmEntries.getNewestMutational_load()
                  .getEntryByType(IBMEntryTypeEnum.TMBHIGH).getFloatValue()) : "NA";
      this.selectedIbmEntries.getNewestMutational_load().getEntryByType(IBMEntryTypeEnum.TMBHIGH)
          .setStringValue(value);

      // hrd
      value = (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
              .getIntegerValue() != null) ? String.valueOf(
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
              .getIntegerValue()) : "NA";

      this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
          .setStringValue(value);

      // lst
      value = (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
              .getIntegerValue() != null) ? String.valueOf(
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
              .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
          .setStringValue(value);

      // tai
      value = (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
              .getIntegerValue() != null) ? String.valueOf(
          this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
              .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
          .setStringValue(value);

      // hrd/lst/tai
      name = "HRD: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
                  .getIntegerValue() : "NA")
          + " / LST: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue() : "NA")
          + " / TAI: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
                  .getIntegerValue() : "NA");
      this.selectedIbmEntries.getNewestHrd_lst_tai().setName(name);
      this.selectedIbmEntries.getNewestTop_art().setComment("HRD/ LST/ TAI Biomarker changed");

      // hrd lst score
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() != null ?
              String.valueOf(
                  this.selectedIbmEntries.getNewestTop_art()
                      .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
          .setStringValue(value);

      // msi
      value =
          (this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
              .getAvailable()
              &&
              this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
                  .getIntegerValue() != null) ? String.valueOf(
              this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
                  .getFloatValue()) : "NA";
      this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
          .setStringValue(value);

      name = "MSIsensor: " + (
          (this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
              .getAvailable()
              != null &&
              this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
                  .getAvailable()) ?
              (this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
                  .getFloatValue() != null ?
                  "" + this.selectedIbmEntries.getNewestMsi().getEntryByType(IBMEntryTypeEnum.MSI)
                      .getFloatValue() : " -") : "NA");
      this.selectedIbmEntries.getNewestMsi().setName(name);

      // altscore / telomere content
      String altscore_calc =
          (this.selectedIbmEntries.getNewestAltscore().getEntryByType(IBMEntryTypeEnum.ALTSCORE)
              .getAvailable() != null
              && this.selectedIbmEntries.getNewestAltscore()
              .getEntryByType(IBMEntryTypeEnum.ALTSCORE)
              .getAvailable()) ? (
              this.selectedIbmEntries.getNewestAltscore().getEntryByType(IBMEntryTypeEnum.ALTSCORE)
                  .getFloatValue() != null ? "" + this.selectedIbmEntries.getNewestAltscore()
                  .getEntryByType(IBMEntryTypeEnum.ALTSCORE).getFloatValue() : "-") : "NA";
      String telomercontent =
          (this.selectedIbmEntries.getNewestAltscore()
              .getEntryByType(IBMEntryTypeEnum.TELOMERECONTENT).getAvailable() != null &&
              this.selectedIbmEntries.getNewestAltscore()
                  .getEntryByType(IBMEntryTypeEnum.TELOMERECONTENT).getAvailable()) ? (
              this.selectedIbmEntries.getNewestAltscore()
                  .getEntryByType(IBMEntryTypeEnum.TELOMERECONTENT).getFloatValue() != null ?
                  "" + this.selectedIbmEntries.getNewestAltscore()
                      .getEntryByType(IBMEntryTypeEnum.TELOMERECONTENT).getFloatValue() : "-")
              : "NA";
      name = "ALT-Score: " + altscore_calc + " / Telomere Content Ratio (log2): " + telomercontent;
      this.selectedIbmEntries.getNewestAltscore().setName(name);

      // altscore
      this.selectedIbmEntries.getNewestAltscore().getEntryByType(IBMEntryTypeEnum.ALTSCORE)
          .setStringValue(altscore_calc);

      // telomere content
      this.selectedIbmEntries.getNewestAltscore().getEntryByType(IBMEntryTypeEnum.TELOMERECONTENT)
          .setStringValue(telomercontent);

      saveIbmEdit();
    }
    MessageUtil.get().addInfoMessage("IBM changes saved successfully.");
    PrimeFaces.current()
        .executeScript("PF('ibm_biomarker_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveIbmScoresEdit() throws Exception {
    if (this.selectedIbmEntries != null && this.selectedIbmEntries.isEdited()) {
      prepareSelectedIbmEntriesForSaving();
      // topArt
      String topartscore = "";
      if (!this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
          .getAvailable() &&
          !this.selectedIbmEntries.getNewestTop_art()
              .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE)
              .getAvailable()
          && !this.selectedIbmEntries.getNewestTop_art()
          .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getAvailable()
          && !this.selectedIbmEntries.getNewestTop_art()
          .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getAvailable()) {
        topartscore = "NA";
      } else {
        int hrd =
            (this.selectedIbmEntries.getNewestTop_art()
                .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
                .getAvailable() &&
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() != null) ?
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() : 0;
        int germline =
            (this.selectedIbmEntries.getNewestTop_art()
                .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getAvailable() &&
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue() != null) ?
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue() : 0;
        int mutSigs = (this.selectedIbmEntries.getNewestTop_art()
            .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getAvailable() &&
            this.selectedIbmEntries.getNewestTop_art()
                .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE)
                .getIntegerValue() != null) ?
            this.selectedIbmEntries.getNewestTop_art()
                .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE)
                .getIntegerValue() : 0;
        int somatic =
            (this.selectedIbmEntries.getNewestTop_art()
                .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE)
                .getAvailable() &&
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue() != null) ?
                this.selectedIbmEntries.getNewestTop_art()
                    .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue() : 0;

        topartscore = (hrd + germline + mutSigs + somatic) + "";
      }
      String name = "TopArt: " + topartscore;
      this.selectedIbmEntries.getNewestTop_art().setName(name);

      // topArt hrd
      String value = this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
              .getIntegerValue() != null ? String.valueOf(
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
              .getIntegerValue()) : "NA";

      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
          .setStringValue(value);

      // topArt lst
      value = this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
              .getIntegerValue() != null ?
          String.valueOf(
              this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
          .setStringValue(value);

      // topArt tai
      value = this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
          .getAvailable() &&
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
              .getIntegerValue() != null ?
          String.valueOf(
              this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
                  .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
          .setStringValue(value);
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
          .setStringValue(value);

      // hrd lst score
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue() != null ?
              String.valueOf(
                  this.selectedIbmEntries.getNewestTop_art()
                      .getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
          .setStringValue(value);

      name = "HRD: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
                  .getIntegerValue() : "NA")
          + " / LST: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue() : "NA")
          + " / TAI: " + (
          (this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
                  .getIntegerValue() != null) ?
              this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
                  .getIntegerValue() : "NA");
      this.selectedIbmEntries.getNewestHrd_lst_tai().setName(name);
      this.selectedIbmEntries.getNewestHrd_lst_tai().setComment("Changed in TopArt");

      // mutational signatures
      value = this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.MUT_SIGS)
          .getIntegerValue() != null ? String.valueOf(
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.MUT_SIGS)
              .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.MUT_SIGS)
          .setStringValue(removeTagsAndAddBraces(value));

      // mutational signatures score
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue() != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.MUT_SIGS_SCORE)
          .setStringValue(value);

      // somatic alterations
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.SOMATIC)
              != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.SOMATIC)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.SOMATIC)
          .setStringValue(removeTagsAndAddBraces(value));

      // somatic alterations score
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue() != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.SOMATIC_SCORE)
          .setStringValue(value);

      // germline alterations
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.GERMLINE)
              != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.GERMLINE)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.GERMLINE)
          .setStringValue(removeTagsAndAddBraces(value));

      // germline alterations score
      value =
          this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestTop_art()
                  .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue() != null ?
              String.valueOf(
                  this.selectedIbmEntries.getNewestTop_art()
                      .getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE).getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.GERMLINE_SCORE)
          .setStringValue(value);

      removeTagsFromListEntries(this.selectedIbmEntries.getNewestTop_art().getEntries());
      saveIbmEdit();
    }
    MessageUtil.get().addInfoMessage("IBM changes saved successfully.");
    PrimeFaces.current()
        .executeScript("PF('ibm_scores_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveIbmQualityEdit() throws Exception {
    if (this.selectedIbmEntries != null && this.selectedIbmEntries.isEdited()) {
      prepareSelectedIbmEntriesForSaving();
      // purity
      String value =
          (this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
              .getAvailable() &&
              this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
                  .getIntegerValue() != null) ? String.valueOf(
              this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
                  .getIntegerValue()) : "NA";
      this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
          .setStringValue(value);
      String name =
          "Purity: " + (
              this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
                  .getAvailable() != null
                  && this.selectedIbmEntries.getNewestPurity()
                  .getEntryByType(IBMEntryTypeEnum.PURITY).getAvailable() ?
                  (this.selectedIbmEntries.getNewestPurity().getEntryByType(IBMEntryTypeEnum.PURITY)
                      .getIntegerValue() != null ?
                      this.selectedIbmEntries.getNewestPurity()
                          .getEntryByType(IBMEntryTypeEnum.PURITY).getIntegerValue() + "%" : " -")
                  : "NA");
      this.selectedIbmEntries.getNewestPurity().setName(name);

      // quality
      name = (this.selectedIbmEntries.getNewestQuality().getEntryByType(IBMEntryTypeEnum.QUALITY)
          .getStringValue() != null && !this.selectedIbmEntries.getNewestQuality()
          .getEntryByType(IBMEntryTypeEnum.QUALITY)
          .getStringValue().isEmpty()) ?
          "Quality: " + this.selectedIbmEntries.getNewestQuality()
              .getEntryByType(IBMEntryTypeEnum.QUALITY).getStringValue() : "-";
      this.selectedIbmEntries.getNewestQuality().setName(name);

      saveIbmEdit();
    }
    MessageUtil.get().addInfoMessage("IBM changes saved successfully.");
    PrimeFaces.current()
        .executeScript("PF('ibm_quality_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveIbmMTBInformationEdit() throws Exception {
    if (this.selectedIbmEntries != null && this.selectedIbmEntries.isEdited()) {
      prepareSelectedIbmEntriesForSaving();
      // entity
      String name =
          (this.selectedIbmEntries.getNewestEntity().getEntryByType(IBMEntryTypeEnum.ENTITY)
              .getStringValue() != null && !this.selectedIbmEntries.getNewestEntity()
              .getEntryByType(IBMEntryTypeEnum.ENTITY)
              .getStringValue().isEmpty()) ?
              "Entity: " + this.selectedIbmEntries.getNewestEntity()
                  .getEntryByType(IBMEntryTypeEnum.ENTITY).getStringValue() : "-";
      this.selectedIbmEntries.getNewestEntity().setName(name);

      // Additional Information
      String info = this.selectedIbmEntries.getNewestAdditionalInformation()
          .getEntryByType(IBMEntryTypeEnum.INFO).getStringValue() != null ?
          Jsoup.parse(this.selectedIbmEntries.getNewestAdditionalInformation()
              .getEntryByType(IBMEntryTypeEnum.INFO).getStringValue()).text() : "";
      name =
          "Additional Information: " + (info.length() > 25 ? info.substring(0, 25) + "..." : info);
      this.selectedIbmEntries.getNewestAdditionalInformation().setName(name);

      // pi3k-akt-mtor
      String value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.MTOR) != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.MTOR)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.MTOR)
          .setStringValue(removeTagsAndAddBraces(value));

      // dna damage response
      value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DNAREPAIR)
              != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DNAREPAIR)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DNAREPAIR)
          .setStringValue(removeTagsAndAddBraces(value));

      // tyrosine kinase
      value = this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RTK) != null
          ? String.valueOf(
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RTK)
              .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RTK)
          .setStringValue(removeTagsAndAddBraces(value));

      // raf-mek-erk
      value = this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RAS) != null
          ? String.valueOf(
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RAS)
              .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.RAS)
          .setStringValue(removeTagsAndAddBraces(value));

      // developmental pathways
      value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DEVELOP) != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DEVELOP)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.DEVELOP)
          .setStringValue(removeTagsAndAddBraces(value));

      // immunotherapy
      value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.IMMUNOTHHERAPY)
              != null ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket()
                  .getEntryByType(IBMEntryTypeEnum.IMMUNOTHHERAPY).getArrayValueAsHTMLString())
              : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.IMMUNOTHHERAPY)
          .setStringValue(removeTagsAndAddBraces(value));

      // cell cycle
      value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.CELLCYCLE)
              != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.CELLCYCLE)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.CELLCYCLE)
          .setStringValue(removeTagsAndAddBraces(value));

      // other
      value =
          this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.OTHER) != null
              ? String.valueOf(
              this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.OTHER)
                  .getArrayValueAsHTMLString()) : "";
      this.selectedIbmEntries.getNewestBasket().getEntryByType(IBMEntryTypeEnum.OTHER)
          .setStringValue(removeTagsAndAddBraces(value));

      removeTagsFromListEntries(this.selectedIbmEntries.getNewestBasket().getEntries());
      saveIbmEdit();
    }
    MessageUtil.get().addInfoMessage("IBM changes saved successfully.");
    PrimeFaces.current()
        .executeScript(
            "PF('ibm_mtb_information_edit_dialog').hide();PF('blockUIWidget').unblock();");
  }

  private IBMs activeIBMs;

  public void prepareSelectedIbmEntriesForSaving() {
    // remove tags from comments and delete "Original data" entry in newest comment
    for (IBMTuple entry : this.selectedIbmEntries.getAllEntries()) {
      String comment = entry.getIntegratedBiomarkerData().getComment();
      if (comment != null && (comment.equals("<p>Original data</p>") || comment.equals(
          "Original data"))) {
        entry.getIntegratedBiomarkerData().setComment("");
      }
    }
    // needs to be executed after editing comments or else "Original data" comment may be deleted
    deleteDuplicateEntries();
  }

  private void deleteDuplicateEntries() {
    if (this.selectedIbmEntries != null) {
      removeDuplicateEntries(this.selectedIbmEntries.getPurity());
      removeDuplicateEntries(this.selectedIbmEntries.getPloidy());
      removeDuplicateEntries(this.selectedIbmEntries.getEntity());
      removeDuplicateEntries(this.selectedIbmEntries.getQuality());
      removeDuplicateEntries(this.selectedIbmEntries.getMutational_load());
      removeDuplicateEntries(this.selectedIbmEntries.getHrd_lst_tai());
      removeDuplicateEntries(this.selectedIbmEntries.getMsi());
      removeDuplicateEntries(this.selectedIbmEntries.getBasket());
      removeDuplicateEntries(this.selectedIbmEntries.getTop_art());
      removeDuplicateEntries(this.selectedIbmEntries.getAltscore());
    }
  }

  private void removeTagsFromListEntries(List<BiomarkerEntries> entries) {
    if (entries != null) {
      for (BiomarkerEntries entry : entries) {
        if (entry.getArrayValue() != null) {
          entry.getArrayValue().replaceAll(s -> s.replaceAll("<p>|</p>", "").trim());
        }
      }
    }
  }

  private void removeDuplicateEntries(List<IntegratedBiomarkerData> ibms) {
    if (ibms.size() > 1) {
      for (int i = 0; i < ibms.size(); i++) {
        if (ibms.get(ibms.size() - 1).getDate().equals(ibms.get(ibms.size() - 2).getDate())) {
          ibms.remove(ibms.size() - 1);
        }
      }
    }
  }

  private String removeTags(String s) {
    s = s.replaceAll("\\<.*?\\>", ", ")
        .replaceAll(", , ", ", ")
        .replaceAll("&#61;", "=")
        .replaceAll("&amp;", "&")
        .replaceAll("&#43;", "+");

    String[] arr = s.split("");

    if (arr[0].equals(",") && arr[1].equals(" ")) {
      s = s.replaceFirst(", ", "");
    }

    if (arr.length > 2 && arr[arr.length - 2].equals(",") && arr[arr.length - 1].equals(" ")) {
      s = s.replaceFirst(".{2}$", "");
    }

    return s;
  }

  private String removeTagsAndAddBraces(String s) {
    return "[" + removeTags(s) + "]";
  }

  public void markEdited(IntegratedBiomarkerData ibm, String user) {
    this.currentUser = user;
    this.selectedIbmEntries.setEdited(true);
    ibm.setDate(LocalDateTime.now());
    ibm.setUser(user);
    ibm.setId(UUID.nameUUIDFromBytes((ibm.getId() + LocalDateTime.now().toString()).getBytes()));
  }

  public void calculateHrdPoints() {
    if (this.selectedIbmEntries != null) {
      int hrd =
          (this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
              .getIntegerValue() == null
              || this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
              .getNotAvailable())
              ? 0
              : this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
                  .getIntegerValue();
      int lst =
          (this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
              .getIntegerValue() == null
              || this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
              .getNotAvailable())
              ? 0
              : this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
                  .getIntegerValue();

      if ((hrd + lst) > 20) {
        selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
            .setIntegerValue(2);
      } else if (((hrd + lst) > 10) && ((hrd + lst) <= 20)) {
        selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
            .setIntegerValue(1);
      } else {
        selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD_LST_SCORE)
            .setIntegerValue(0);
      }
    }
  }

  public Integer getHrd() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
        .getIntegerValue();
  }

  public void setHrd(Integer hrd) {
    setHrdValue(hrd);
  }

  public Integer getHrdTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
        .getIntegerValue();
  }

  public void setHrdTopArt(Integer hrd) {
    setHrdValue(hrd);
  }

  private void setHrdValue(Integer hrd) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
        .setIntegerValue(hrd);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
        .setIntegerValue(hrd);
    markEditedHrdLstTaiTopArt();
    calculateHrdPoints();
  }

  public boolean getNotAvailableHrd() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
        .getNotAvailable();
  }

  public void setNotAvailableHrd(boolean notAvailable) {
    setNotAvailableHrdValue(notAvailable);
  }

  public boolean getNotAvailableHrdTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
        .getNotAvailable();
  }

  public void setNotAvailableHrdTopArt(boolean notAvailable) {
    setNotAvailableHrdValue(notAvailable);
  }

  private void setNotAvailableHrdValue(boolean notAvailable) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.HRD)
        .setNotAvailable(notAvailable);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.HRD)
        .setNotAvailable(notAvailable);
    markEditedHrdLstTaiTopArt();
    calculateHrdPoints();
  }

  public Integer getLst() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
        .getIntegerValue();
  }

  public void setLst(Integer lst) {
    setLstValue(lst);
  }

  public Integer getLstTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
        .getIntegerValue();
  }

  public void setLstTopArt(Integer lst) {
    setLstValue(lst);
  }

  private void setLstValue(Integer lst) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
        .setIntegerValue(lst);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
        .setIntegerValue(lst);
    markEditedHrdLstTaiTopArt();
    calculateHrdPoints();
  }

  public boolean getNotAvailableLst() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
        .getNotAvailable();
  }

  public void setNotAvailableLst(boolean notAvailable) {
    setNotAvailableLstValue(notAvailable);
  }

  public boolean getNotAvailableLstTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
        .getNotAvailable();
  }

  public void setNotAvailableLstTopArt(boolean notAvailable) {
    setNotAvailableLstValue(notAvailable);
  }

  private void setNotAvailableLstValue(boolean notAvailable) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.LST)
        .setNotAvailable(notAvailable);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.LST)
        .setNotAvailable(notAvailable);
    markEditedHrdLstTaiTopArt();
    calculateHrdPoints();
  }

  public Integer getTai() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
        .getIntegerValue();
  }

  public void setTai(Integer tai) {
    setTaiValue(tai);
  }

  public Integer getTaiTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
        .getIntegerValue();
  }

  public void setTaiTopArt(Integer tai) {
    setTaiValue(tai);
  }

  private void setTaiValue(Integer tai) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
        .setIntegerValue(tai);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
        .setIntegerValue(tai);
    markEditedHrdLstTaiTopArt();
  }

  public boolean getNotAvailableTai() {
    return this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
        .getNotAvailable();
  }

  public void setNotAvailableTai(boolean notAvailable) {
    setNotAvailableTaiValue(notAvailable);
  }

  public boolean getNotAvailableTaiTopArt() {
    return this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
        .getNotAvailable();
  }

  public void setNotAvailableTaiTopArt(boolean notAvailable) {
    setNotAvailableTaiValue(notAvailable);
  }

  public void setNotAvailableTaiValue(boolean notAvailable) {
    this.selectedIbmEntries.getNewestHrd_lst_tai().getEntryByType(IBMEntryTypeEnum.TAI)
        .setNotAvailable(notAvailable);
    this.selectedIbmEntries.getNewestTop_art().getEntryByType(IBMEntryTypeEnum.TAI)
        .setNotAvailable(notAvailable);
    markEditedHrdLstTaiTopArt();
  }

  private void markEditedHrdLstTaiTopArt() {
    if (this.currentUser != null) {
      markEdited(this.selectedIbmEntries.getNewestHrd_lst_tai(), this.currentUser);
      markEdited(this.selectedIbmEntries.getNewestTop_art(), this.currentUser);
    }
  }

  public List<IBMs> getIbms() {
    if (ibms == null) {
      ibms = new ArrayList<>();
    }
    return ibms;
  }

  public List<IBMs> getUsableIBMs(List<String> samples) {
    return samples != null && !samples.isEmpty() ? getIbms().stream()
        .filter(a -> samples.contains(a.getBiosample_id())).sorted().collect(
            Collectors.toList()) : getIbms();
  }

  public void setIbms(List<IBMs> ibms) {
    this.ibms = ibms;
  }

  public String getPid() {
    return pid;
  }

  public void setPid(String pid) {
    this.pid = pid;
  }

  @PostConstruct
  public void init() {
    this.ibms = new ArrayList<>();
    setPlots(new ArrayList<>());
  }

  public void setPlots(List<CnvPlots> plots) {
    this.plots = plots;
  }

  public void reset() {
    selectedIbmEntries = null;
  }

  public void loadIBMs(String pid) {
    if (pid != null && !pid.isEmpty()) {
      this.ibms = ibmCaller.getIBMs(pid);
    } else {
      this.ibms = new ArrayList<>();
    }
    this.pid = pid;
  }

  private void saveIbmEdit() throws Exception {
    this.ibmCaller.saveSelectedIbmEntries(this.selectedIbmEntries);
    List<Tuple<String, IBMTypeEnum>> types = this.ibms.stream()
        .filter(a -> a.getSelectedBiomarker() != null)
        .map(a -> new Tuple<>(a.getBiosample_id(), a.getSelectedBiomarker().getType())).collect(
            Collectors.toList());
    this.selectedIbmEntries = null;
    setIbms(this.ibmCaller.getIBMs(this.pid));
    for (Tuple<String, IBMTypeEnum> t : types) {
      getIbms().stream().filter(b -> b.getBiosample_id().equals(t.getX()))
          .forEach(a -> a.setSelectedBiomarker(a.getNewestEntryByType(t.getY())));
    }
  }

  public boolean existCNVImage(String sample_id) {
    return getPlots().stream().anyMatch(
        a -> a.getSample_id().equals(sample_id) && a.isCnv_plot_baf() != null
            && !a.isCnv_plot_baf());
  }

  public boolean existCNVBafImage(String sample_id) {
    return getPlots().stream().anyMatch(
        a -> a.getSample_id().equals(sample_id) && a.isCnv_plot_baf() != null
            && a.isCnv_plot_baf());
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

  public void loadCnvPlots(String pid) {
    setPlots(pid != null ? this.ibmCaller.getCnvPlots(pid) : null);
  }

  public List<IntegratedBiomarkerData> getBiomarkerHistory() {
    IBMs ibm = getIbms().stream()
        .filter(a -> a.getBiosample_id().equals(getSelectedBiomarker().getBiosample_id()))
        .findFirst().orElse(null);
    if (ibm != null && ibm.getSelectedBiomarker() != null) {
      if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.PURITY)) {
        return ibm.getPurityHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.PLOIDY)) {
        return ibm.getPloidyHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.ENTITY)) {
        return ibm.getEntityHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.QUALITY)) {
        return ibm.getQualityHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.TMB)) {
        return ibm.getMutational_loadHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.HRD_LST_TAI)) {
        return ibm.getHrd_lst_taiHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.MSI)) {
        return ibm.getMsiHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.BASKET)) {
        return ibm.getBasketHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.TOPART)) {
        return ibm.getTop_artHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.ALTSCORE)) {
        return ibm.getAltscoreHistory();
      } else if (ibm.getSelectedBiomarker().getType().equals(IBMTypeEnum.INFO)) {
        return ibm.getAdditionalInformationHistory();
      }
    }
    return new ArrayList<>();
  }

  public String getTimestamp(LocalDateTime dateTime) {
    return dateTime.toLocalTime().truncatedTo(ChronoUnit.MINUTES).toString();
  }

  public boolean useRServer() {
    return ServerConfig.get().getKnowledgeconnector().getLinks().getRserver() != null;
  }

  public String getMutSigLink(String value) {
    return ServerConfig.get().getKnowledgeconnector().getLinks().getRserver().getUrl()
        + "mutsigwa/?sam="
        + getEncodedValue(value);
  }

  public String getEncodedValue(String value) {
    if (value != null && !value.isEmpty()) {
      return Base64.getEncoder()
          .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    } else {
      return "";
    }
  }

  public IntegratedBiomarkerData getSelectedBiomarker() {
    return getIbms() != null && getIbms().stream().anyMatch(a -> a.getSelectedBiomarker() != null) ?
        getIbms().stream().map(
            IBMs::getSelectedBiomarker).filter(Objects::nonNull).findFirst().orElse(null) : null;
  }

  public List<CnvPlots> getPlots() {
    return plots;
  }

  public IBMs getSelectedIbmEntries() {
    return selectedIbmEntries;
  }

  public void setSelectedIbmEntries(IBMs selectedIbmEntries) throws CloneNotSupportedException {
    if (selectedIbmEntries != null) {
      this.selectedIbmEntries = (IBMs) selectedIbmEntries.clone();
    }
  }
}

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
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.GenomicData;
import de.dkfz.esr.kc_dto.kc_pool.IntegratedBiomarkerData;
import de.dkfz.esr.knowledgeconnector.caller.RecommendationCaller;
import de.dkfz.esr.knowledgeconnector.utility.BiomarkerValidComparator;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.utility.UUIDv5Generator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import org.primefaces.PrimeFaces;

@Named
@SessionScoped
public class BiomarkerOverviewBean implements Serializable {

  private static final long serialVersionUID = 1L;
  private final RecommendationCaller recommendationCaller = new RecommendationCaller();

  private List<BiomarkerData> biomarkerDataList;
  private BiomarkerData selectedBiomarkerData;

  private BiomarkerData newBiomarkerData;
  private String newBiomarker;

  @PostConstruct
  public void init() {
    biomarkerDataList = new ArrayList<>();
    newBiomarkerData = null;
    newBiomarker = null;
  }

  public void loadBiomarker(String pid) {
    if (pid != null && !pid.isEmpty()) {
      biomarkerDataList = recommendationCaller.getBiomarker(pid);
    } else {
      biomarkerDataList = new ArrayList<>();
    }
  }

  public List<BiomarkerData> getBiomarkerDataList() {
    return biomarkerDataList;
  }

  public void setBiomarkerDataList(
      List<BiomarkerData> biomarkerDataList) {
    this.biomarkerDataList = biomarkerDataList;
  }

  public List<BiomarkerData> getBiomarkerDataListOrdered() {
    return biomarkerDataList != null ? biomarkerDataList.stream()
        .sorted(new BiomarkerValidComparator()).collect(
            Collectors.toList()) : new ArrayList<>();
  }

  public List<BiomarkerData> getValidBiomarker() {
    return biomarkerDataList != null ? biomarkerDataList.stream()
        .filter(a ->
            (a.getBiomarker() != null && a.getBiomarker().getValidated() != null && a.getBiomarker()
                .getValidated()) ||
                (a.getBiomarker() == null && a.getValidated() != null && a.getValidated())
        ).collect(Collectors.toList()) : new ArrayList<>();
  }

  public List<BiomarkerData> getUnValidBiomarker() {
    return biomarkerDataList != null ? biomarkerDataList.stream()
        .filter(a -> (a.getBiomarker() != null && a.getBiomarker().getValidated() != null
            && !a.getBiomarker().getValidated()) ||
            (a.getBiomarker() == null && a.getValidated() != null && !a.getValidated()))
        .collect(Collectors.toList()) : new ArrayList<>();
  }

  public List<BiomarkerData> getUncheckedBiomarker() {
    return biomarkerDataList != null ? biomarkerDataList.stream()
        .filter(a -> (a.getBiomarker() != null && a.getBiomarker().getValidated() == null) ||
            (a.getBiomarker() == null && a.getValidated() == null))
        .collect(Collectors.toList()) : new ArrayList<>();
  }

  public Boolean getBiomarkerStatus() {
    if (getUnValidBiomarker().size() > 0) {
      return false;
    } else if (getUncheckedBiomarker().size() > 0) {
      return null;
    } else {
      return getValidBiomarker().size() > 0;
    }
  }

  public BiomarkerData getNewBiomarkerData() {
    return newBiomarkerData;
  }

  public void setNewBiomarkerData(BiomarkerData newBiomarkerData) {
    this.newBiomarkerData = newBiomarkerData;
  }

  public String getNewBiomarker() {
    return newBiomarker;
  }

  public void setNewBiomarker(String newBiomarker) {
    this.newBiomarker = newBiomarker;
  }

  public void addNewBiomarker(String pid, String user) {
    newBiomarkerData = generateNewBiomarker(pid, user);
    newBiomarker = "";
    PrimeFaces.current()
        .executeScript("PF('blockUIWidget').unblock();");
  }

  public BiomarkerData generateNewBiomarker(String pid, String user) {
    List<String> customBiomarkerList = new ArrayList<>();
    customBiomarkerList.add("");
    return new BiomarkerData(
        UUIDv5Generator.nameUUIDFromNamespaceAndString(UUIDv5Generator.NAMESPACE_OID,
            LocalDateTime.now() + "Custom biomarker" + user + pid), pid,
        new ArrayList<>(), new ArrayList<>(), null, customBiomarkerList, true, user, null, null,
        null);
  }

  public void saveNewBiomarker() {
    try {
      recommendationCaller.saveNewBiomarker(newBiomarkerData);
      biomarkerDataList.add(newBiomarkerData);
      newBiomarker = null;
      newBiomarkerData = null;
      PrimeFaces.current()
          .executeScript("PF('new_biomarker_dialog').hide();PF('blockUIWidget').unblock();");
      MessageUtil.get().addInfoMessage("New Biomarker saved successfully.");
    } catch (Exception e) {
      PrimeFaces.current()
          .executeScript("PF('new_biomarker_dialog').hide();PF('blockUIWidget').unblock();");
      MessageUtil.get().addErrorMessage(
          "Error saving biomarker data. Please try again later or contact the administrator.");
    }
  }

  public void cancelNewBiomarker() {
    newBiomarkerData = null;
    newBiomarker = null;
    PrimeFaces.current()
        .executeScript("PF('new_biomarker_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void deleteBiomarker(BiomarkerData biomarker) {
    if (biomarkerDataList != null) {
      biomarkerDataList.remove(biomarker);
    }
    MessageUtil.get().addInfoMessage("Biomarker deleted successfully.");
  }

  private void addGenomicData(GenomicData genomicData, String pid, String user)
      throws Exception {
    List<GenomicData> variants = new ArrayList<>();
    variants.add(genomicData);
    BiomarkerData biomarker = new BiomarkerData(getUniqueGenomicDataID(genomicData), pid,
        new ArrayList<>(), variants, null, new ArrayList<>(), true, user, null, null, null);
    if (!biomarkerDataList.contains(biomarker)) {
      genomicData.setBiomarker(true);
      recommendationCaller.saveNewBiomarker(biomarker);
      biomarkerDataList.add(biomarker);
    }
    MessageUtil.get().addInfoMessage("New Biomarker saved successfully.");
  }

  private void removeGenomicData(GenomicData genomicData) throws Exception {
    genomicData.setBiomarker(false);
    BiomarkerData bm = biomarkerDataList.stream()
        .filter(a -> a.getId().equals(getUniqueGenomicDataID(genomicData))).findFirst()
        .orElse(null);
    if (bm != null) {
      recommendationCaller.deleteBiomarker(bm);
      biomarkerDataList.removeIf(a -> a.getId().equals(bm.getId()));
    }
    MessageUtil.get().addInfoMessage("Biomarker removed successfully.");
  }

  private void addIBMData(IntegratedBiomarkerData ibmData, String pid, String user)
      throws Exception {
    List<IntegratedBiomarkerData> ibms = new ArrayList<>();
    ibms.add(ibmData);
    BiomarkerData biomarker = new BiomarkerData(getUniqueIBMDataID(ibmData), pid,
        ibms, new ArrayList<>(), null, new ArrayList<>(), true, user, null, null, null);
    if (!biomarkerDataList.contains(biomarker)) {
      ibmData.setBiomarker(true);
      recommendationCaller.saveNewBiomarker(biomarker);
      biomarkerDataList.add(biomarker);
    }
    MessageUtil.get().addInfoMessage("New Biomarker saved successfully.");
  }

  private void removeIBMData(IntegratedBiomarkerData ibmData) throws Exception {
    ibmData.setBiomarker(false);
    BiomarkerData bm = biomarkerDataList.stream()
        .filter(a -> a.getId().equals(getUniqueIBMDataID(ibmData))).findFirst().orElse(null);
    if (bm != null) {
      recommendationCaller.deleteBiomarker(bm);
      biomarkerDataList.removeIf(a -> a.getId().equals(bm.getId()));
    }
    MessageUtil.get().addInfoMessage("Biomarker removed successfully.");
  }

  public void switchMBMBiomarkerUsed(GenomicData genomicData, boolean used, String pid,
      String user)
      throws Exception {
    if (!used) {
      removeGenomicData(genomicData);
    } else {
      addGenomicData(genomicData, pid, user);
    }
  }

  public void switchIBMBiomarkerUsed(IntegratedBiomarkerData ibmData, boolean used, String pid,
      String user)
      throws Exception {
    if (!used) {
      removeIBMData(ibmData);
    } else {
      addIBMData(ibmData, pid, user);
    }
  }

  public void switchBMBiomarkerUsed(Biomarker cbmData, boolean used, String pid, String user)
      throws Exception {
    if (!used) {
      removeBMData(cbmData);
    } else {
      addBMData(cbmData, pid, user);
    }
  }

  private void addBMData(Biomarker cbmData, String pid, String user)
      throws Exception {
    BiomarkerData biomarker = new BiomarkerData(cbmData.getBiomarker_id(), pid,
        new ArrayList<>(), new ArrayList<>(), cbmData, new ArrayList<>(), true, user, null, null,
        null);
    if (!biomarkerDataList.contains(biomarker)) {
      recommendationCaller.saveNewBiomarker(biomarker);
      biomarkerDataList.add(biomarker);
    }
    MessageUtil.get().addInfoMessage("New Biomarker saved successfully.");
  }

  private void removeBMData(Biomarker cbmData) throws Exception {
    BiomarkerData bm = biomarkerDataList.stream()
        .filter(a -> a.getId().equals(cbmData.getBiomarker_id())).findFirst().orElse(null);
    if (bm != null) {
      recommendationCaller.deleteBiomarker(bm);
      biomarkerDataList.removeIf(a -> a.getId().equals(bm.getId()));
    }
    MessageUtil.get().addInfoMessage("Biomarker removed successfully.");
  }

  public UUID getUniqueGenomicDataID(GenomicData genomicData) {
    return UUID.nameUUIDFromBytes(
        (BiomarkerDataTypeEnum.MBM + genomicData.getId().toString() + genomicData.getGene()
            + genomicData.getType()).getBytes());
  }

  public UUID getUniqueIBMDataID(IntegratedBiomarkerData ibmData) {
    return UUID.nameUUIDFromBytes(
        (BiomarkerDataTypeEnum.IBM + ibmData.getId().toString() + ibmData.getType()
            .toString()).getBytes());
  }

  public BiomarkerDataTypeEnum getSelectedBiomarkerType() {
    if (this.selectedBiomarkerData != null) {
      if (this.selectedBiomarkerData.getBiomarker() != null) {
        return BiomarkerDataTypeEnum.OBM;
      } else if (!this.selectedBiomarkerData.getIbms().isEmpty()
          && this.selectedBiomarkerData.getVariants().isEmpty()
          && this.selectedBiomarkerData.getCustom().isEmpty()) {
        return BiomarkerDataTypeEnum.IBM;
      } else if (this.selectedBiomarkerData.getIbms().isEmpty()
          && !this.selectedBiomarkerData.getVariants().isEmpty()
          && this.selectedBiomarkerData.getCustom().isEmpty()) {
        return BiomarkerDataTypeEnum.MBM;
      } else {
        return BiomarkerDataTypeEnum.FREE;
      }
    } else {
      return null;
    }
  }

  public BiomarkerData getSelectedBiomarkerData() {
    return selectedBiomarkerData;
  }

  public void setSelectedBiomarkerData(BiomarkerData selectedBiomarkerData) {
    this.selectedBiomarkerData = selectedBiomarkerData;
  }

  public void switchUsed(BiomarkerData biomarkerData) throws Exception {
    recommendationCaller.saveChangeBiomarker(biomarkerData);
  }
}

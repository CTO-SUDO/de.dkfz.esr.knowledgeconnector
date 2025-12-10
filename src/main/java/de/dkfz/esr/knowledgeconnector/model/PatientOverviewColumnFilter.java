package de.dkfz.esr.knowledgeconnector.model;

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

public class PatientOverviewColumnFilter {

  private boolean showPid;
  private boolean showBirth_date;
  private boolean showGender;

  private boolean showApplicant;
  private boolean showSite;
  //  private boolean showLoad_state;
  private boolean showEcog;
  private boolean showTherapies;
  private boolean showLesions;
  private boolean showMorphologies;
  private boolean showDiagnosis;
  private boolean showSamples;
  private boolean showTumorboards;
  private boolean showPatientStatus;

  public PatientOverviewColumnFilter(boolean showPid, boolean showBirth_date, boolean showGender,
      boolean showApplicant, boolean showSite, boolean showEcog,
      boolean showTherapies, boolean showLesions, boolean showMorphologies, boolean showDiagnosis,
      boolean showSamples, boolean showTumorboards, boolean showPatientStatus) {
    this.showPid = showPid;
    this.showBirth_date = showBirth_date;
    this.showGender = showGender;
    this.showApplicant = showApplicant;
    this.showSite = showSite;
//    this.showLoad_state = showLoad_state;
    this.showEcog = showEcog;
    this.showTherapies = showTherapies;
    this.showLesions = showLesions;
    this.showMorphologies = showMorphologies;
    this.showDiagnosis = showDiagnosis;
    this.showSamples = showSamples;
    this.showTumorboards = showTumorboards;
    this.showPatientStatus = showPatientStatus;
  }

  public boolean isShowPatientStatus() {
    return showPatientStatus;
  }

  public PatientOverviewColumnFilter() {
  }

  public void setShowPatientStatus(boolean showPatientStatus) {
    this.showPatientStatus = showPatientStatus;
  }

  public void setDefaultValues() {
    setShowPid(true);
    setShowBirth_date(true);
    setShowGender(true);
    setShowApplicant(false);
    setShowSite(false);
    setShowEcog(false);
    setShowTherapies(false);
    setShowLesions(false);
    setShowMorphologies(true);
    setShowDiagnosis(true);
    setShowSamples(true);
    setShowTumorboards(true);
    setShowPatientStatus(true);
  }

  public boolean isShowPid() {
    return showPid;
  }

  public void setShowPid(boolean showPid) {
    this.showPid = showPid;
  }

  public boolean isShowBirth_date() {
    return showBirth_date;
  }

  public void setShowBirth_date(boolean showBirth_date) {
    this.showBirth_date = showBirth_date;
  }

  public boolean isShowGender() {
    return showGender;
  }

  public void setShowGender(boolean showGender) {
    this.showGender = showGender;
  }

  public boolean isShowApplicant() {
    return showApplicant;
  }

  public void setShowApplicant(boolean showApplicant) {
    this.showApplicant = showApplicant;
  }

  public boolean isShowSite() {
    return showSite;
  }

  public void setShowSite(boolean showSite) {
    this.showSite = showSite;
  }

//  public boolean isShowLoad_state() {
//    return showLoad_state;
//  }
//
//  public void setShowLoad_state(boolean showLoad_state) {
//    this.showLoad_state = showLoad_state;
//  }

  public boolean isShowEcog() {
    return showEcog;
  }

  public void setShowEcog(boolean showEcog) {
    this.showEcog = showEcog;
  }

  public boolean isShowTherapies() {
    return showTherapies;
  }

  public void setShowTherapies(boolean showTherapies) {
    this.showTherapies = showTherapies;
  }

  public boolean isShowLesions() {
    return showLesions;
  }

  public void setShowLesions(boolean showLesions) {
    this.showLesions = showLesions;
  }

  public boolean isShowMorphologies() {
    return showMorphologies;
  }

  public void setShowMorphologies(boolean showMorphologies) {
    this.showMorphologies = showMorphologies;
  }

  public boolean isShowDiagnosis() {
    return showDiagnosis;
  }

  public void setShowDiagnosis(boolean showDiagnosis) {
    this.showDiagnosis = showDiagnosis;
  }

  public boolean isShowSamples() {
    return showSamples;
  }

  public void setShowSamples(boolean showSamples) {
    this.showSamples = showSamples;
  }

  public boolean isShowTumorboards() {
    return showTumorboards;
  }

  public void setShowTumorboards(boolean showTumorboards) {
    this.showTumorboards = showTumorboards;
  }
}

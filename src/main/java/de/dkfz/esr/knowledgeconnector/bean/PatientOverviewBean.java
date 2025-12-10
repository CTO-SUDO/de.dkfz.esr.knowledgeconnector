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

import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.knowledgeconnector.caller.ClinicalDataCaller;
import de.dkfz.esr.knowledgeconnector.model.PatientOverviewColumnFilter;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.util.LangUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class PatientOverviewBean implements Serializable {

  private static final long serialVersionUID = 4L;
  private final ClinicalDataCaller clinicalDataCaller = new ClinicalDataCaller();
  private final Logger logger = LoggerFactory.getLogger(PatientOverviewBean.class);

  private List<Patient> patientOverview;
  private List<Patient> filteredPatientOverview;
  private List<Tumorboard> poDialogTumorbords;
  private String poTumorboardsDialogHeader;

  private PatientOverviewColumnFilter patientOverviewColumnFilter;
  private boolean mtbOnly;

  public PatientOverviewColumnFilter getPatientOverviewColumnFilter() {
    return patientOverviewColumnFilter;
  }

  public void setPatientOverviewColumnFilter(
      PatientOverviewColumnFilter patientOverviewColumnFilter) {
    this.patientOverviewColumnFilter = patientOverviewColumnFilter;
  }

  public ClinicalDataCaller getClinicalDataCaller() {
    return clinicalDataCaller;
  }

  public List<Patient> getPatientOverview() {
    return patientOverview;
  }

  public void setPatientOverview(List<Patient> patientOverview) {
    this.patientOverview = patientOverview;
  }

  public boolean globalFilterFunction(Object value, Object filter, Locale locale) {
    String filterText = (filter == null) ? null : ((String) filter).trim().toLowerCase();
    Patient patient = (Patient) value;
    return
        (!isMtbOnly() || (patient.getTumorboards() != null && !patient.getTumorboards().isEmpty()))
            && (LangUtils.isBlank(filterText) || (
            patient.getPid().toLowerCase().contains(filterText)
                || (patient.getGender() != null && patient.getGender().toLowerCase()
                .contains(filterText))
                || (patient.getSamples() != null && patient.getSamples().stream().anyMatch(
                a -> (a.getSample() != null && a.getSample().toLowerCase().contains(filterText))
                    || (a.getSequencing() != null && a.getSequencing().toLowerCase()
                    .contains(filterText))))
                || (patient.getDiagnosis() != null && patient.getDiagnosis().stream().anyMatch(
                a -> a.getName() != null && a.getName().toLowerCase().contains(filterText)))
                || (patient.getMorphologies() != null && patient.getMorphologies().stream()
                .anyMatch(
                    a -> a.getName() != null && a.getName().toLowerCase().contains(filterText)))));

  }

  public List<Patient> getFilteredPatientOverview() {
    return filteredPatientOverview;
  }

  public void setFilteredPatientOverview(
      List<Patient> filteredPatientOverview) {
    this.filteredPatientOverview = filteredPatientOverview;
  }

  public String getPoTumorboardsDialogHeader() {
    return poTumorboardsDialogHeader;
  }

  public void setPoTumorboardsDialogHeader(String poTumorboardsDialogHeader) {
    this.poTumorboardsDialogHeader = poTumorboardsDialogHeader;
  }

  public List<Tumorboard> getPoDialogTumorbords() {
    return poDialogTumorbords;
  }

  public void setPoDialogTumorbords(
      List<Tumorboard> poDialogTumorbords) {
    this.poDialogTumorbords = poDialogTumorbords;
  }

  public void prepareTumorboardsDialog(String pid, List<Tumorboard> tumorboards) {
    setPoTumorboardsDialogHeader("All tumorboards from " + pid);
    setPoDialogTumorbords(tumorboards);
    PrimeFaces.current()
        .executeScript("PF('po_tumorboards_dialog').show();PF('blockUIWidget').unblock();");
  }

  public boolean isMtbOnly() {
    return mtbOnly;
  }

  public void setMtbOnly(boolean mtbOnly) {
    this.mtbOnly = mtbOnly;
  }

  @PostConstruct
  public void init() throws ESRException {
    setPatientOverview(new ArrayList<>());
    setPatientOverviewColumnFilter(new PatientOverviewColumnFilter());
    getPatientOverviewColumnFilter().setDefaultValues();
    setMtbOnly(false);
  }

  public void openPatientOverview(boolean fromIndex) {
    try {
      setPatientOverviewColumnFilter(new PatientOverviewColumnFilter());
      getPatientOverviewColumnFilter().setDefaultValues();
      setMtbOnly(false);
      setPatientOverview(clinicalDataCaller.getPatientOverview());
      if (fromIndex) {
        FacesContext.getCurrentInstance().getExternalContext()
            .redirect("user/patient_overview.xhtml?faces-redirect=true");
      } else {
        FacesContext.getCurrentInstance().getExternalContext()
            .redirect("patient_overview.xhtml?faces-redirect=true");
      }
      PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening patients overview.");
    }
  }
}

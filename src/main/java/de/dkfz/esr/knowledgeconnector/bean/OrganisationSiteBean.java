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

import de.dkfz.esr.kc_dto.biomarker.Morphology;
import de.dkfz.esr.kc_dto.enums.TumorboardStateEnum;
import de.dkfz.esr.kc_dto.kc_pool.Lesion;
import de.dkfz.esr.kc_dto.kc_pool.Patient;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participant;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participants;
import de.dkfz.esr.kc_dto.tumorboard.TB_Patient;
import de.dkfz.esr.kc_dto.tumorboard.TB_Patients;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboard;
import de.dkfz.esr.kc_dto.tumorboard.Tumorboards;
import de.dkfz.esr.knowledgeconnector.caller.ClinicalDataCaller;
import de.dkfz.esr.knowledgeconnector.caller.MTBCaller;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class OrganisationSiteBean implements Serializable {

  private final MTBCaller mtbCaller = new MTBCaller();
  private final ClinicalDataCaller clinicalDataCaller = new ClinicalDataCaller();
  private final Logger logger = LoggerFactory.getLogger(OrganisationSiteBean.class);

  private final ZoneId defaultZoneId = ZoneId.systemDefault();

  private Tumorboards tumorboards;
  private Tumorboard tumorboard;
  private Tumorboard selectedTumorboard;

  private List<String> allPatientStrings;
  private List<Patient> allPatients;
  private List<TB_Participant> allParticipants;
  private List<TB_Participant> allGuests;
  private List<TB_Participant> newParticipants;

  @PostConstruct
  public void init() {
  }

  public void addNewTumorboard() throws IOException, CloneNotSupportedException {
    if (tumorboards == null) {
      List<Tumorboard> boards = new ArrayList<>();
      tumorboards = new Tumorboards(boards);
    }
    TB_Participants participants = new TB_Participants();
    TB_Patients patients = new TB_Patients();
    Tumorboard board = new Tumorboard(UUID.randomUUID(), LocalDate.now(), patients, participants,
        TumorboardStateEnum.Open);
    for (int i = 0; i < 5; i++) {
      TB_Patient patient = new TB_Patient("", "");
      board.getPatients().getPatients().add(patient);
    }
    openTumorboardEdit(board);
  }

  public void saveSingleTumorboard() {
    if (selectedTumorboard.getPatients() != null) {
      List<TB_Patient> patientsToRemove = new ArrayList<>();
      //remove all empty or non-existent Patients from tumorboard
      for (TB_Patient patient : selectedTumorboard.getPatients().getPatients()) {
        if (patient.getPid() == null) {
          patientsToRemove.add(patient);
        } else if (patient.getPid().equals("")) {
          patientsToRemove.add(patient);
        }
      }
      if (patientsToRemove.size() > 0) {
        for (TB_Patient patient : patientsToRemove) {
          selectedTumorboard.getPatients().getPatients().remove(patient);
        }
      }
    }
  }

  public void openTumorboardEdit(Tumorboard tb) throws CloneNotSupportedException {
    tumorboard = tb.clone();
    setSelectedTumorboard(tumorboard);
  }

  public void openTumorboardRead(Tumorboard tb)
      throws IOException, CloneNotSupportedException, ESRException {
    tumorboard = tb.clone();
    if (tumorboard != null) {
      initParticipants();
      initPatients();
      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("organisation_read.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    }
  }

  public boolean saveData() throws ESRException {
    addNewParticipantsToAllParticipants();
    boolean saved = false;
    try {
      if (selectedTumorboard != null) {
        saveSingleTumorboard();
        tumorboard = selectedTumorboard;
        mtbCaller.saveTumorboard(tumorboard);
        saved = true;
//        deleteTumorboard = null;
      }
      MessageUtil.get().addInfoMessage("MTB saved successfully.");
      PrimeFaces.current()
          .executeScript("PF('organisation_edit_dialog').hide();PF('blockUIWidget').unblock();");
      return saved;
    } catch (Exception e) {
      logger.error("Error saving data", e);
      throw new ESRException("Error saving data", e);
    }
  }

  public void saveNewBoard() throws ESRException, IOException {
    saveData();
    FacesContext.getCurrentInstance().getExternalContext()
        .redirect("organisation_read.xhtml?faces-redirect=true");
  }

  public void cancelTumorboardEdit() {
    setSelectedTumorboard(null);
    PrimeFaces.current()
        .executeScript("PF('organisation_edit_dialog').hide();");
  }

  public void openTumorbordOverview(boolean fromKC) {
    try {
      Tumorboards boards = mtbCaller.getAllTumorboards();
      if (boards != null) {
        tumorboards = boards.clone();
        tumorboards.getTumorboards();
      } else {
        tumorboards = new Tumorboards(new ArrayList<>());
      }
      initParticipants();
      initPatients();
      PrimeFaces.current().executeScript("PF('blockUIWidget').unblock();");
      if (fromKC) {
        FacesContext.getCurrentInstance().getExternalContext()
            .redirect("organisation_index.xhtml?faces-redirect=true");
      } else {
        FacesContext.getCurrentInstance().getExternalContext()
            .redirect("user/organisation_index.xhtml?faces-redirect=true");
      }
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening organisation overview.");
    }
  }

  public void initParticipants() throws ESRException {
    if (allParticipants == null || allParticipants.size() == 0) {
      TB_Participants dbParticipants = mtbCaller.getAllParticipants();
      if (dbParticipants != null) {
        if (dbParticipants.getParticipants() != null) {
          allParticipants = dbParticipants.getParticipants();
        } else {
          allParticipants = new ArrayList<>();
        }
        if (dbParticipants.getGuests() != null) {
          allGuests = dbParticipants.getGuests();
        } else {
          allGuests = new ArrayList<>();
        }
      } else {
        allParticipants = new ArrayList<>();
        allGuests = new ArrayList<>();
      }
      if (newParticipants == null || newParticipants.size() < 2) {
        fillNewParticipants();
      }
    }
  }

  public List<Patient> getAllPatients() {
    return allPatients;
  }

  public void setAllPatients(List<Patient> allPatients) {
    this.allPatients = allPatients;
  }

  public void changePatientPresentationState(String pid, boolean finished) {
    getAllPatients().stream().filter(a -> a.getPid().equalsIgnoreCase(pid)).findFirst()
        .ifPresent(b -> b.setPatient_finished(finished));
  }

  public void initPatients() throws ESRException {
    try {
      if (allPatients == null || allPatients.isEmpty()) {
        CompletableFuture<List<Patient>> getPatients = CompletableFuture.supplyAsync(
            () -> {
              try {
                return clinicalDataCaller.getPatients();
              } catch (ESRException e) {
                throw new RuntimeException(e);
              }
            });
        CompletableFuture<List<String>> getPids = CompletableFuture.supplyAsync(
            clinicalDataCaller::getPids);
        CompletableFuture<Void> allFinished = CompletableFuture.allOf(getPatients, getPids);
        allFinished.get();
        allPatients = getPatients.get();
        allPatientStrings = getPids.get();
      }
    } catch (ExecutionException | InterruptedException e) {
      throw new ESRException(e);
    }
  }

  public List<String> completePatients(String query) {
    String queryLowerCase = query.toLowerCase();
    return allPatientStrings.stream()
        .filter(patient -> patient.toLowerCase().startsWith(queryLowerCase)).sorted()
        .collect(Collectors.toList());
  }

  public void addNewPatient() {
    if (selectedTumorboard.getPatients() == null) {
      selectedTumorboard.setPatients(new TB_Patients());
    }
    TB_Patient patient = new TB_Patient("", "");
    selectedTumorboard.getPatients().getPatients().add(patient);
  }

  public void addNewParticipants() {
    TB_Participant participant = new TB_Participant(UUID.randomUUID(), "", "", "", "", "", "",
        true, true);
    if (newParticipants == null) {
      newParticipants = new ArrayList<>();
    }
    newParticipants.add(participant);
  }

  public void fillNewParticipants() {
    for (int i = 0; i < 2; i++) {
      addNewParticipants();
    }
  }

  public void addNewParticipantsToAllParticipants() {
    if (newParticipants != null && newParticipants.size() > 0) {
      for (TB_Participant p : newParticipants) {
        if (p.getFirstname() != null && !p.getFirstname().equals("") && p.getLastName() != null
            && !p.getLastName().equals("")) {
          if (selectedTumorboard.getParticipants() == null) {
            selectedTumorboard.setParticipants(new TB_Participants());
          }
          if (selectedTumorboard.getParticipants().getParticipants() == null) {
            selectedTumorboard.getParticipants().setParticipants(new ArrayList<>());
          }
          if (selectedTumorboard.getParticipants().getGuests() == null) {
            selectedTumorboard.getParticipants().setGuests(new ArrayList<>());
          }
          if (p.getGuest()) {
            allGuests.add(0, p);
            selectedTumorboard.getParticipants().getGuests().add(0, p);
          } else if (!p.getGuest()) {
            allParticipants.add(0, p);
            selectedTumorboard.getParticipants().getParticipants().add(0, p);
          }
        }
      }
      newParticipants.clear();
      fillNewParticipants();
    }
  }

  public void changeTumorBoardState() throws ESRException {
    if (this.tumorboard.getState() == TumorboardStateEnum.Open) {
      this.tumorboard.setState(TumorboardStateEnum.Closed);
    } else {
      this.tumorboard.setState(TumorboardStateEnum.Open);
    }
    mtbCaller.saveTumorboard(this.tumorboard);
    MessageUtil.get().addInfoMessage("MTB State changed successfully.");
  }

  public void reopenTumorboard() {
    tumorboard.setState(TumorboardStateEnum.Open);
    PrimeFaces.current()
        .executeScript("PF('organisation_edit_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void closeTumorboard() throws ESRException {
    selectedTumorboard.setState(TumorboardStateEnum.Closed);
    redirectToOrganisationIndexWithSave();
    MessageUtil.get().addInfoMessage("MTB State changed successfully.");
  }

  public void redirectToOrganisationIndexWithSave() throws ESRException {
    saveData();
    openTumorbordOverview(true);
  }

  public void deleteTumorboard(Tumorboard tumorboard) {
    try {
      mtbCaller.deleteTumorboard(tumorboard);
      tumorboards.getTumorboards().remove(tumorboard);
      PrimeFaces.current().ajax().update("form");
      MessageUtil.get().addInfoMessage("MTB successfully deleted.");
    } catch (Exception e) {
      logger.error("An error occurred while deleting this tumorboard!", e);
      MessageUtil.get().addErrorMessage("An error occurred while deleting this MTB.");
    }
  }

  public Date getTbDate() {
    if (selectedTumorboard.getDate() == null) {
      return Date.from(LocalDate.now().atStartOfDay(defaultZoneId).toInstant());
    } else {
      return Date.from(selectedTumorboard.getDate().atStartOfDay(defaultZoneId).toInstant());
    }
  }

  public void setTbDate(Date tbDate) {
    tumorboard.setDate(tbDate.toInstant().atZone(defaultZoneId).toLocalDate());
  }

  public Patient pickSelectedPatient(String pid) {
    if (pid.isEmpty()) {
      return null;
    } else {
      return allPatients.stream().filter(patient -> patient.getPid().equalsIgnoreCase(pid))
          .findFirst().orElse(null);
    }
  }

  public String generateMorphology(String pid) {
    if (pid != null && !pid.equals("")) {
      Patient patient = pickSelectedPatient(pid);
      if (patient != null) {
        List<Morphology> morphologies = patient.getMorphologies();
        List<String> morphologyStrings =
            morphologies.stream()
                .map(Morphology::getName)
                .collect(Collectors.toList());
        return String.join("; ", morphologyStrings);
      }
    }
    return "";
  }

  public String generatePatientStatus(String pid) {
    if (pid != null && !pid.isEmpty()) {
      Patient patient = pickSelectedPatient(pid);
      if (patient != null) {
        return patient.getPresentationStatus();
      }
    }
    return "";
  }

  public String generateTopology(String pid) {
    if (pid != null && !pid.isEmpty()) {
      Patient patient = pickSelectedPatient(pid);
      if (patient != null) {
        List<Lesion> lesions = patient.getLesions();
        List<String> lesionsStrings =
            lesions.stream()
                .map(Lesion::getName)
                .collect(Collectors.toList());
        return String.join("; ", lesionsStrings);
      }
    }
    return "";
  }

  public List<String> getAllPatientStrings() {
    return allPatientStrings;
  }

  public void setAllPatientStrings(List<String> allPatientStrings) {
    this.allPatientStrings = allPatientStrings;
  }

  public Tumorboard getSelectedTumorboard() {
    return selectedTumorboard;
  }

  public void setSelectedTumorboard(Tumorboard selectedTumorboard) {
    this.selectedTumorboard = selectedTumorboard;
    this.newParticipants.clear();
    fillNewParticipants();
  }

  public Tumorboards getTumorboards() {
    return tumorboards;
  }

  public void setTumorboards(Tumorboards tumorboards) {
    this.tumorboards = tumorboards;
  }

  public Tumorboard getTumorboard() {
    return tumorboard;
  }

  public void setTumorboard(Tumorboard tumorboard) {
    this.tumorboard = tumorboard;
  }

  public List<TB_Participant> getAllParticipants() {
    return allParticipants;
  }

  public void setAllParticipants(List<TB_Participant> allParticipants) {
    this.allParticipants = allParticipants;
  }

  public List<TB_Participant> getAllGuests() {
    return allGuests;
  }

  public void setAllGuests(List<TB_Participant> allGuests) {
    this.allGuests = allGuests;
  }

  public List<TB_Participant> getNewParticipants() {
    return newParticipants;
  }

  public void setNewParticipants(List<TB_Participant> newParticipants) {
    this.newParticipants = newParticipants;
  }

}

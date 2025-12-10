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

import de.dkfz.esr.kc_dto.comment.CommentMailGroup;
import de.dkfz.esr.kc_dto.tumorboard.TB_Participant;
import de.dkfz.esr.knowledgeconnector.caller.CommentCaller;
import de.dkfz.esr.knowledgeconnector.caller.MTBCaller;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@SessionScoped
public class AdministrationBean implements Serializable {

  private static final long serialVersionUID = 1L;
  private final Logger logger = LoggerFactory.getLogger(AdministrationBean.class);

  private List<TB_Participant> participants;

  public List<TB_Participant> getParticipants() {
    return participants;
  }

  public void setParticipants(List<TB_Participant> participants) {
    this.participants = participants;
  }

  private List<CommentMailGroup> commentMailGroups;

  private TB_Participant selectedParticipant;

  public void openMTBParticipantsManagement() {
    try {
      MTBCaller caller = new MTBCaller();
      setParticipants(caller.getAllParticipantsWithMTBs());

      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("mtb_participants_management.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening MTB Participants Management", e);
    }
  }

  public TB_Participant getSelectedParticipant() {
    return selectedParticipant;
  }

  public void setSelectedParticipant(TB_Participant selectedParticipant) {
    this.selectedParticipant = selectedParticipant;
  }

  public void prepareParticipantMTBDialog(TB_Participant participant) {
    setSelectedParticipant(participant);
    PrimeFaces.current()
        .executeScript("PF('participant_mtbs_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void prepareEditParticipantMTBDialog(TB_Participant participant) {
    setSelectedParticipant(participant);
    PrimeFaces.current()
        .executeScript("PF('edit_mtb_participant_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void prepareNewParticipantMTBDialog() {
    TB_Participant new_participant = new TB_Participant("", "", "", "", "", "", false, true);
    new_participant.setNew_entry(true);
    prepareEditParticipantMTBDialog(new_participant);
  }

  public void cancelEditMTBParticipant() {
    setSelectedParticipant(null);
    PrimeFaces.current()
        .executeScript("PF('edit_mtb_participant_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveMTBParticipant() throws ESRException {
    TB_Participant participant_to_save = getSelectedParticipant();
    MTBCaller mtbCaller = new MTBCaller();
    if (participant_to_save.isNew_entry()) {
      mtbCaller.saveNewParticipant(participant_to_save);
    } else {
      mtbCaller.saveEditedParticipant(participant_to_save);
    }
    setSelectedParticipant(null);
    PrimeFaces.current()
        .executeScript("PF('edit_mtb_participant_dialog').hide();PF('blockUIWidget').unblock();");
  }
  private CommentMailGroup selectedCommentMailGroup;

  @PostConstruct
  public void init() throws ESRException {
    setParticipants(new ArrayList<>());
    setCommentMailGroups(new ArrayList<>());
  }

  public List<CommentMailGroup> getCommentMailGroups() {
    return commentMailGroups;
  }

  public void setCommentMailGroups(
      List<CommentMailGroup> commentMailGroups) {
    this.commentMailGroups = commentMailGroups;
  }

  public void openCommentMailGroupsManagement() {
    try {
      CommentCaller commentCaller = new CommentCaller();
      setCommentMailGroups(commentCaller.getCommentMailGroups());

      FacesContext.getCurrentInstance().getExternalContext()
          .redirect("comment_mail_group_management.xhtml?faces-redirect=true");
      FacesContext.getCurrentInstance().responseComplete();
    } catch (Exception e) {
      logger.error("Error opening MTB Participants Management", e);
    }
  }

  public CommentMailGroup getSelectedCommentMailGroup() {
    return selectedCommentMailGroup;
  }

  public void setSelectedCommentMailGroup(
      CommentMailGroup selectedCommentMailGroup) {
    this.selectedCommentMailGroup = selectedCommentMailGroup;
  }

  public void cancelEditCommentMailGroup() {
    setSelectedCommentMailGroup(null);
    PrimeFaces.current()
        .executeScript(
            "PF('edit_comment_mail_group_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void saveCommentMailGroup() throws ESRException {
    CommentMailGroup selectedCommentMailGroup_to_save = getSelectedCommentMailGroup();
    CommentCaller commentCaller = new CommentCaller();
    commentCaller.saveCommentMailGroup(selectedCommentMailGroup_to_save);
    setSelectedCommentMailGroup(null);
    if (selectedCommentMailGroup_to_save.isNew_entry()) {
      getCommentMailGroups().add(selectedCommentMailGroup_to_save);
    }
    PrimeFaces.current()
        .executeScript(
            "PF('edit_comment_mail_group_dialog').hide();PF('blockUIWidget').unblock();");
  }

  public void prepareNewPCommentMailGroupDialog() {
    CommentMailGroup new_commentMailGroup = new CommentMailGroup("", "", null);
    new_commentMailGroup.setNew_entry(true);
    prepareEditCommentMailGroupDialog(new_commentMailGroup);
  }

  public void prepareEditCommentMailGroupDialog(CommentMailGroup new_commentMailGroup) {
    setSelectedCommentMailGroup(new_commentMailGroup);
    PrimeFaces.current()
        .executeScript(
            "PF('edit_comment_mail_group_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void deleteCommentMailGroupDialog(CommentMailGroup selectedCommentMailGroup_to_delete) {
    try {
      getCommentMailGroups().remove(selectedCommentMailGroup_to_delete);
      CommentCaller commentCaller = new CommentCaller();
      commentCaller.deleteCommentMailGroupD(selectedCommentMailGroup_to_delete);
      setSelectedCommentMailGroup(null);
      PrimeFaces.current()
          .executeScript(
              "PF('blockUIWidget').unblock();");
    } catch (Exception e) {
      logger.error(
          "Error deleting comment recipient " + selectedCommentMailGroup_to_delete.getId(), e);
    }
  }
}

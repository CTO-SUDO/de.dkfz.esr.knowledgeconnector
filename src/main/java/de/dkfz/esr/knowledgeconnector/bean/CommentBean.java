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

import de.dkfz.esr.kc_dto.comment.Comment;
import de.dkfz.esr.kc_dto.comment.CommentFile;
import de.dkfz.esr.kc_dto.comment.CommentMailGroup;
import de.dkfz.esr.kc_dto.comment.Comments;
import de.dkfz.esr.knowledgeconnector.caller.CommentCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.MessageUtil;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.utility.MailService;
import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created on 07.08.2020
 */

@Named
@SessionScoped
public class CommentBean implements Serializable {

  private static final long serialVersionUID = 14L;
  private final CommentCaller commentCaller = new CommentCaller();
  private final Logger logger = LoggerFactory.getLogger(CommentBean.class);
  private Comments comments;
  private UploadedFile file;
  private List<UploadedFile> files = new ArrayList<>();
  private String usernameInKc;
  private Comment newComment;
  private Comment newReplyComment;
  private int amountmessages = 0;
  private StreamedContent downloadFile;
  private List<UploadedFile> replyFiles = new ArrayList<>();
  private UploadedFile replyFile;

  private List<CommentMailGroup> commentMailGroups;

  public List<CommentMailGroup> getCommentMailGroups() {
    return commentMailGroups;
  }

  public void setCommentMailGroups(
      List<CommentMailGroup> commentMailGroups) {
    this.commentMailGroups = commentMailGroups;
  }

  public static String removeHTMLTags(String comment) {
    String pRemoved = comment.replace("<p>", "").replace("</p>", "\n");
    return Jsoup.parse(pRemoved).text();
  }

  public Comments getComments() {
    return comments;
  }

  public void setComments(Comments comments) {
    this.comments = comments;
  }

  public UploadedFile getFile() {
    return file;
  }

  public void setFile(UploadedFile file) {
    this.file = file;
  }

  public boolean withFileUpload() {
    return ServerConfig.get().getKnowledgeconnector().getControl_elements().getComments()
        .getFile_upload();
  }

  public List<UploadedFile> getFiles() {
    return files;
  }

  public void setFiles(List<UploadedFile> files) {
    this.files = files;
  }

  @PostConstruct
  public void init() {
    setNewComment(new Comment(true));
    setNewReplyComment(null);
  }

  public void deleteReply(Comment comment) {
    comment.setReplycomment(false);
    setNewReplyComment(null);
    setNewComment(new Comment(true));
  }

  public void openComments(String username) throws ESRException {
    usernameInKc = username;
    setNewComment(new Comment(true));
    setNewReplyComment(null);
    setCommentMailGroups(commentCaller.getCommentMailGroups());
  }

  public String groupLabel(CommentMailGroup commentMailGroup) {
    if (commentMailGroup.getColor_code() != null && !commentMailGroup.getColor_code().isEmpty()) {
      return "#" + commentMailGroup.getColor_code();
    } else if (commentMailGroup.getName().contains("Bioinformatics")) {
      return "#baffc9";
    } else if (commentMailGroup.getName().contains("Physicians")) {
      return "#bae1ff";
    } else if (commentMailGroup.getName().contains("Project Management")) {
      return "#ffffba";
    } else if (commentMailGroup.getName().contains("Knowledge Connector")) {
      return "#ffdfba";
    } else {
      return "#ffb3ba";
    }
  }

  public String invertColor(String color) {
    Color background = Color.decode(color);
    Color invertedColor = new Color(
        255 - background.getRed(),
        255 - background.getGreen(),
        255 - background.getBlue()
    );
    return "#" + Integer.toHexString(invertedColor.getRGB()).substring(2);
  }

  public void createAddComment(String user, String pid)
      throws ESRException {
    //create comment to add
    newComment.setUser(user);
    newComment.setDate(LocalDateTime.now());
    newComment.setAnswers(new ArrayList<>());
    getComments().getComments().add(newComment);
    commentCaller.saveComment(getComments());
    getFiles().clear();
    String[] recipients = getRecipients(newComment.getCommentMailGroups());
    //sendMail
    String text;
    if (!StringUtils.isBlank(newComment.getTitle())) {
      text =
          "Dear Knowledge Connector User, \n\nthere is a new comment from " + user + " regarding "
              + pid + ":\n\n"
              + newComment.getTitle() + "\n\n"
              + removeHTMLTags(newComment.getComment()) + "\n"
              + "\nYou can answer the comment at " + ServerConfig.get().getKnowledgeconnector()
              .getBase().getUrl() + "?pid=" + pid + "&view=comments"
              + " . \n\nWith kind regards\nKC";
    } else {
      text =
          "Dear Knowledge Connector User, \n\nthere is a new comment from " + user + " regarding "
              + pid + ":\n\n"
              + removeHTMLTags(newComment.getComment()) + "\n"
              + "\nYou can answer the comment at " + ServerConfig.get().getKnowledgeconnector()
              .getBase().getUrl() + "?pid=" + pid + "&view=comments"
              + " . \n\nWith kind regards\nKC";
    }
    if (recipients != null && recipients.length > 0) {
      sendMail(recipients,
          text,
          "[" + ServerConfig.get().getKnowledgeconnector().getBase().getName()
              + "] New comment for patient " + pid);
    }
    setNewComment(new Comment(true));
    reloadComments(pid);
  }

  private void sendMail(String[] to_recipients, String text, String title) {
    if (ServerConfig.get().getKnowledgeconnector().geteMailService() != null
        && ServerConfig.get().getKnowledgeconnector().geteMailService().getHost() != null
        && !ServerConfig.get().getKnowledgeconnector().geteMailService().getHost().isEmpty()) {
      try {
        MailService.get().sendEmailWithMultipleReceiver(
            ServerConfig.get().getKnowledgeconnector().geteMailService().getFrom(),
            ServerConfig.get().getKnowledgeconnector().geteMailService().getHost(),
            ServerConfig.get().getKnowledgeconnector().geteMailService().getSmtp_port(),
            to_recipients, null, text, title,
            ServerConfig.get().getKnowledgeconnector().geteMailService().getReply_addresses()
                .toArray(new String[0]),
            ServerConfig.get().getKnowledgeconnector().getProxy() != null &&
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps() != null &&
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl() != null ?
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl().getHost()
                : null,
            ServerConfig.get().getKnowledgeconnector().getProxy() != null &&
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps() != null &&
                ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl() != null ?
                Integer.toString(
                    ServerConfig.get().getKnowledgeconnector().getProxy().getHttps().getUrl()
                        .getPort()) : null
        );
        MessageUtil.get().addInfoMessage("Mail send to " + String.join(",", to_recipients) + ".");
      } catch (ESRException e) {
        MessageUtil.get()
            .addErrorMessage("Error sending Mails to " + String.join(",", to_recipients) + ".");
        logger.error("Error sending mail.", e);
      }
    }
  }

  public void createAddReplyComment(String user, UUID parent_comment_id, String parent_user,
      String pid) throws ESRException {
    //create comment to add
    newReplyComment.setUser(user);
    newReplyComment.setDate(LocalDateTime.now());
    newReplyComment.setParent_comment_id(parent_comment_id);
    //if its an answer put comment in List Answer of parent comment
    if (parent_comment_id != null) {
      for (Comment comment : getComments().getComments()) {
        if (comment.getComment_id().equals(parent_comment_id)) {
          //Add comment to buffer comments
          comment.setEdited(true);
          comment.getAnswers().add(newReplyComment);
        }
      }
    }
    commentCaller.saveComment(getComments());
    getFiles().clear();
    //sendMail
    String[] recipients = getRecipientsForReply(newReplyComment.getCommentMailGroups(),
        parent_comment_id,
        parent_user);
    String text;
    if (!StringUtils.isBlank(newReplyComment.getTitle())) {
      text = "Dear Knowledge Connector User, \n\nthere is a new reply comment from " + user
          + " regarding " + pid + ":\n\n"
          + newReplyComment.getTitle() + "\n\n"
          + removeHTMLTags(newReplyComment.getComment()) + "\n"
          + "\nYou can answer the comment at " + ServerConfig.get().getKnowledgeconnector()
          .getBase().getUrl() + "?pid=" + pid + "&view=comments"
          + " . \n\nWith kind regards\nKC";
    } else {
      text = "Dear Knowledge Connector User, \n\nthere is a new reply comment from " + user
          + " regarding " + pid + ":\n\n"
          + removeHTMLTags(newReplyComment.getComment()) + "\n"
          + "\nYou can answer the comment at " + ServerConfig.get().getKnowledgeconnector()
          .getBase().getUrl() + "?pid=" + pid + "&view=comments"
          + " . \n\nWith kind regards\nKC";
    }
    if (recipients != null && recipients.length > 0) {
      sendMail(recipients,
          text,
          "[" + ServerConfig.get().getKnowledgeconnector().getBase().getName()
              + "] New comment for patient " + pid);
    }
    setNewReplyComment(null);
    setNewComment(new Comment(true));
    reloadComments(pid);
  }

  public String[] getRecipientsForReply(List<CommentMailGroup> commentMailGroups,
      UUID parent_comment_id,
      String parent_user) {
    List<String> recStrings = new ArrayList<>();
    for (CommentMailGroup commentMailGroup : commentMailGroups) {
      if (!commentMailGroup.getName().equals(usernameInKc)) {
        recStrings.add(commentMailGroup.getEmail());
      }
    }
    Comment firstComment = new Comment(true);
    List<String> userNames = new ArrayList<>();
    for (Comment comment : getComments().getComments()) {
      if (comment.getComment_id().equals(parent_comment_id)) {
        firstComment = comment;
      }
    }
    if (!firstComment.getUser().equals(usernameInKc)) {
      userNames.add(firstComment.getUser());
    }
    userNames.add(firstComment.getUser());
    if (firstComment.getAnswers() != null) {
      if (!firstComment.getAnswers().isEmpty()) {
        for (Comment answer : firstComment.getAnswers()) {
          if (!answer.getUser().equals(usernameInKc)) {
            userNames.add(answer.getUser());
          }
        }
      }
    }
    userNames.remove(usernameInKc);
    if (!userNames.contains(parent_user) && !parent_user.equals(usernameInKc)) {
      userNames.add(parent_user);
    }
    return recStrings.stream().distinct().toArray(String[]::new);
  }

  public String[] getRecipients(List<CommentMailGroup> commentMailGroups) {
    List<String> recStrings = new ArrayList<>();
    for (CommentMailGroup commentMailGroup : commentMailGroups) {
      recStrings.add(commentMailGroup.getEmail());
    }
    recStrings.addAll(
        ServerConfig.get().getKnowledgeconnector().geteMailService().getDefaultRecipients());
    return recStrings.toArray(new String[0]);
  }

  public void deleteFile(UUID delete) throws ESRException {
    for (Comment c : getComments().getComments()) {
      for (CommentFile f : c.getFiles()) {
        if (f.getId().equals(delete)) {
          c.getFiles().remove(f);
          commentCaller.deleteFileByID(delete);
          return;
        }
      }
      for (Comment answer : c.getAnswers()) {
        for (CommentFile f : answer.getFiles()) {
          if (f.getId().equals(delete)) {
            answer.getFiles().remove(f);
            commentCaller.deleteFileByID(delete);
            return;
          }
        }
      }
    }
  }

  public void deleteComment(Comment delete) throws ESRException {
    for (Comment comment : getComments().getComments()) {
      if (comment.equals(delete)) {
        getComments().getComments().remove(comment);
        //delete Comment from Database
        commentCaller.deleteCommentByID(delete);
        return;
      } else if (comment.getAnswers() != null) {
        for (Comment commenta : comment.getAnswers()) {
          if (commenta.equals(delete)) {
            comment.getAnswers().remove(commenta);
            //delete Comment from Database
            commentCaller.deleteCommentByID(delete);
            return;
          }
        }
      }
    }
  }

  public void reloadComments(String pid) {
    //Comments of Database
    try {
      if (pid != null) {
        Comments dbComments = commentCaller.getCommentsByPatient(pid);
        setComments(dbComments);
        if (getComments().getComments() != null) {
          for (Comment c : getComments().getComments()) {
            c.setReplyoutput(true);
          }
        }
      }
      setNewReplyComment(null);
      setNewComment(new Comment(true));
    } catch (Exception e) {
      logger.error(
          "Error getting comments for patient: '" + pid + "'.", e);
    }

    setAmountmessages(0);
  }

  public List<CommentFile> createFiles(UUID commentID, List<UploadedFile> uploadedFiles) {
    List<CommentFile> fileList = new ArrayList<>();
    for (UploadedFile uploadedFile : uploadedFiles) {
      if (uploadedFile != null) {
        CommentFile newFile = new CommentFile();
        newFile.setName(uploadedFile.getFileName());
        newFile.setId(UUID.randomUUID());
        newFile.setSize(uploadedFile.getSize());
        newFile.setFile(uploadedFile.getContent());
        newFile.setComment_id(commentID);
        newFile.setDate(LocalDateTime.now());
        newFile.setType(uploadedFile.getContentType());
        fileList.add(newFile);
      }
    }
    return fileList;
  }

  //get File from Database
  public byte[] getFileContent(UUID uuid) {
    CommentFile commentFile = new CommentFile();
    try {
      commentFile = commentCaller.getCommentFileByID(uuid);

    } catch (Exception e) {
      logger.error("Error getting file Content for File: '" + uuid + "'.", e);
    }
    return commentFile.getFile();
  }

  public UploadedFile getReplyFile() {
    return replyFile;
  }

  public void setReplyFile(UploadedFile replyFile) {
    this.replyFile = replyFile;
  }

  public List<UploadedFile> getReplyFiles() {
    return replyFiles;
  }

  public void setReplyFiles(List<UploadedFile> replyFiles) {
    this.replyFiles = replyFiles;
  }

  //get Files from Frontend
  public void handleFileUpload(FileUploadEvent event) {
    getFiles().add(event.getFile());
    List<UploadedFile> eventFile = new ArrayList<>();
    eventFile.add(event.getFile());
    List<CommentFile> commentFileList = createFiles(newComment.getComment_id(), eventFile);
    for (CommentFile cf : commentFileList) {
      newComment.getFiles().add(cf);
    }
  }

  public void handleReplyFileUpload(FileUploadEvent event) {
    getReplyFiles().add(event.getFile());
    List<UploadedFile> eventFile = new ArrayList<>();
    eventFile.add(event.getFile());
    List<CommentFile> commentFileList = createFiles(newReplyComment.getComment_id(), eventFile);
    for (CommentFile cf : commentFileList) {
      newReplyComment.getFiles().add(cf);
    }
  }

  public void deleteTempFile(UUID fileID) {
    if (getNewComment() != null) {
      for (CommentFile f : newComment.getFiles()) {
        if (f.getId().equals(fileID)) {
          newComment.getFiles().remove(f);
          return;
        }
      }
    }
    if (getNewReplyComment() != null) {
      for (CommentFile f : newReplyComment.getFiles()) {
        if (f.getId().equals(fileID)) {
          newReplyComment.getFiles().remove(f);
          return;
        }
      }
    }
  }

  public void handleReplyInput(UUID parentComment, String user) {
    setNewComment(null);
    for (Comment c : getComments().getComments()) {
      if (!c.getComment_id().equals(parentComment)) {
        c.setReplycomment(false);
        setNewReplyComment(null);
      }
    }
    for (Comment c : getComments().getComments()) {
      if (c.getComment_id().equals(parentComment)) {
        c.setReplycomment(!c.getReplycomment());
        setNewReplyComment(new Comment(true));
        setLablesForReplyComment(c, user);
      }
    }
  }

  public void setLablesForReplyComment(Comment comment, String user) {
    List<String> labelsToAdd = new ArrayList<>();
    List<CommentMailGroup> commentMailGroupsToAdd = new ArrayList<>();
    if (comment.getKeywords() != null) {
      labelsToAdd.addAll(comment.getKeywords());
    }
    if (comment.getCommentMailGroups() != null) {
      commentMailGroupsToAdd.addAll(comment.getCommentMailGroups());
    }
    if (comment.getAnswers() != null) {
      if (!comment.getAnswers().isEmpty()) {
        for (Comment answer : comment.getAnswers()) {
          if (answer.getKeywords() != null) {
            if (!answer.getKeywords().isEmpty()) {
              labelsToAdd.addAll(answer.getKeywords());
            }
          }
        }
      }
    }
    labelsToAdd.remove(usernameInKc);
    if (!comment.getUser().equals(user) && getCommentMailGroups().stream()
        .anyMatch(a -> a.getName().equals(comment.getUser()))) {
      commentMailGroupsToAdd.add(
          getCommentMailGroups().stream().filter(a -> a.getName().equals(comment.getUser()))
              .findFirst().orElse(null));
    }
    commentMailGroupsToAdd.removeIf(a -> a.getName().equals(user));
    getNewReplyComment().setTitle("[RE: " + comment.getTitle() + "]");
    getNewReplyComment().setKeywords(labelsToAdd.stream().distinct().collect(Collectors.toList()));
    getNewReplyComment().setCommentMailGroups(
        commentMailGroupsToAdd.stream().distinct().collect(Collectors.toList()));
  }

  public void handleReplyOutput(UUID Comment) {
    for (Comment c : getComments().getComments()) {
      if (c.getComment_id().equals(Comment)) {
        c.setReplyoutput(!c.getReplyoutput());
      }
    }
  }

  public void getCommentFile(Comment comment, CommentFile commentFile) {

    deleteFilesInBuffer();
    byte[] file = getFileContent(commentFile.getId());
    for (Comment c : getComments().getComments()) {
      if (c.getComment_id().equals(comment.getComment_id())) {
        for (CommentFile f : c.getFiles()) {
          if (f.getId().equals(commentFile.getId())) {
            f.setFile(file);
            prepareDownloadedFile(f);
          }
        }
      } else {
        for (Comment answer : c.getAnswers()) {
          if (answer.getComment_id().equals(comment.getComment_id())) {
            for (CommentFile f : answer.getFiles()) {
              if (f.getId().equals(commentFile.getId())) {
                f.setFile(file);
                prepareDownloadedFile(f);
              }
            }
          }
        }
      }
    }
  }

  public void deleteFilesInBuffer() {

    for (Comment c : getComments().getComments()) {
      for (CommentFile f : c.getFiles()) {
        f.setFile(null);
      }
      for (Comment answer : c.getAnswers()) {
        for (CommentFile f : answer.getFiles()) {
          f.setFile(null);
        }
      }
    }
  }

  public void prepareDownloadedFile(CommentFile commentFile) {
    downloadFile = new DefaultStreamedContent();
    ByteArrayInputStream file = new ByteArrayInputStream(commentFile.getFile());

    downloadFile = DefaultStreamedContent.builder()
        .contentType(commentFile.getType())
        .name(commentFile.getName())
        .stream(() -> file)
        .build();
  }

  public boolean answer(Comment comment) {
    if (comment.getAnswers().size() == 0 || comment.getAnswers() == null) {
      return false;
    } else {
      return comment.getAnswers().size() != 0 && comment.getAnswers() != null;
    }
  }

  public boolean hint() {
    boolean hint = false;
    if (newComment.getFiles().size() != 0 && newComment.getFiles() != null) {
      if (newComment.getComment() == null || newComment.getComment().equals("")) {
        hint = true;
      }
    }
    return hint;
  }

  public boolean replyHint() {
    boolean hint = false;
    if (newReplyComment.getFiles().size() != 0 && newReplyComment.getFiles() != null) {
      if (newReplyComment.getComment() == null || newReplyComment.getComment().equals("")) {
        hint = true;
      }
    }
    return hint;
  }

  public Comment getNewComment() {
    return newComment;
  }

  public void setNewComment(Comment newComment) {
    this.newComment = newComment;
  }

  public Comment getNewReplyComment() {
    return newReplyComment;
  }

  public void setNewReplyComment(Comment newReplyComment) {
    this.newReplyComment = newReplyComment;
  }

  public StreamedContent getDownloadFile() {
    return downloadFile;
  }

  public void setDownloadFile(StreamedContent downloadFile) {
    this.downloadFile = downloadFile;
  }

  public int getAmountmessages() {
    return amountmessages;
  }

  public void setAmountmessages(int amountmessages) {
    this.amountmessages = amountmessages;
  }
}

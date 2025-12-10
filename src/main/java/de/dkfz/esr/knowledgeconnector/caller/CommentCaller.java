package de.dkfz.esr.knowledgeconnector.caller;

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
import com.google.gson.reflect.TypeToken;
import de.dkfz.esr.json_library.GsonHelper;
import de.dkfz.esr.kc_dto.comment.Comment;
import de.dkfz.esr.kc_dto.comment.CommentFile;
import de.dkfz.esr.kc_dto.comment.CommentMailGroup;
import de.dkfz.esr.kc_dto.comment.Comments;
import de.dkfz.esr.knowledgeconnector.config.Knowledgeconnector;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.transmission.json.PatientRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionRequest;
import de.dkfz.esr.transmissionlibrary.transmission.json.TransmissionResponse;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.inject.Named;
import javax.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
public class CommentCaller extends ACaller {

  private final Logger logger = LoggerFactory.getLogger(ClinicalDataCaller.class);

  public Comments getCommentsByPatient(String pid) throws ESRException {

    PatientRequest prq = new PatientRequest();
    prq.setPid(pid);
    Date date = new Date();
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
    String strDate = formatter.format(date);
    prq.setDate(strDate);
    return sendCommentsRequest(prq);
  }

  private Comments sendCommentsRequest(PatientRequest poolrequest)
      throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<PatientRequest> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(poolrequest);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/get/comments",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      } else {
        Gson gson = GsonHelper.get().getNewGson();
        Type type = new TypeToken<TransmissionResponse<Comments>>() {
        }.getType();
        TransmissionResponse<Comments> tr = gson.fromJson(response.readEntity(String.class), type);
        return tr.getResponse();
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling pool worker", e);
    }
  }

  public CommentFile getCommentFileByID(UUID uuid) throws ESRException {
    return sendCommentFilesRequest(uuid);
  }

  private CommentFile sendCommentFilesRequest(UUID uuid)
      throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<UUID> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(uuid);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/get/commentFile",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      Gson gson = GsonHelper.get().getNewGson();
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      } else {
        Type type = new TypeToken<TransmissionResponse<CommentFile
            >>() {
        }.getType();
        TransmissionResponse<CommentFile> tr = gson.fromJson(response.readEntity(String.class),
            type);
        return tr.getResponse();
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling pool worker", e);
    }
  }

  public void deleteCommentByID(Comment comment) throws ESRException {
    Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Comment> request = new TransmissionRequest<>();
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(comment);
    deleteCommentsRequest(request);
  }

  private void deleteCommentsRequest(TransmissionRequest<Comment> commentsRequest)
      throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      Response response = getResponsePOST(commentsRequest.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/delete/comment",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling pool worker", e);
    }
  }

  public void deleteFileByID(UUID fileID) throws ESRException {
    deleteCommentFileRequest(fileID);
  }

  private void deleteCommentFileRequest(UUID uuid)
      throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<UUID> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(uuid);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/delete/file",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling pool worker", e);
    }

  }

  public void saveComment(Comments comments) throws ESRException {
    Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
    String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
    TransmissionRequest<Comments> request = new TransmissionRequest<>();
    request.setApiKey(kcConfig.getBase().getApiKey());
    request.setTransmissionId(transmissionId);
    request.setRequest(comments);
    saveCommentRequest(request);
  }

  public void saveCommentMailGroup(CommentMailGroup commentMailGroup) throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<CommentMailGroup> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(commentMailGroup);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/save/comment_mail_group",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException("Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling kc worker", e);
    }
  }

  public void deleteCommentMailGroupD(CommentMailGroup commentMailGroup) throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<CommentMailGroup> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);
      request.setRequest(commentMailGroup);
      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl()
              + "/api/comments/delete/comment_mail_group",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling kc worker", e);
    }
  }

  public List<CommentMailGroup> getCommentMailGroups() throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      String transmissionId = kcConfig.getBase().getName() + "_" + System.currentTimeMillis();
      TransmissionRequest<CommentMailGroup> request = new TransmissionRequest<>();
      request.setApiKey(kcConfig.getBase().getApiKey());
      request.setTransmissionId(transmissionId);

      Response response = getResponsePOST(request.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/get/comment_mail_groups",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger.error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
      Type type = new TypeToken<TransmissionResponse<List<CommentMailGroup>>>() {
      }.getType();
      TransmissionResponse<List<CommentMailGroup>> tr = gson
          .fromJson(response.readEntity(String.class), type);
      List<CommentMailGroup> r = tr.getResponse();
      r.sort(Comparator.comparing(CommentMailGroup::getColor_code));
      return r;
    } catch (Exception e) {
      throw new ESRException("Error while calling kc worker", e);
    }
  }

  private void saveCommentRequest(TransmissionRequest<Comments> commentsRequest)
      throws ESRException {
    try {
      Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
      Response response = getResponsePOST(commentsRequest.toJSON(),
          kcConfig.getLinks().getPoolWorker().getUrl() + "/api/comments/save/comment",
          kcConfig.getLinks().getPoolWorker().getUse_proxy() ? kcConfig.getProxy() : null);
      if (!(response.getStatus() == 202 || response.getStatus() == 200)) {
        logger
            .error("Error code:" + response.getStatus() + ".");
        throw new ESRException(
            "Transmission returned with code " + response.getStatus() + ".");
      }
    } catch (Exception e) {
      throw new ESRException("Error while calling kc worker", e);
    }
  }
}

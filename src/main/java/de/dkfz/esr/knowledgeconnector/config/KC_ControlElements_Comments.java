package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_ControlElements_Comments extends GsonClass {

  private Boolean file_upload;

  public KC_ControlElements_Comments() {
  }

  public KC_ControlElements_Comments(Boolean file_upload) {
    this.file_upload = file_upload;
  }

  public Boolean getFile_upload() {
    return file_upload != null ? file_upload : false;
  }

  public void setFile_upload(Boolean file_upload) {
    this.file_upload = file_upload;
  }
}

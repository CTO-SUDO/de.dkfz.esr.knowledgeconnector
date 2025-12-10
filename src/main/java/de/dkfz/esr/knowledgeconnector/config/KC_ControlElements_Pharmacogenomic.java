package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_ControlElements_Pharmacogenomic extends GsonClass {

  private Boolean use_bockbase;

  public KC_ControlElements_Pharmacogenomic(Boolean use_bockbase) {
    this.use_bockbase = use_bockbase;
  }

  public Boolean getUse_bockbase() {
    return use_bockbase;
  }

  public void setUse_bockbase(Boolean use_bockbase) {
    this.use_bockbase = use_bockbase;
  }

  public KC_ControlElements_Pharmacogenomic() {
  }

}

package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_Plugins extends GsonClass {

  private Boolean r;
  private Boolean ibm;
  private Boolean variants;
  private Boolean clinical;
  private Boolean varsome;

  public KC_Plugins(Boolean r, Boolean ibm, Boolean variants, Boolean clinical, Boolean varsome) {
    this.r = r;
    this.ibm = ibm;
    this.variants = variants;
    this.clinical = clinical;
    this.varsome = varsome;
  }

  public KC_Plugins() {
  }

  public Boolean getClinical() {
    return clinical != null ? clinical : false;
  }

  public void setClinical(Boolean clinical) {
    this.clinical = clinical;
  }

  public Boolean getR() {
    return r != null ? r : false;
  }

  public void setR(Boolean r) {
    this.r = r;
  }

  public Boolean getIbm() {
    return ibm != null ? ibm : false;
  }

  public void setIbm(Boolean ibm) {
    this.ibm = ibm;
  }

  public Boolean getVariants() {
    return variants != null ? variants : false;
  }

  public void setVariants(Boolean variants) {
    this.variants = variants;
  }

  public Boolean getVarsome() {
    return varsome != null ? varsome : false;
  }

  public void setVarsome(Boolean varsome) {
    this.varsome = varsome;
  }
}

package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_ControlElements_MoreInfo extends GsonClass {

  private Boolean add_references_external;
  private Boolean add_references_internal;
  private Boolean copy_drug_information;
  private Boolean copy_pathway;
  private Boolean copy_biological_effect;
  private Boolean copy_biomarker_information;

  public KC_ControlElements_MoreInfo() {
  }

  public KC_ControlElements_MoreInfo(Boolean add_references_external,
      Boolean add_references_internal, Boolean copy_drug_information, Boolean copy_pathway,
      Boolean copy_biological_effect, Boolean copy_biomarker_information) {
    this.add_references_external = add_references_external;
    this.add_references_internal = add_references_internal;
    this.copy_drug_information = copy_drug_information;
    this.copy_pathway = copy_pathway;
    this.copy_biological_effect = copy_biological_effect;
    this.copy_biomarker_information = copy_biomarker_information;
  }

  public Boolean getAdd_references_external() {
    return add_references_external != null ? add_references_external : false;
  }

  public void setAdd_references_external(Boolean add_references_external) {
    this.add_references_external = add_references_external;
  }

  public Boolean getAdd_references_internal() {
    return add_references_internal != null ? add_references_internal : false;
  }

  public void setAdd_references_internal(Boolean add_references_internal) {
    this.add_references_internal = add_references_internal;
  }

  public Boolean getCopy_drug_information() {
    return copy_drug_information != null ? copy_drug_information : false;
  }

  public void setCopy_drug_information(Boolean copy_drug_information) {
    this.copy_drug_information = copy_drug_information;
  }

  public Boolean getCopy_pathway() {
    return copy_pathway != null ? copy_pathway : false;
  }

  public void setCopy_pathway(Boolean copy_pathway) {
    this.copy_pathway = copy_pathway;
  }

  public Boolean getCopy_biological_effect() {
    return copy_biological_effect != null ? copy_biological_effect : false;
  }

  public void setCopy_biological_effect(Boolean copy_biological_effect) {
    this.copy_biological_effect = copy_biological_effect;
  }

  public Boolean getCopy_biomarker_information() {
    return copy_biomarker_information != null ? copy_biomarker_information : false;
  }

  public void setCopy_biomarker_information(Boolean copy_biomarker_information) {
    this.copy_biomarker_information = copy_biomarker_information;
  }
}

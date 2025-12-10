package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_ControlElements_Sidebar extends GsonClass {

  private List<String> used_morphology_types;
  private List<String> used_diagnosis_types;
  private List<String> used_clinical_parameter_types;
  private List<String> newest_clinical_parameter_types;

  public KC_ControlElements_Sidebar(
      List<String> used_morphology_types, List<String> used_diagnosis_types,
      List<String> used_clinical_parameter_types,
      List<String> newest_clinical_parameter_types) {
    this.used_morphology_types = used_morphology_types;
    this.used_diagnosis_types = used_diagnosis_types;
    this.used_clinical_parameter_types = used_clinical_parameter_types;
    this.newest_clinical_parameter_types = newest_clinical_parameter_types;
  }

  public KC_ControlElements_Sidebar() {
  }

  public List<String> getUsed_morphology_types() {
    return used_morphology_types;
  }

  public void setUsed_morphology_types(List<String> used_morphology_types) {
    this.used_morphology_types = used_morphology_types;
  }

  public List<String> getUsed_diagnosis_types() {
    return used_diagnosis_types;
  }

  public void setUsed_diagnosis_types(List<String> used_diagnosis_types) {
    this.used_diagnosis_types = used_diagnosis_types;
  }

  public List<String> getUsed_clinical_parameter_types() {
    return used_clinical_parameter_types;
  }

  public void setUsed_clinical_parameter_types(
      List<String> used_clinical_parameter_types) {
    this.used_clinical_parameter_types = used_clinical_parameter_types;
  }

  public List<String> getNewest_clinical_parameter_types() {
    return newest_clinical_parameter_types;
  }

  public void setNewest_clinical_parameter_types(List<String> newest_clinical_parameter_types) {
    this.newest_clinical_parameter_types = newest_clinical_parameter_types;
  }

}

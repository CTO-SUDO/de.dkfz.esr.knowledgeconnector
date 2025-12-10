package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_ControlElements_IBMs extends GsonClass {

  private String default_biomarker;
  private List<String> used_groups;
  private List<String> used_types;
  private List<String> selectable_types;

  public KC_ControlElements_IBMs(String default_biomarker, List<String> used_groups,
      List<String> used_types, List<String> selectable_types) {
    this.default_biomarker = default_biomarker;
    this.used_groups = used_groups;
    this.used_types = used_types;
    this.selectable_types = selectable_types;
  }

  public List<String> getSelectable_types() {
    return selectable_types;
  }

  public void setSelectable_types(List<String> selectable_types) {
    this.selectable_types = selectable_types;
  }

  public KC_ControlElements_IBMs() {
  }

  public List<String> getUsed_groups() {
    return used_groups;
  }

  public void setUsed_groups(List<String> used_groups) {
    this.used_groups = used_groups;
  }

  public List<String> getUsed_types() {
    return used_types;
  }

  public void setUsed_types(List<String> used_types) {
    this.used_types = used_types;
  }

  public String getDefault_biomarker() {
    return default_biomarker;
  }

  public void setDefault_biomarker(String default_biomarker) {
    this.default_biomarker = default_biomarker;
  }
}

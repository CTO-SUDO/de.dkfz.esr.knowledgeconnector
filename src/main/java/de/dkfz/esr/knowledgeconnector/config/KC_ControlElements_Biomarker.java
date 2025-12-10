package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_ControlElements_Biomarker extends GsonClass {

  private Boolean show_meta;
  private Boolean show_comments;
  private Boolean show_history;
  private Boolean show_filtered_history;
  private List<String> used_groups;
  private List<String> used_types;
  private List<String> selectable_types;

  public KC_ControlElements_Biomarker(Boolean show_meta, Boolean show_comments,
      Boolean show_history,
      Boolean show_filtered_history, List<String> used_groups,
      List<String> used_types, List<String> selectable_types) {
    this.show_meta = show_meta;
    this.show_comments = show_comments;
    this.show_history = show_history;
    this.show_filtered_history = show_filtered_history;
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

  public KC_ControlElements_Biomarker() {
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

  public Boolean getShow_meta() {
    return show_meta;
  }

  public void setShow_meta(Boolean show_meta) {
    this.show_meta = show_meta;
  }

  public Boolean getShow_comments() {
    return show_comments;
  }

  public void setShow_comments(Boolean show_comments) {
    this.show_comments = show_comments;
  }

  public Boolean getShow_history() {
    return show_history;
  }

  public void setShow_history(Boolean show_history) {
    this.show_history = show_history;
  }

  public Boolean getShow_filtered_history() {
    return show_filtered_history;
  }

  public void setShow_filtered_history(Boolean show_filtered_history) {
    this.show_filtered_history = show_filtered_history;
  }

}

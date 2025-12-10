package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_ControlElements_General extends GsonClass {

  private Boolean use_tags;
  private String start_view;
  private List<String> used_views;

  public KC_ControlElements_General(Boolean use_tags, String start_view, List<String> used_views) {
    this.use_tags = use_tags;
    this.start_view = start_view;
    this.used_views = used_views;
  }

  public List<String> getUsed_views() {
    return used_views;
  }

  public KC_ControlElements_General() {
  }

  public void setUsed_views(List<String> used_views) {
    this.used_views = used_views;
  }

  public Boolean getUse_tags() {
    return use_tags != null ? use_tags : false;
  }

  public void setUse_tags(Boolean use_tags) {
    this.use_tags = use_tags;
  }

  public String getStart_view() {
    return start_view;
  }

  public void setStart_view(String start_view) {
    this.start_view = start_view;
  }
}

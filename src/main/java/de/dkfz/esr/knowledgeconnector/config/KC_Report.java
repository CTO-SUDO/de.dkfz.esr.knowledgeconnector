package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_Report extends GsonClass {

  private String name;
  private String url;

  public KC_Report(String name, String url) {
    this.name = name;
    this.url = url;
  }

  public KC_Report() {
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}

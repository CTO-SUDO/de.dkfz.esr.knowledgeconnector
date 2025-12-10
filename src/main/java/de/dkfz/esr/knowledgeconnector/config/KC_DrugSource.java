package de.dkfz.esr.knowledgeconnector.config;

public class KC_DrugSource {

  private KC_Link api;
  private KC_Link file;

  public KC_DrugSource() {
  }

  public KC_DrugSource(KC_Link api, KC_Link file) {
    this.api = api;
    this.file = file;
  }

  public KC_Link getApi() {
    return api;
  }

  public void setApi(KC_Link api) {
    this.api = api;
  }

  public KC_Link getFile() {
    return file;
  }

  public void setFile(KC_Link file) {
    this.file = file;
  }
}

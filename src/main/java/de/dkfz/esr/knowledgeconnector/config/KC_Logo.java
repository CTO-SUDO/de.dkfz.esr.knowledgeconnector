package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_Logo extends GsonClass {

  private KC_Link logo;
  private KC_Link link;

  public KC_Logo() {
  }

  public KC_Logo(KC_Link logo, KC_Link link) {
    this.logo = logo;
    this.link = link;
  }

  public KC_Link getLogo() {
    return logo;
  }

  public void setLogo(KC_Link logo) {
    this.logo = logo;
  }

  public KC_Link getLink() {
    return link;
  }

  public void setLink(KC_Link link) {
    this.link = link;
  }
}

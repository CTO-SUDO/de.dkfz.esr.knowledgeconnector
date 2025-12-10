package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import de.dkfz.esr.transmissionlibrary.config.Proxy;

public class Knowledgeconnector extends GsonClass {

  private KC_Base base;
  private KC_EMailService eMailService;
  private KC_Plugins plugins;
  private KC_ControlElements control_elements;
  private Proxy proxy;
  private KC_Links links;

  public Knowledgeconnector(KC_Base base, KC_EMailService eMailService, KC_Plugins plugins,
      KC_ControlElements control_elements, Proxy proxy,
      KC_Links links, KC_UserGroups user_groups) {
    this.base = base;
    this.eMailService = eMailService;
    this.plugins = plugins;
    this.control_elements = control_elements;
    this.proxy = proxy;
    this.links = links;
    this.user_groups = user_groups;
  }

  public Proxy getProxy() {
    return proxy;
  }

  public void setProxy(Proxy proxy) {
    this.proxy = proxy;
  }

  public KC_Links getLinks() {
    return links;
  }

  public void setLinks(KC_Links links) {
    this.links = links;
  }

  private KC_UserGroups user_groups;

  public Knowledgeconnector() {
  }

  public KC_UserGroups getUser_groups() {
    return user_groups;
  }

  public void setUser_groups(KC_UserGroups user_groups) {
    this.user_groups = user_groups;
  }

  public KC_Base getBase() {
    return base;
  }

  public void setBase(KC_Base base) {
    this.base = base;
  }

  public KC_EMailService geteMailService() {
    return eMailService;
  }

  public void seteMailService(KC_EMailService eMailService) {
    this.eMailService = eMailService;
  }

  public KC_Plugins getPlugins() {
    return plugins;
  }

  public void setPlugins(KC_Plugins plugins) {
    this.plugins = plugins;
  }

  public KC_ControlElements getControl_elements() {
    return control_elements;
  }

  public void setControl_elements(
      KC_ControlElements control_elements) {
    this.control_elements = control_elements;
  }
}

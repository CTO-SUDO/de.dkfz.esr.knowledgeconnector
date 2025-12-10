package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_ControlElements extends GsonClass {

  private KC_ControlElements_General general;
  private KC_ControlElements_Comments comments;
  private KC_ControlElements_MoreInfo more_info;
  private KC_ControlElements_Variants genetic_biomarker;
  private KC_ControlElements_IBMs integrated_biomarker;
  private KC_ControlElements_Biomarker biomarker;
  private KC_ControlElements_Sidebar sidebar;
  private KC_ControlElements_Pharmacogenomic pharmacogenomic;
  private KC_DefaultFilter default_filter;
  private KC_ControlElements_LandingSite landing_site;

  public KC_ControlElements_LandingSite getLanding_site() {
    return landing_site;
  }

  public void setLanding_site(KC_ControlElements_LandingSite landing_site) {
    this.landing_site = landing_site;
  }

  public KC_ControlElements(KC_ControlElements_General general,
      KC_ControlElements_Comments comments,
      KC_ControlElements_MoreInfo more_info, KC_ControlElements_Variants genetic_biomarker,
      KC_ControlElements_IBMs integrated_biomarker, KC_ControlElements_Biomarker biomarker,
      KC_ControlElements_Sidebar sidebar, KC_ControlElements_Pharmacogenomic pharmacogenomic,
      KC_DefaultFilter default_filter, KC_ControlElements_LandingSite landing_site) {
    this.general = general;
    this.comments = comments;
    this.more_info = more_info;
    this.genetic_biomarker = genetic_biomarker;
    this.integrated_biomarker = integrated_biomarker;
    this.biomarker = biomarker;
    this.sidebar = sidebar;
    this.pharmacogenomic = pharmacogenomic;
    this.default_filter = default_filter;
  }

  public KC_DefaultFilter getDefault_filter() {
    return default_filter;
  }

  public void setDefault_filter(KC_DefaultFilter default_filter) {
    this.default_filter = default_filter;
  }

  public KC_ControlElements() {
  }

  public KC_ControlElements_Pharmacogenomic getPharmacogenomic() {
    return pharmacogenomic;
  }

  public void setPharmacogenomic(
      KC_ControlElements_Pharmacogenomic pharmacogenomic) {
    this.pharmacogenomic = pharmacogenomic;
  }

  public KC_ControlElements_Sidebar getSidebar() {
    return sidebar;
  }

  public void setSidebar(KC_ControlElements_Sidebar sidebar) {
    this.sidebar = sidebar;
  }

  public KC_ControlElements_Biomarker getBiomarker() {
    return biomarker;
  }

  public void setBiomarker(KC_ControlElements_Biomarker biomarker) {
    this.biomarker = biomarker;
  }

  public KC_ControlElements_General getGeneral() {
    return general;
  }

  public void setGeneral(KC_ControlElements_General general) {
    this.general = general;
  }

  public KC_ControlElements_Comments getComments() {
    return comments;
  }

  public void setComments(KC_ControlElements_Comments comments) {
    this.comments = comments;
  }

  public KC_ControlElements_MoreInfo getMore_info() {
    return more_info;
  }

  public void setMore_info(KC_ControlElements_MoreInfo more_info) {
    this.more_info = more_info;
  }

  public KC_ControlElements_Variants getGenetic_biomarker() {
    return genetic_biomarker;
  }

  public void setGenetic_biomarker(
      KC_ControlElements_Variants genetic_biomarker) {
    this.genetic_biomarker = genetic_biomarker;
  }

  public KC_ControlElements_IBMs getIntegrated_biomarker() {
    return integrated_biomarker;
  }

  public void setIntegrated_biomarker(
      KC_ControlElements_IBMs integrated_biomarker) {
    this.integrated_biomarker = integrated_biomarker;
  }
}

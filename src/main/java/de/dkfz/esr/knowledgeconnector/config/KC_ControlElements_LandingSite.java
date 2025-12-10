package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_ControlElements_LandingSite extends GsonClass {

  private Boolean show_mtb_org;
  private Boolean show_mtb_prep;
  private Boolean show_bockbase;
  private Boolean show_patient_overview;

  public KC_ControlElements_LandingSite(Boolean show_mtb_org, Boolean show_mtb_prep,
      Boolean show_bockbase, Boolean show_patient_overview) {
    this.show_mtb_org = show_mtb_org;
    this.show_mtb_prep = show_mtb_prep;
    this.show_bockbase = show_bockbase;
    this.show_patient_overview = show_patient_overview;
  }

  public KC_ControlElements_LandingSite() {
  }

  public Boolean getShow_mtb_org() {
    return show_mtb_org;
  }

  public void setShow_mtb_org(Boolean show_mtb_org) {
    this.show_mtb_org = show_mtb_org;
  }

  public Boolean getShow_mtb_prep() {
    return show_mtb_prep;
  }

  public void setShow_mtb_prep(Boolean show_mtb_prep) {
    this.show_mtb_prep = show_mtb_prep;
  }

  public Boolean getShow_bockbase() {
    return show_bockbase;
  }

  public void setShow_bockbase(Boolean show_bockbase) {
    this.show_bockbase = show_bockbase;
  }

  public Boolean getShow_patient_overview() {
    return show_patient_overview;
  }

  public void setShow_patient_overview(Boolean show_patient_overview) {
    this.show_patient_overview = show_patient_overview;
  }
}

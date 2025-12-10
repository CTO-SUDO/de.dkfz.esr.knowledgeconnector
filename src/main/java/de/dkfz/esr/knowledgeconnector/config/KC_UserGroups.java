package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;

public class KC_UserGroups extends GsonClass {

  private String developer;
  private String medic;
  private String bioinf;
  private String project_management;

  public KC_UserGroups() {
  }

  public KC_UserGroups(String developer, String medic, String bioinf, String project_management) {
    this.developer = developer;
    this.medic = medic;
    this.bioinf = bioinf;
    this.project_management = project_management;
  }

  public String getDeveloper() {
    return developer;
  }

  public void setDeveloper(String developer) {
    this.developer = developer;
  }

  public String getMedic() {
    return medic;
  }

  public void setMedic(String medic) {
    this.medic = medic;
  }

  public String getBioinf() {
    return bioinf;
  }

  public void setBioinf(String bioinf) {
    this.bioinf = bioinf;
  }

  public String getProject_management() {
    return project_management;
  }

  public void setProject_management(String project_management) {
    this.project_management = project_management;
  }
}

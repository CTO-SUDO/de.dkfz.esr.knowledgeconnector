package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.transmissionlibrary.config.Base;
import java.util.List;

public class KC_Base extends Base {

  private List<String> projects;
  private String url;
  private List<KC_Report> reports;
  private String administration_email;
  private Boolean mtb_question;
  private Boolean pub;

  public Boolean getPub() {
    return pub;
  }

  public void setPub(Boolean pub) {
    this.pub = pub;
  }

  public KC_Base(String name, String apiKey, List<String> authorized_apiKeys, Boolean keycloak,
      List<String> projects, String url, Boolean maintenance,Boolean pub, String administration_email,
      Boolean mtb_question, List<KC_Report> reports) {
    super(name, apiKey, authorized_apiKeys, keycloak, maintenance);
    this.projects = projects;
    this.url = url;
    this.administration_email = administration_email;
    this.mtb_question = mtb_question;
    this.pub = pub;
    this.reports = reports;
  }

  public List<KC_Report> getReports() {
    return reports;
  }

  public void setReports(List<KC_Report> reports) {
    this.reports = reports;
  }

  public Boolean getMtb_question() {
    return mtb_question;
  }

  public void setMtb_question(Boolean mtb_question) {
    this.mtb_question = mtb_question;
  }

  public String getAdministration_email() {
    return administration_email;
  }

  public KC_Base() {
    super();
  }

  public void setAdministration_email(String administration_email) {
    this.administration_email = administration_email;
  }

  public List<String> getProjects() {
    return projects;
  }

  public void setProjects(List<String> projects) {
    this.projects = projects;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }
}

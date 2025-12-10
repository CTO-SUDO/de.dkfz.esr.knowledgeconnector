package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;

public class KC_Links extends GsonClass {

  private KC_Link poolWorker;
  private KC_Link dumpWorker;
  private KC_Link rserver;
  private KC_Link kdbWorker;
  private KC_Link kdbView;
  private KC_Link mtb_reports;
  private KC_Link mtb_report_js;
  private KC_Link mtb_info;
  private List<KC_Link> logos_index;
  private List<KC_Logo> logos_pages;
  private KC_DrugSource drugs;

  public KC_Links(KC_Link poolWorker, KC_Link dumpWorker, KC_Link rserver, KC_Link kdbWorker,
      KC_Link kdbView, KC_Link mtb_reports, KC_Link mtb_report_js, KC_Link mtb_info,
      List<KC_Link> logos_index, List<KC_Logo> logos_pages, KC_DrugSource drugs) {
    this.poolWorker = poolWorker;
    this.dumpWorker = dumpWorker;
    this.rserver = rserver;
    this.kdbWorker = kdbWorker;
    this.kdbView = kdbView;
    this.mtb_reports = mtb_reports;
    this.mtb_report_js = mtb_report_js;
    this.mtb_info = mtb_info;
    this.logos_index = logos_index;
    this.logos_pages = logos_pages;
    this.drugs = drugs;
  }

  public KC_Links() {
  }

  public KC_DrugSource getDrugs() {
    return drugs;
  }

  public void setDrugs(KC_DrugSource drugs) {
    this.drugs = drugs;
  }

  public KC_Link getKdbWorker() {
    return kdbWorker;
  }

  public void setKdbWorker(KC_Link kdbWorker) {
    this.kdbWorker = kdbWorker;
  }

  public KC_Link getKdbView() {
    return kdbView;
  }

  public void setKdbView(KC_Link kdbView) {
    this.kdbView = kdbView;
  }

  public KC_Link getMtb_reports() {
    return mtb_reports;
  }

  public void setMtb_reports(KC_Link mtb_reports) {
    this.mtb_reports = mtb_reports;
  }

  public KC_Link getMtb_report_js() {
    return mtb_report_js;
  }

  public void setMtb_report_js(KC_Link mtb_report_js) {
    this.mtb_report_js = mtb_report_js;
  }

  public KC_Link getMtb_info() {
    return mtb_info;
  }

  public void setMtb_info(KC_Link mtb_info) {
    this.mtb_info = mtb_info;
  }

  public List<KC_Link> getLogos_index() {
    return logos_index;
  }

  public void setLogos_index(List<KC_Link> logos_index) {
    this.logos_index = logos_index;
  }

  public List<KC_Logo> getLogos_pages() {
    return logos_pages;
  }

  public void setLogos_pages(List<KC_Logo> logos_pages) {
    this.logos_pages = logos_pages;
  }

  public KC_Link getPoolWorker() {
    return poolWorker;
  }

  public void setPoolWorker(KC_Link poolWorker) {
    this.poolWorker = poolWorker;
  }

  public KC_Link getDumpWorker() {
    return dumpWorker;
  }

  public void setDumpWorker(KC_Link dumpWorker) {
    this.dumpWorker = dumpWorker;
  }

  public KC_Link getRserver() {
    return rserver;
  }

  public void setRserver(KC_Link rserver) {
    this.rserver = rserver;
  }
}

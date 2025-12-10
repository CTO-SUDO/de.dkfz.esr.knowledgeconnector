package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.util.List;
import java.util.Map;

public class KC_ControlElements_Variants extends GsonClass {

  private Boolean show_score;
  private Boolean show_pathway_info;
  private Boolean show_sample;
  private Boolean show_evidence_level;
  private Boolean show_biomarker_characteristics;
  private Boolean show_knowledge_bases;
  private Map<String, List<String>> repeated_biomarker;

  public KC_ControlElements_Variants(Boolean show_score, Boolean show_pathway_info,
      Boolean show_sample,
      Boolean show_evidence_level, Boolean show_biomarker_characteristics,
      Boolean show_knowledge_bases,
      Map<String, List<String>> repeated_biomarker) {
    this.show_score = show_score;
    this.show_pathway_info = show_pathway_info;
    this.show_sample = show_sample;
    this.show_evidence_level = show_evidence_level;
    this.show_biomarker_characteristics = show_biomarker_characteristics;
    this.show_knowledge_bases = show_knowledge_bases;
    this.repeated_biomarker = repeated_biomarker;
  }

  public Map<String, List<String>> getRepeated_biomarker() {
    return repeated_biomarker;
  }

  public KC_ControlElements_Variants() {
  }

  public void setRepeated_biomarker(Map<String, List<String>> repeated_biomarker) {
    this.repeated_biomarker = repeated_biomarker;
  }


  public Boolean getShow_score() {
    return show_score != null ? show_score : false;
  }

  public void setShow_score(Boolean show_score) {
    this.show_score = show_score;
  }

  public Boolean getShow_pathway_info() {
    return show_pathway_info != null ? show_pathway_info : false;
  }

  public void setShow_pathway_info(Boolean show_pathway_info) {
    this.show_pathway_info = show_pathway_info;
  }

  public Boolean getShow_sample() {
    return show_sample != null ? show_sample : false;
  }

  public void setShow_sample(Boolean show_sample) {
    this.show_sample = show_sample;
  }

  public Boolean getShow_evidence_level() {
    return show_evidence_level != null ? show_evidence_level : false;
  }

  public void setShow_evidence_level(Boolean show_evidence_level) {
    this.show_evidence_level = show_evidence_level;
  }

  public Boolean getShow_biomarker_characteristics() {
    return show_biomarker_characteristics != null ? show_biomarker_characteristics : false;
  }

  public void setShow_biomarker_characteristics(Boolean show_biomarker_characteristics) {
    this.show_biomarker_characteristics = show_biomarker_characteristics;
  }

  public Boolean getShow_knowledge_bases() {
    return show_knowledge_bases != null ? show_knowledge_bases : false;
  }

  public void setShow_knowledge_bases(Boolean show_knowledge_bases) {
    this.show_knowledge_bases = show_knowledge_bases;
  }
}
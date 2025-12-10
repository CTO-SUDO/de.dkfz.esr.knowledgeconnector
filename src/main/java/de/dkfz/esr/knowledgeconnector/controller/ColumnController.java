package de.dkfz.esr.knowledgeconnector.controller;

/*-
 * #%L
 * DIS Knowledge Connector
 * %%
 * Copyright (C) 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * %%
 * SPDX-FileCopyrightText: 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * SPDX-License-Identifier: MIT License
 *
 * For more Details see LICENSE.txt
 * #L%
 */

import java.io.Serializable;

public class ColumnController implements Serializable {

  private boolean selected_biomarker;
  private boolean sample;
  private boolean gene;
  private boolean score;
  private boolean evidence_level;
  private boolean biomarker_variant;
  private boolean knowledge_base;
  private boolean effect;
  private boolean drug;
  private boolean pathway;
  private boolean more_info;

  public ColumnController(boolean sample, boolean score,
      boolean evidence_level, boolean biomarker_variant,
      boolean knowledge_base, boolean effect, boolean drug, boolean pathway) {
    this.selected_biomarker = true;
    this.sample = sample;
    this.gene = true;
    this.score = score;
    this.evidence_level = evidence_level;
    this.biomarker_variant = biomarker_variant;
    this.knowledge_base = knowledge_base;
    this.effect = effect;
    this.drug = drug;
    this.pathway = pathway;
    this.more_info = true;
  }

  public ColumnController() {
    this.selected_biomarker = true;
    this.sample = true;
    this.gene = true;
    this.score = true;
    this.evidence_level = true;
    this.biomarker_variant = true;
    this.knowledge_base = true;
    this.effect = true;
    this.drug = true;
    this.pathway = true;
    this.more_info = true;
  }

  public boolean isSelected_biomarker() {
    return selected_biomarker;
  }

  public void setSelected_biomarker(boolean selected_biomarker) {
    this.selected_biomarker = selected_biomarker;
  }

  public boolean isSample() {
    return sample;
  }

  public void setSample(boolean sample) {
    this.sample = sample;
  }

  public boolean isGene() {
    return gene;
  }

  public void setGene(boolean gene) {
    this.gene = gene;
  }

  public boolean isScore() {
    return score;
  }

  public void setScore(boolean score) {
    this.score = score;
  }

  public boolean isEvidence_level() {
    return evidence_level;
  }

  public void setEvidence_level(boolean evidence_level) {
    this.evidence_level = evidence_level;
  }

  public boolean isBiomarker_variant() {
    return biomarker_variant;
  }

  public void setBiomarker_variant(boolean biomarker_variant) {
    this.biomarker_variant = biomarker_variant;
  }

  public boolean isKnowledge_base() {
    return knowledge_base;
  }

  public void setKnowledge_base(boolean knowledge_base) {
    this.knowledge_base = knowledge_base;
  }

  public boolean isEffect() {
    return effect;
  }

  public void setEffect(boolean effect) {
    this.effect = effect;
  }

  public boolean isDrug() {
    return drug;
  }

  public void setDrug(boolean drug) {
    this.drug = drug;
  }

  public boolean isPathway() {
    return pathway;
  }

  public void setPathway(boolean pathway) {
    this.pathway = pathway;
  }

  public boolean isMore_info() {
    return more_info;
  }

  public void setMore_info(boolean more_info) {
    this.more_info = more_info;
  }
}

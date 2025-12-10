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

import de.dkfz.esr.kc_dto.kc_pool.EvidenceLevel;
import de.dkfz.esr.kc_dto.kdb.WDB_Effect;
import de.dkfz.esr.knowledgeconnector.caller.WDBCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MoreInfoController implements Serializable {

  private final WDBCaller wdbCaller = new WDBCaller();

  //DropDown
  private List<WDB_Effect> simpleEffects;
  private List<EvidenceLevel> evidenceLevelDropDown;
  //AutoComplete
  private List<String> pathways;
  private List<String> fusionPartner;
  private List<String> alterations;
  private List<String> entities;
  private List<String> effectTypes;
  private List<String> biomarkerDescriptionType;
  private String[] effect;
  private String[] title;

  public MoreInfoController() {

  }

  public List<WDB_Effect> getSimpleEffects() {
    if (simpleEffects == null) {
      this.simpleEffects = getSimpleEffectsFromDb();
    }
    return simpleEffects;
  }

  public List<String> getFusionPartner() {
    if (fusionPartner == null) {
      this.fusionPartner = this.wdbCaller.getGenes();
    }
    return fusionPartner;
  }

  public void filterEffects(String effectType) {
    if (getSimpleEffects() != null) {
      if (effectType == null || effectType.equals("")) {
        effect = getSimpleEffects().stream().map(WDB_Effect::getEffect).distinct().sorted()
            .toArray(String[]::new);
      } else {
        effect = getSimpleEffects().stream().filter(a -> a.getType().equals(effectType))
            .map(WDB_Effect::getEffect).sorted().toArray(String[]::new);
      }
    }
  }

  public List<String> complete(List<String> list, String query) {
    String queryLowerCase = query.toLowerCase();
    if (list != null) {
      return list.stream()
          .filter(t -> t.toLowerCase().startsWith(queryLowerCase)).sorted().limit(10)
          .collect(Collectors.toList());
    } else {
      return new ArrayList<>();
    }
  }

  // getter for db data


  public List<WDB_Effect> getSimpleEffectsFromDb() {
    return wdbCaller.getSimpleEffect();
  }

  public List<EvidenceLevel> getSimpleEvidenceLevelFromDb() {
    List<EvidenceLevel> selFromDB = this.wdbCaller.getSimpleEvidenceLevel();
    return new ArrayList<>(selFromDB != null ? selFromDB.stream()
        .filter(a -> a.getSource().equals(
            ServerConfig.get().getKnowledgeconnector().getBase().getProjects().get(0)))
        .collect(Collectors.toList()) : new ArrayList<>());
  }

  private List<String> getEffectTypeFromDb() {
    if (getSimpleEffects() != null) {
      return getSimpleEffects().stream().map(WDB_Effect::getType).distinct()
          .filter(type -> !type.isEmpty())
          .collect(Collectors.toList());
    } else {
      return new ArrayList<>();
    }
  }

  public List<String> getPathways() {
    if (pathways == null) {
      this.pathways = this.wdbCaller.getPathways();
    }
    return pathways;
  }

  public void setPathways(List<String> pathways) {
    this.pathways = pathways;
  }

  public List<String> getAlterations() {
    if (alterations == null) {
      this.alterations = wdbCaller.getAlterations();
    }
    return alterations;
  }

  public void setAlterations(List<String> alterations) {
    this.alterations = alterations;
  }

  public List<String> getEntities() {
    if (entities == null) {
      this.entities = this.wdbCaller.getDrugInformationEntities();
    }
    return entities;
  }

  public void setEntities(List<String> entities) {
    this.entities = entities;
  }

  public List<EvidenceLevel> getEvidenceLevelDropDown() {
    if (evidenceLevelDropDown == null || evidenceLevelDropDown.size() == 0) {
      setEvidenceLevelDropDown(getSimpleEvidenceLevelFromDb());
      return this.evidenceLevelDropDown;
    } else {
      return this.evidenceLevelDropDown;
    }
  }

  public List<String> getEvidenceLevelDropDownStrings() {
    return getEvidenceLevelDropDown().stream().map(EvidenceLevel::getEvidence_level)
        .collect(Collectors.toList());
  }

  public void setEvidenceLevelDropDown(List<EvidenceLevel> evidenceLevelDropDown) {
    this.evidenceLevelDropDown = evidenceLevelDropDown;
  }

  public String[] getEffect() {
    if (effect == null) {
      this.effect = this.wdbCaller.getBeaEffects().toArray(new String[0]);
    }
    return effect;
  }

  public void setEffect(String[] effect) {
    this.effect = effect;
  }

  private String[] getTitleFromDb() {
    return wdbCaller.getReferenceTitle().toArray(new String[0]);
  }

  public String[] getTitle() {
    if (title == null) {
      this.title = getTitleFromDb();
    }
    return title;
  }

  public void setTitle(String[] title) {
    this.title = title;
  }

  public List<String> getEffectTypes() {
    if (effectTypes == null) {
      this.effectTypes = getEffectTypeFromDb();
    }
    return effectTypes;
  }

  public void setEffectTypes(List<String> effectTypes) {
    this.effectTypes = effectTypes;
  }

  public List<String> getBiomarkerDescriptionType() {
    if (biomarkerDescriptionType == null) {
      this.biomarkerDescriptionType = this.wdbCaller.getBiomarkerDescriptionType();
    }
    return biomarkerDescriptionType;
  }

  public void setBiomarkerDescriptionType(List<String> biomarkerDescriptionType) {
    this.biomarkerDescriptionType = biomarkerDescriptionType;
  }
}

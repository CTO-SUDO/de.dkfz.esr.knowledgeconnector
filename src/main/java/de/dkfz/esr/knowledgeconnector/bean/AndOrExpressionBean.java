package de.dkfz.esr.knowledgeconnector.bean;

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

import de.dkfz.esr.kc_dto.enums.AndOrEnum;
import de.dkfz.esr.kc_dto.enums.DrugTypeEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugTuple;
import de.dkfz.esr.kc_dto.kdb.WDB_Drug;
import de.dkfz.esr.knowledgeconnector.caller.BoCKBaseCaller;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.utility.DrugTupleComparator;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@ViewScoped
public class AndOrExpressionBean implements Serializable {

  private static final Logger logger = LoggerFactory.getLogger(AndOrExpressionBean.class);

  private static final long serialVersionUID = 15L;

  public AndOrEnum[] getAndOrEnums() {
    return AndOrEnum.values();
  }

  @PostConstruct
  public void init() {
  }

  private List<DrugTuple> getDrugsFromAPI() {
    BoCKBaseCaller boCKBaseCaller = new BoCKBaseCaller();
    return boCKBaseCaller.getDrugclassDrugs();
  }

  private List<DrugTuple> getDrugsFromFile() throws IOException {
    List<DrugTuple> drugclassesWithDrugs = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
        ServerConfig.get().getKnowledgeconnector().getLinks().getDrugs().getFile().getUrl()
            .openStream()))) {
      String line;
      while ((line = reader.readLine()) != null) {
        String[] map = line.split(":");
        drugclassesWithDrugs.add(new DrugTuple(new WDB_Drug(DrugTypeEnum.DRUG_CLASS, map[0]),
            new WDB_Drug(DrugTypeEnum.DRUG, map[1])));
      }
    }
    return drugclassesWithDrugs;
  }

  public List<DrugTuple> getAllDrugsAndDrugclasses() {
    List<DrugTuple> drugclassesWithDrugs = new ArrayList<>();
    try {
      if (ServerConfig.get().getKnowledgeconnector().getLinks().getDrugs().getApi()
          != null) {
        drugclassesWithDrugs = getDrugsFromAPI();
      } else if (ServerConfig.get().getKnowledgeconnector().getLinks().getDrugs().getFile()
          != null) {
        drugclassesWithDrugs = getDrugsFromFile();
      }
    } catch (Exception e) {
      logger.error("Error in receiving drug/drugclass mappings.", e);
    }
    return drugclassesWithDrugs;
  }

  public List<DrugTuple> completeDrugclassDrug(String text) {
    return getAllDrugsAndDrugclasses().stream().distinct().parallel()
        .filter(t ->
            (t.getX() != null && t.getX().getDrug() != null && t.getX().getDrug().toLowerCase()
                .startsWith(text.toLowerCase())
                ||
            (t.getY() != null && t.getY().getDrug() != null && t.getY().getDrug().toLowerCase()
                .startsWith(text.toLowerCase()))
            )
        ).sorted(new DrugTupleComparator()).limit(10)
        .collect(Collectors.toList());
  }

  public String createDrugclassDrugDisplayName(DrugTuple input) {
    if (input == null) {
      return null;
    } else {
      if ((input.getX() == null || input.getX().getDrug() == null || input.getX().getDrug()
          .isEmpty()) && (input.getY() == null
          || input.getY().getDrug().isEmpty())) {
        return null;
      } else if ((input.getX() != null && input.getX().getDrug() != null && !input.getX().getDrug()
          .isEmpty()) && (
          input.getY() == null || input.getY().getDrug().isEmpty())) {
        return input.getX().getDrug() + ":";
      } else if ((input.getX() == null || input.getX().getDrug() == null || input.getX().getDrug()
          .isEmpty()) && (input.getY() != null
          && input.getY().getDrug() != null && !input.getY().getDrug().isEmpty())) {
        return ":" + input.getY().getDrug();
      } else {
        return input.getX().getDrug() + ":" + input.getY().getDrug();
      }
    }
  }

  public String getGroupByClass(DrugTuple input) {
    if (input != null) {
      if (input.getX() == null && input.getY() == null) {
        return "";
      } else if (input.getX() == null || input.getX().getDrug().isEmpty()) {
        return "Drugs";
      } else {
        return input.getX().getDrug();
      }
    } else {
      return null;
    }
  }
}

package de.dkfz.esr.knowledgeconnector.model;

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


import de.dkfz.esr.kc_dto.enums.DrugTypeEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugTuple;
import de.dkfz.esr.kc_dto.kdb.WDB_Drug;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Drugclass_drug {

  private static final Logger logger = LoggerFactory.getLogger(Drugclass_drug.class);
  private List<WDB_Drug> drugs;
  private List<WDB_Drug> drugclasses;
  private List<DrugTuple> drugclassesWithDrugs;

  private Drugclass_drug() {
    drugclassesWithDrugs = new ArrayList<>();
    drugs = new ArrayList<>();
    drugclasses = new ArrayList<>();
    File mappingfile = null;
    try {
      mappingfile = new File(
          getClass().getClassLoader().getResource("file/drugclass_drug.csv").toURI()
      );
    } catch (URISyntaxException e) {
      logger.error("Cannot read drugclass_drug.csv", e);
    }
    File drugfile = null;
    try {
      drugfile = new File(
          getClass().getClassLoader().getResource("file/drug.csv").toURI()
      );
    } catch (URISyntaxException e) {
      logger.error("Cannot read drug.csv", e);
    }
    File drugclassfile = null;
    try {
      drugclassfile = new File(
          getClass().getClassLoader().getResource("file/drugclass.csv").toURI()
      );
    } catch (URISyntaxException e) {
      logger.error("Cannot read drug.csv", e);
    }
    try (BufferedReader br = new BufferedReader(new FileReader(drugfile.getAbsolutePath()))) {
      List<String> drugsFromFile = new ArrayList<>();
      String line;
      while ((line = br.readLine()) != null) {
        drugsFromFile.add(line);
      }
      for (String drug : drugsFromFile) {
        drugs.add(new WDB_Drug(DrugTypeEnum.DRUG, drug));
      }
    } catch (IOException e) {
      logger.error("Error while reading drugclass_drug csv file.", e);
    }
    try (BufferedReader br = new BufferedReader(new FileReader(drugclassfile.getAbsolutePath()))) {
      List<String> drugclassesFromFile = new ArrayList<>();
      String line;
      while ((line = br.readLine()) != null) {
        drugclassesFromFile.add(line);
      }
      for (String drugclass : drugclassesFromFile) {
        drugclasses.add(new WDB_Drug(DrugTypeEnum.DRUG_CLASS, drugclass));
      }
    } catch (IOException e) {
      logger.error("Error while reading drugclass_drug csv file.", e);
    }
    try (BufferedReader br = new BufferedReader(new FileReader(mappingfile.getAbsolutePath()))) {
      List<String> mappings = new ArrayList<>();
      String line;
      while ((line = br.readLine()) != null) {
        mappings.add(line);
      }
      for (String mapping : mappings) {
        String[] map = mapping.split(":");
        drugclassesWithDrugs.add(new DrugTuple(new WDB_Drug(DrugTypeEnum.DRUG_CLASS, map[0]),
            new WDB_Drug(DrugTypeEnum.DRUG, map[1])));
      }
      for (WDB_Drug d : drugs) {
        drugclassesWithDrugs.add(new DrugTuple(new WDB_Drug(DrugTypeEnum.DRUG_CLASS, ""), d));
      }
      for (WDB_Drug d : drugclasses) {
        drugclassesWithDrugs.add(new DrugTuple(d, new WDB_Drug(DrugTypeEnum.DRUG, "")));
      }
    } catch (IOException e) {
      logger.error("Error while reading drugclass_drug csv file.", e);
    }


  }

  /**
   * Get instance of class (singleton)
   */
  public static Drugclass_drug get() {
    return BillPughSingleton.INSTANCE;
  }

  private static class BillPughSingleton {

    private static final Drugclass_drug INSTANCE = new Drugclass_drug();
  }

  public List<WDB_Drug> getDrugs() {
    return drugs;
  }

  public void setDrugs(
      List<WDB_Drug> drugs) {
    this.drugs = drugs;
  }

  public List<WDB_Drug> getDrugclasses() {
    return drugclasses;
  }

  public void setDrugclasses(
      List<WDB_Drug> drugclasses) {
    this.drugclasses = drugclasses;
  }

  public List<DrugTuple> getDrugclassesWithDrugs() {
    return drugclassesWithDrugs;
  }

  public void setDrugclassesWithDrugs(List<DrugTuple> drugclassesWithDrugs) {
    this.drugclassesWithDrugs = drugclassesWithDrugs;
  }

}

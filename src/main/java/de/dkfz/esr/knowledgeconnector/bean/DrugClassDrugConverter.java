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

import de.dkfz.esr.kc_dto.enums.DrugTypeEnum;
import de.dkfz.esr.kc_dto.expressionbuilder.DrugTuple;
import de.dkfz.esr.kc_dto.kdb.WDB_Drug;
import java.io.Serializable;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;
import javax.inject.Named;

@Named
@SessionScoped
@FacesConverter(value = "drugClassDrugConverter", managed = true)
public class DrugClassDrugConverter implements Converter<DrugTuple>, Serializable {

  private static final long serialVersionUID = 12L;

  @Override
  public DrugTuple getAsObject(FacesContext fc, UIComponent uic, String value) {
    if (value != null && value.trim().length() > 0) {
      try {
        String[] druganddrugclass = value.split(":");
        WDB_Drug drugclass;
        WDB_Drug drug;
        if (druganddrugclass.length == 2) {
          drugclass = new WDB_Drug(DrugTypeEnum.DRUG_CLASS, druganddrugclass[0]);
          drug = new WDB_Drug(DrugTypeEnum.DRUG, druganddrugclass[1]);
        } else if (druganddrugclass.length == 1) {
          drugclass = new WDB_Drug(DrugTypeEnum.DRUG_CLASS, druganddrugclass[0]);
          drug = new WDB_Drug(DrugTypeEnum.DRUG, "");
        } else {
          return null;
        }
        return new DrugTuple(drugclass, drug);
      } catch (NumberFormatException e) {
        throw new ConverterException(
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Conversion Error",
                "Not a valid drugclass and drug."));
      }
    } else {
      return null;
    }
  }

  @Override
  public String getAsString(FacesContext fc, UIComponent uic, DrugTuple object) {
    if (object != null) {
      if ((object.getX() == null || object.getX().getDrug().isEmpty()) && (object.getY() == null
          || object.getY().getDrug().isEmpty())) {
        return null;
      } else if ((object.getX() != null && !object.getX().getDrug().isEmpty()) && (
          object.getY() == null || object.getY().getDrug().isEmpty())) {
        return object.getX().getDrug() + ":";
      } else if ((object.getX() == null || object.getX().getDrug().isEmpty()) && (
          object.getY() != null && !object.getY().getDrug().isEmpty())) {
        return ":" + object.getY().getDrug();
      } else {
        return object.getX().getDrug() + ":" + object.getY().getDrug();
      }
    } else {
      return null;
    }
  }
}

package de.dkfz.esr.knowledgeconnector.utility;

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

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.dkfz.esr.json_library.GsonHelper;
import de.dkfz.esr.kc_dto.kc_pool.EvidenceLevel;
import java.io.Serializable;
import java.lang.reflect.Type;
import javax.enterprise.context.SessionScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@SessionScoped
@FacesConverter(value = "simpleEvidenceLevelConverter", managed = true)
public class SimpleEvidenceLevelConverter implements Converter<EvidenceLevel>, Serializable {

  private static final long serialVersionUID = 12L;

  @Override
  public EvidenceLevel getAsObject(FacesContext fc, UIComponent uic, String value) {
    if (value == null || value.equalsIgnoreCase("Select an evidence level...")) {
      return null;
    } else {
      Gson gson = GsonHelper.get().getNewGson();
      Type type = new TypeToken<EvidenceLevel>() {
      }.getType();
      return gson.fromJson(value, type);
    }
  }

  @Override
  public String getAsString(FacesContext fc, UIComponent uic, EvidenceLevel object) {
    if (object == null) {
      return null;
    }
    return object.toJSON();
  }
}

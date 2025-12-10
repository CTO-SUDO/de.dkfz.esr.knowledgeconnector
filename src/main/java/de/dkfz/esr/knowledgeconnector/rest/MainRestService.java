package de.dkfz.esr.knowledgeconnector.rest;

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

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.UriInfo;

@Path(MainRestService.webContextPath)
public class MainRestService {

  static final String webContextPath = "";
  @Context
  UriInfo uriInfo;

  /**
   * This method return a JSON object with just the version number of the inherenting worker.
   *
   * @return Map which is normally interpreted as simple JSON.
   */
  @Path("/version")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public Map<String, String> versionJSON() {
    return getVersionJson();
  }

   public Map<String, String> getVersionJson() {
     Map<String, String> versionMap = new HashMap<>();
     versionMap.put("KC_Version", getKCWorkerVersion());
     versionMap.put("KC_DTO_Version", getDTOVersion());
     versionMap.put("Transmission_Library_Version", getTransmissionLibraryVersion());
     return versionMap;
   }

  public String getKCWorkerVersion() {
    try {
      Properties properties = new Properties();
      properties.load(this.getClass().getClassLoader().getResourceAsStream("project.properties"));
      return properties.getProperty("project.version");
    } catch (Exception e) {
      return "";
    }
  }

  public String getDTOVersion() {
    try {
      Properties properties = new Properties();
      properties.load(this.getClass().getClassLoader().getResourceAsStream("project.properties"));
      return properties.getProperty("kc_dto.version");
    } catch (Exception e) {
      return "";
    }
  }

  public String getTransmissionLibraryVersion() {
    try {
      Properties properties = new Properties();
      properties.load(this.getClass().getClassLoader().getResourceAsStream("project.properties"));
      return properties.getProperty("transmissionlibrary.version");
    } catch (Exception e) {
      return "";
    }
  }
}



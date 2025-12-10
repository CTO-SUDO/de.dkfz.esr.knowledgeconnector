package de.dkfz.esr.knowledgeconnector.configUtil;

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

import de.dkfz.esr.knowledgeconnector.config.Knowledgeconnector;
import de.dkfz.esr.transmissionlibrary.utility.JSON_Reader;
import de.dkfz.esr.transmissionlibrary.utility.OS_Identifier;
import java.io.IOException;
import java.nio.file.FileSystems;

public class ServerConfig {


  private static final String FILE_SERVERCONFIG = "config.json";

  private static final ServerConfig instance = new ServerConfig();
  private String fallback;
  private Knowledgeconnector knowledgeconnector = new Knowledgeconnector();
  private String projectName;

  public static ServerConfig get() {
    return instance;
  }

  public static void initialize(String projectName, String projectFolder) throws IOException {
    instance.projectName = projectName;
    instance.fallback =
        OS_Identifier.get().getDefaultFilePath() + FileSystems.getDefault().getSeparator()
            + projectFolder
            + FileSystems.getDefault().getSeparator();

    instance.knowledgeconnector = JSON_Reader.get().readJson(FILE_SERVERCONFIG,
        Knowledgeconnector.class,
        instance.projectName, instance.fallback);
  }

  public Knowledgeconnector getKnowledgeconnector() {
    return knowledgeconnector;
  }

  public void setKnowledgeconnector(
      Knowledgeconnector knowledgeconnector) {
    this.knowledgeconnector = knowledgeconnector;
  }
}

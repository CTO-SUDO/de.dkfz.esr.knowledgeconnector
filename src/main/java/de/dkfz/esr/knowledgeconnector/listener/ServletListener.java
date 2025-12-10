package de.dkfz.esr.knowledgeconnector.listener;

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

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.transmissionlibrary.utility.OS_Identifier;
import java.io.File;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.Properties;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.Configurator;
import org.keycloak.authorization.client.AuthzClient;
import org.keycloak.authorization.client.Configuration;
import org.keycloak.util.JsonSerialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initializes the application:
 * <p>
 * * loads the driver * loads all config files.
 *
 * @see ServletContextListener
 */
@WebListener
public class ServletListener implements ServletContextListener {

  private final Logger logger = LoggerFactory.getLogger(ServletListener.class);

  /**
   * Context initialized.
   *
   * @param event the event
   * @see ServletContextListener#contextInitialized(ServletContextEvent)
   */
  @Override
  public void contextInitialized(ServletContextEvent event) {
    try {
      InputStream inputStream = getClass().getClassLoader()
          .getResourceAsStream("project.properties");
      Properties properties = new Properties();
      properties.load(inputStream);

      Configurator.initialize(null,
          OS_Identifier.get().getDefaultFilePath() + properties.getProperty("config.file")
              + FileSystems.getDefault().getSeparator() + "kc_log4j2.xml");
      Configurator.setRootLevel(Level.DEBUG);
      ObjectMapper mapper = new ObjectMapper();
      mapper.findAndRegisterModules();
      mapper.setSerializationInclusion(Include.NON_NULL);
      ServerConfig.initialize(properties.getProperty("project.name"),
          properties.getProperty("config.file"));

      if (ServerConfig.get().getKnowledgeconnector().getBase().getKeycloak()) {
        File keycloakJsonFile = new File(
            OS_Identifier.get().getDefaultFilePath() + properties.getProperty("config.file")
                + FileSystems.getDefault().getSeparator() + "keycloak.json");
        InputStream is = Files.newInputStream(keycloakJsonFile.toPath());
        Configuration cfg = JsonSerialization.readValue(is, Configuration.class);
        AuthzClient authzClient = AuthzClient.create(cfg);
        event.getServletContext().setAttribute("authz-client", authzClient);
      }
    } catch (Exception e) {
      logger.error("Exception in Knowledge Connector initialization with servlet.", e);
    }
  }

  @Override
  public void contextDestroyed(ServletContextEvent sce) {
    Enumeration<Driver> drivers = DriverManager.getDrivers();
    try {
      while (drivers.hasMoreElements()) {
        Driver driver = drivers.nextElement();
        if (driver != null) {
          DriverManager.deregisterDriver(driver);
          logger.info("Unregistering driver {}", driver);
        }
      }
    } catch (SQLException e) {
      logger.error("SQLException in ServletListener", e);
    }
  }
}

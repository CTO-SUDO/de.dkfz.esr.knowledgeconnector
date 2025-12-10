package de.dkfz.esr.knowledgeconnector.caller;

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
import de.dkfz.esr.json_library.GsonHelper;
import de.dkfz.esr.knowledgeconnector.config.Knowledgeconnector;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.transmissionlibrary.config.Proxy;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.apache.http.client.utils.URIBuilder;
import org.glassfish.jersey.apache.connector.ApacheConnectorProvider;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import org.glassfish.jersey.client.RequestEntityProcessing;
import org.glassfish.jersey.jackson.internal.jackson.jaxrs.json.JacksonJsonProvider;

public abstract class ACaller {

  protected final Knowledgeconnector kcConfig = ServerConfig.get().getKnowledgeconnector();
  protected final Gson gson = GsonHelper.get().getNewGson();

  protected ClientConfig getClientConfigWithProxy(Proxy proxy)
      throws IOException, URISyntaxException {
    if (proxy == null || proxy.getHttps() == null || proxy.getHttps().getUrl() == null
        || proxy.getHttps().getUrl().getHost() == null || proxy.getHttps().getUrl().getHost()
        .isEmpty()) {
      ClientConfig config = new ClientConfig();
      config.property(ClientProperties.REQUEST_ENTITY_PROCESSING, RequestEntityProcessing.BUFFERED);
      config.register(JacksonJsonProvider.class);
      return config;
    } else {
      return getClientConfigWithProxy(proxy.getHttps().getUrl().getHost(),
          proxy.getHttps().getUrl().getPort(), proxy.getHttps().getUsername(),
          proxy.getHttps().getPassword());
    }
  }

  protected ClientConfig getClientConfigWithProxy(String proxyHost, Integer proxyPort,
      String username,
      String password) throws IOException, URISyntaxException {
    ClientConfig config = new ClientConfig();
    config.connectorProvider(new ApacheConnectorProvider());
    config.register(JacksonJsonProvider.class);
    config.property(ClientProperties.REQUEST_ENTITY_PROCESSING, RequestEntityProcessing.BUFFERED);

    URIBuilder builder = new URIBuilder();
    builder.setScheme("http");
    builder.setHost(proxyHost);
    builder.setPort(proxyPort);
    URL url = builder.build().toURL();
    config.property(ClientProperties.PROXY_URI, url.toURI());
    if (username != null && !username.isEmpty()) {
      config.property(ClientProperties.PROXY_USERNAME, username);
    }
    if (password != null && !password.isEmpty()) {
      config.property(ClientProperties.PROXY_PASSWORD, password);
    }
    return config;
  }

  protected WebTarget getWebTarget(String path, Proxy proxy) throws ESRException {
    try {
      Client client;
      if (proxy == null || (proxy.getNoProxyHosts() != null && proxy.getNoProxyHosts().stream()
          .anyMatch(a -> path.toLowerCase().contains(a.toLowerCase())))) {
        client = ClientBuilder.newClient(getClientConfigWithProxy(null));
      } else {
        client = ClientBuilder.newClient(getClientConfigWithProxy(proxy));
      }
      return client.target(path.replace(" ", "%20"));
    } catch (Exception e) {
      throw new ESRException("Can not build connection.");
    }
  }

  protected Response getResponseGET(String path, Proxy proxy) throws Exception {
    WebTarget target;
    try {
      target = getWebTarget(path, proxy);
    } catch (Exception e) {
      throw new ESRException("Error initializing web target.", e);
    }

    Invocation.Builder invocationBuilder
        = target.request(MediaType.APPLICATION_JSON);
    return invocationBuilder.get();
  }

  protected Response getResponsePOST(String json, String path, Proxy proxy) throws Exception {
    WebTarget target;
    try {
      target = getWebTarget(path, proxy);
    } catch (Exception e) {
      throw new ESRException("Error initializing web target.", e);
    }

    Invocation.Builder invocationBuilder
        = target.request(MediaType.APPLICATION_JSON);
    return invocationBuilder.post(Entity.json(json));
  }
}

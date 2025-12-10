package de.dkfz.esr.knowledgeconnector.filter;

/*-
 * #%L
 * Knowledge Connector
 * %%
 * Copyright (C) 2022 - 2023 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * %%
 * SPDX-FileCopyrightText: 2022 Deutsches Krebsforschungszentrum and other contributors, https://www.dkfz.de/
 * SPDX-License-Identifier: MIT License
 *
 * For more Details see LICENSE.txt
 * #L%
 */

import de.dkfz.esr.knowledgeconnector.config.KC_Link;
import de.dkfz.esr.knowledgeconnector.config.KC_Links;
import de.dkfz.esr.knowledgeconnector.config.KC_Logo;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

public class CorsFilter implements Filter {

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {

  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    List<String> allowedOrigins = new ArrayList<>();
    KC_Links links = ServerConfig.get().getKnowledgeconnector().getLinks();
    if (links.getPoolWorker() != null) {
      allowedOrigins.add(links.getPoolWorker().getUrl().getHost());
    }
    if (links.getDumpWorker() != null) {
      allowedOrigins.add(links.getDumpWorker().getUrl().getHost());
    }
    if (links.getKdbWorker() != null) {
      allowedOrigins.add(links.getKdbWorker().getUrl().getHost());
    }
    if (links.getKdbWorker() != null) {
      allowedOrigins.add(links.getKdbWorker().getUrl().getHost());
    }
    if (links.getRserver() != null) {
      allowedOrigins.add(links.getRserver().getUrl().getHost());
    }
    if (links.getMtb_reports() != null) {
      allowedOrigins.add(links.getMtb_reports().getUrl().getHost());
    }
    if (links.getMtb_report_js() != null) {
      allowedOrigins.add(links.getMtb_report_js().getUrl().getHost());
    }
    if (links.getMtb_info() != null) {
      allowedOrigins.add(links.getMtb_info().getUrl().getHost());
    }
    if (links.getLogos_index() != null) {
      for (KC_Link logo : links.getLogos_index()) {
        allowedOrigins.add(logo.getUrl().getHost());
      }
    }
    if (links.getLogos_pages() != null) {
      for (KC_Logo logo : links.getLogos_pages()) {
        if (logo.getLogo() != null) {
          allowedOrigins.add(logo.getLogo().getUrl().getHost());
        }
        if (logo.getLink() != null) {
          allowedOrigins.add(logo.getLink().getUrl().getHost());
        }
      }
      if (links.getDrugs() != null && links.getDrugs().getApi() != null) {
        allowedOrigins.add(links.getDrugs().getApi().getUrl().getHost());
      }

      for (String origin : allowedOrigins) {
        httpResponse.setHeader("Access-Control-Allow-Origin", origin.trim());
      }

      httpResponse.setHeader("Access-Control-Allow-Methods", "GET");
      httpResponse.setHeader("Access-Control-Allow-Headers", "Origin, Content-Type, Accept");

      chain.doFilter(request, response);
    }
  }

  @Override
  public void destroy() {

  }
}


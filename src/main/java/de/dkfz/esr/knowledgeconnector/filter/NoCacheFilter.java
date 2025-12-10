package de.dkfz.esr.knowledgeconnector.filter;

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

import java.io.IOException;
import javax.faces.application.ResourceHandler;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter(filterName = "NoCacheFilter")
public class NoCacheFilter implements Filter {

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
  }

  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest request = (HttpServletRequest) req;
    HttpServletResponse response = (HttpServletResponse) res;

    // Skip JSF resources (CSS/JS/Images/etc)
    if (!request.getRequestURI()
        .startsWith(request.getContextPath() + ResourceHandler.RESOURCE_IDENTIFIER)) {
      // HTTP 1.1
      response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
      // HTTP 1.0
      response.setHeader("Pragma", "no-cache");
      // Proxies
      response.setDateHeader("Expires", 0);
    }

    chain.doFilter(req, res);
  }

  @Override
  public void destroy() {
  }
}

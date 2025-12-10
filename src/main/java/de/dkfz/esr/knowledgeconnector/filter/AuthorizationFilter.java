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

import de.dkfz.esr.knowledgeconnector.bean.UserBean;
import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Don't let the unauthorized user get the web pages in /user/*
 */
@WebFilter(filterName = "AuthorizationFilter")
public class AuthorizationFilter implements Filter {

  private static final String home = "/index.xhtml";
  private static final String noAccess = "/unprotected/noAccess.xhtml";
  @Inject
  private UserBean userBean;

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response,
      FilterChain chain) throws IOException, ServletException {
    if (!(request instanceof HttpServletRequest)) {
      return;
    }
    String path = ((HttpServletRequest) request).getRequestURI();
    if (path.contains("/unprotected/") || path.contains("/api/") || path.contains("/resources/css/")
        || path.contains("/javax.faces.resource/images/")) {
      chain.doFilter(request, response); // Just continue chain.
    } else {
      HttpSession session = ((HttpServletRequest) request).getSession(false);

      if (session == null) {
        redirect((HttpServletResponse) response, (HttpServletRequest) request, home);
        return;
      }
      session.setMaxInactiveInterval(60 * 120);
      if (userBean == null || !userBean.isValidLogin()) {
        if (response instanceof HttpServletResponse) {
          redirect((HttpServletResponse) response, (HttpServletRequest) request, noAccess);
        }
      } else if (userBean.hasAccess()) {
        chain.doFilter(request, response);
      } else {
        if (response instanceof HttpServletResponse) {
          redirect((HttpServletResponse) response, (HttpServletRequest) request, noAccess);
        }
      }
    }
  }

  @Override
  public void destroy() {

  }

  private void redirect(HttpServletResponse response, HttpServletRequest request, String target)
      throws IOException {
    response.sendRedirect(request.getContextPath() + target);
  }

  public UserBean getUserBean() {
    return userBean;
  }

  public void setUserBean(UserBean userBean) {
    this.userBean = userBean;
  }
}

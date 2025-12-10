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
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import org.keycloak.adapters.RefreshableKeycloakSecurityContext;
import org.keycloak.representations.AccessToken;
import org.keycloak.representations.AccessToken.Access;


/**
 * This web filter handles the code from the central authentication server.
 */
@WebFilter(filterName = "OAuth2Filter")
public class OAuth2Filter implements Filter {

  @Inject
  UserBean userBean;

  @Override
  public void init(FilterConfig filterConfig) throws ServletException {
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    if (!userBean.isValidLogin()) {
      if (ServerConfig.get().getKnowledgeconnector().getBase().getKeycloak()) {
        RefreshableKeycloakSecurityContext context = (RefreshableKeycloakSecurityContext) request.getAttribute(
            "org.keycloak.KeycloakSecurityContext");
        // if the keycloak-security-context is null, this means, that this page is not supposed to be protected by
        // keycloak, i.e. due to a skip-pattern
        if (context == null) {
          chain.doFilter(request, response);
          return;
        }
        AccessToken token = context.getToken();
        userBean.setUsername(token.getGivenName() + " " + token.getFamilyName());
        Map<String, Object> claims = token.getOtherClaims();
        if (claims.get("groups") != null) {
          List<String> usergroups = (List<String>) claims.get("groups");
          userBean.setGroups(usergroups);
        }
        Access access = token.getRealmAccess();
        userBean.setRealmRoles(access.getRoles());
      } else {
        userBean.setUsername("Demo");
        List<String> usergroups = new ArrayList<>();
        usergroups.add("Demo");
        userBean.setGroups(usergroups);
        userBean.setRealmRoles(null);
      }
    }
    chain.doFilter(request, response);
  }

  @Override
  public void destroy() {
  }

}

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

import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Set;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import org.keycloak.adapters.AdapterDeploymentContext;
import org.keycloak.adapters.KeycloakDeployment;
import org.keycloak.adapters.RefreshableKeycloakSecurityContext;

@Named
@SessionScoped
public class UserBean implements Serializable {

  private static final long serialVersionUID = 1L;

  private String username;
  private List<String> groups;
  private Set<String> realmRoles;

  public void logout() throws IOException {
    FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
    HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
        .getExternalContext()
        .getRequest();

    RefreshableKeycloakSecurityContext keycloakContext
        = (RefreshableKeycloakSecurityContext) request
        .getAttribute("org.keycloak.KeycloakSecurityContext");

    ServletContext servletContext = (ServletContext) FacesContext
        .getCurrentInstance().getExternalContext().getContext();

    AdapterDeploymentContext deploymentContext = (AdapterDeploymentContext) servletContext
        .getAttribute(AdapterDeploymentContext.class.getName());
    KeycloakDeployment deployment = deploymentContext.resolveDeployment(null);

    keycloakContext.logout(deployment);
    ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
    ec.redirect("/kc?faces-redirect=true");
  }

  public Set<String> getRealmRoles() {
    return realmRoles;
  }

  public void setRealmRoles(Set<String> realmRoles) {
    this.realmRoles = realmRoles;
  }

  public List<String> getGroups() {
    return groups;
  }

  public void setGroups(List<String> groups) {
    this.groups = groups;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public Boolean isValidLogin() {
    return username != null;
  }

  public boolean isKeycloak() {
    return ServerConfig.get().getKnowledgeconnector().getBase().getKeycloak() != null
        ? ServerConfig.get().getKnowledgeconnector().getBase().getKeycloak() : false;
  }

  public boolean hasAccess() {
    if (getGroups() == null || getGroups().isEmpty()) {
      return false;
    }
    return getGroups().stream().anyMatch(
        a -> ServerConfig.get().getKnowledgeconnector().getUser_groups().getDeveloper().equals(a) ||
            ServerConfig.get().getKnowledgeconnector().getUser_groups().getBioinf().equals(a)
            ||
            ServerConfig.get().getKnowledgeconnector().getUser_groups().getMedic().equals(a) ||
            ServerConfig.get().getKnowledgeconnector().getUser_groups().getProject_management()
                .equals(a) || a.equals("Demo")
    );
  }
}

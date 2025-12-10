package de.dkfz.esr.knowledgeconnector.model;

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

import de.dkfz.esr.kc_dto.kc_pool.GeneSummary;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;

public class LazyGeneSummary extends LazyDataModel<GeneSummary> {

  private static final long serialVersionUID = 1L;
  private List<GeneSummary> datasource;

  public LazyGeneSummary(List<GeneSummary> datasource) {
    this.datasource = datasource;
  }

  @Override
  public GeneSummary getRowData(String rowKey) {
    for (GeneSummary geneSummary : datasource) {
      if (geneSummary.getGene().equals(rowKey)) {
        return geneSummary;
      }
    }
    return null;
  }

  @Override
  public String getRowKey(GeneSummary geneSummary) {
    return geneSummary.getGene();
  }

  @Override
  public int count(Map<String, FilterMeta> filterBy) {
    return datasource.size();
  }

  @Override
  public List<GeneSummary> load(int offset, int pageSize, Map<String, SortMeta> sortBy,
      Map<String, FilterMeta> filterBy) {
    return datasource.stream()
        .skip(offset)
        .limit(pageSize)
        .collect(Collectors.toList());
  }
}

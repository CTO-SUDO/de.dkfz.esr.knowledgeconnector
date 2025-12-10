package de.dkfz.esr.knowledgeconnector.bean;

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

import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.Float_Range;
import de.dkfz.esr.kc_dto.kc_pool.GeneSummary;
import de.dkfz.esr.kc_dto.kc_pool.Integer_Range;
import de.dkfz.esr.kc_dto.kc_pool.Position;
import de.dkfz.esr.knowledgeconnector.caller.BoCKBaseCaller;
import de.dkfz.esr.knowledgeconnector.config.KC_DefaultFilter;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import org.apache.commons.lang3.StringUtils;

@Named
@SessionScoped
public class FilterBean implements Serializable {

  private Map<String, Object> filterValues;
  private Map<String, String> filterDescriptions;
  private Map<String, String> filterNames;

  private KC_DefaultFilter default_filter = ServerConfig.get().getKnowledgeconnector()
      .getControl_elements().getDefault_filter();
  private Set<String> mbmConditions;
  private Set<String> mbmFilter;
  private Map<String, Object> defaultValues;
  private final String common_color = "#ffffff";
  private final String important_type_color = "#ffe5e5";
  private final String bock_color = "#fff2e5";
  private final String rna_color = "#ffffe5";
  private final String fusion_color = "#f2ffe5";
  private final String cnv_color = "#e5ffe5";
  private final String sv_color = "#e5fff2";
  private final String somatic_germline_color = "#e5ffff";

  private Map<String, List<String>> dropdownValues;

  public Set<String> getMbmFilter() {
    return mbmFilter;
  }

  public void setMbmFilter(Set<String> mbmFilter) {
    this.mbmFilter = mbmFilter;
  }

  public KC_DefaultFilter getDefault_filter() {
    return default_filter;
  }

  public void setDefault_filter(KC_DefaultFilter default_filter) {
    this.default_filter = default_filter;
  }

  public Map<String, String> getFilterNames() {
    return filterNames;
  }

  public void setFilterNames(Map<String, String> filterNames) {
    this.filterNames = filterNames;
  }

  public Set<String> getMbmConditions() {
    return mbmConditions;
  }

  public void setMbmConditions(Set<String> mbmConditions) {
    this.mbmConditions = mbmConditions;
  }

  public Map<String, String> getFilterDescriptions() {
    return filterDescriptions;
  }

  public void setFilterDescriptions(Map<String, String> filterDescriptions) {
    this.filterDescriptions = filterDescriptions;
  }

  public Map<String, Object> getDefaultValues() {
    return defaultValues;
  }

  public void setDefaultValues(Map<String, Object> defaultValues) {
    this.defaultValues = defaultValues;
  }

  public Map<String, List<String>> getDropdownValues() {
    return dropdownValues;
  }

  public void setDropdownValues(Map<String, List<String>> dropdownValues) {
    this.dropdownValues = dropdownValues;
  }

  public Map<String, Object> getFilterValues() {
    return filterValues;
  }

  public void setFilterValues(Map<String, Object> filterValues) {
    this.filterValues = filterValues;
  }

  public List<String> getUsedMBMConditionNames() {
    return getFilterNames().entrySet().stream().filter(a ->
            getUsedMBMConditions().contains(a.getKey())).map(Entry::getValue).sorted()
        .collect(Collectors.toList());
  }

  public List<String> getUsedMBMConditions() {
    return getFilterValues().entrySet().stream()
        .filter(b -> getMbmConditions().contains(b.getKey()) && (boolean) b.getValue())
        .map(Entry::getKey).collect(Collectors.toList());
  }

  public String getUsedMBMConditionsAsString() {
    return StringUtils.join(getUsedMBMConditionNames(), ", ");
  }

  public List<String> getUsedMBMFilter() {
    return getFilterValues().entrySet().stream()
        .filter(b -> getMbmFilter().contains(b.getKey()) && checkMBMFilterUsed(b))
        .map(this::getMBMFilterUsedValue)
        .collect(Collectors.toList());
  }

  private boolean checkMBMFilterUsed(Map.Entry<String, Object> data) {
    switch (data.getKey()) {
      case "mbm_selected_biomarker":
        return (boolean) data.getValue();
      case "mbm_pathways":
      case "mbm_gene_name":
      case "mbm_dbsnp":
      case "mbm_fusion":
        return !((String) data.getValue()).isEmpty();
      case "mbm_knowledge_bases":
      case "mbm_pos_on_protein":
      case "mbm_pos_on_gene":
      case "mbm_classification":
      case "mbm_cnv_type":
      case "mbm_sv_type":
      case "mbm_chromosome":
        return ((String[]) data.getValue()).length > 0;
      case "mbm_position":
        return !((Position) data.getValue()).equals(
            (Position) getDefaultValues().get("mbm_position"));
      case "mbm_dna_allele_frequency":
      case "mbm_rna_allele_frequency":
      case "mbm_tcn":
      case "mbm_tcn_ploidy":
      case "mbm_foldchange":
      case "mbm_zscore":
      case "mbm_expression":
        return !((Float_Range) data.getValue()).equals(
            (Float_Range) getDefaultValues().get(data.getKey()));
      case "mbm_event_size":
      case "mbm_reads":
      case "mbm_rank":
        return !((Integer_Range) data.getValue()).equals(
            (Integer_Range) getDefaultValues().get(data.getKey()));
      default:
        return false;
    }
  }

  private String getMBMFilterUsedValue(Map.Entry<String, Object> data) {
    switch (data.getKey()) {
      case "mbm_selected_biomarker":
        return getFilterNames().get("mbm_selected_biomarker");
      case "mbm_pathways":
      case "mbm_dbsnp":
      case "mbm_gene_name":
      case "mbm_fusion":
        return getFilterNames().get(data.getKey()) + ": '" + data.getValue() + "'";
      case "mbm_knowledge_bases":
        return getFilterNames().get("mbm_knowledge_bases") + ": '" + String.join(", ",
            (String[]) data.getValue()) + "'";
      case "mbm_chromosome":
        return getFilterNames().get("mbm_chromosome") + ": '" + String.join(", ",
            (String[]) data.getValue()) + "'";
      case "mbm_position":
        return getFilterNames().get("mbm_position") + ": '"
            + ((Position) data.getValue()).getFullPosition() + "'";
      case "mbm_pos_on_protein":
      case "mbm_pos_on_gene":
      case "mbm_classification":
      case "mbm_cnv_type":
      case "mbm_sv_type":
        return getFilterNames().get(data.getKey()) + ": '" + String.join("/ ",
            (String[]) data.getValue()) + "'";
      case "mbm_dna_allele_frequency":
      case "mbm_rna_allele_frequency":
      case "mbm_tcn":
      case "mbm_tcn_ploidy":
      case "mbm_foldchange":
      case "mbm_zscore":
      case "mbm_expression":
        return getFilterNames().get(data.getKey()) + ": "
            + ((Float_Range) data.getValue()).getStart() + "-"
            + ((Float_Range) data.getValue()).getEnd();
      case "mbm_event_size":
      case "mbm_reads":
      case "mbm_rank":
        return getFilterNames().get(data.getKey()) + ": "
            + ((Integer_Range) data.getValue()).getStart() + "-"
            + ((Integer_Range) data.getValue()).getEnd();
      default:
        return "";
    }
  }

  public String getUsedMBMFilterAsString() {
    return StringUtils.join(getUsedMBMFilter(), ", ");
  }

  public boolean isMBMConditionUsed(String cond) {
    return getMbmConditions().contains(cond);
  }
  private Map<String, String> filterColor;

  public Map<String, String> getFilterColor() {
    return filterColor;
  }

  public void setFilterColor(Map<String, String> filterColor) {
    this.filterColor = filterColor;
  }

  @PostConstruct
  public void init() throws Exception {
    this.filterValues = new HashMap<>();
    this.filterDescriptions = new HashMap<>();
    this.filterNames = new HashMap<>();
    this.mbmConditions = new HashSet<>();
    this.mbmFilter = new HashSet<>();
    this.defaultValues = new HashMap<>();
    this.dropdownValues = new HashMap<>();
    this.filterColor = new HashMap<>();
  }

  public void initMBMConditions(Map<String, List<String>> basketGenes) {
    getFilterValues().put("mbm_filter_match_exact", false);
    getFilterNames().put("mbm_filter_match_exact", "Filter matching");
    getFilterDescriptions().put("mbm_filter_match_exact", "All genes matching used filter");
    getMbmConditions().add("mbm_filter_match_exact");
    getFilterColor().put("mbm_filter_match_exact", common_color);
    if (getDefault_filter().isBasketsUsed() && basketGenes != null && !basketGenes.isEmpty()) {
      getFilterValues().put("mbm_basket_include", true);
      getFilterNames().put("mbm_basket_include", "Basket genes");
      StringBuilder basketString = new StringBuilder();
      basketString.append("Include genes from baskets: '");
      for (Map.Entry<String, List<String>> entry : basketGenes.entrySet()) {
        basketString.append("[");
        basketString.append(entry.getKey());
        basketString.append("(");
        basketString.append(entry.getValue().size());
        basketString.append("(");
        basketString.append(": ");
        basketString.append(
            StringUtils.join(entry.getValue().stream().sorted().collect(Collectors.toList()),
                ", "));
        basketString.append("]");
      }
      getFilterDescriptions().put("mbm_basket_include", basketString.toString());
      getMbmConditions().add("mbm_basket_include");
      getFilterColor().put("mbm_basket_include", important_type_color);
    }
    getDefaultValues().put("mbm_basket_include", basketGenes);
    if (getDefault_filter().isCNVTypes()) {
      getFilterValues().put("mbm_cnvtypes_without_neutral", true);
      getFilterValues().put("mbm_cnvtypes_with_neutral", false);

      getFilterNames().put("mbm_cnvtypes_without_neutral", "CNVs not TCNneutral/NA");
      getFilterNames().put("mbm_cnvtypes_with_neutral", "CNVs with TCNneutral/NA");

      getFilterDescriptions().put("mbm_cnvtypes_without_neutral",
          "Include CNVs with CNV-Type not TCNneutral");

      getFilterDescriptions().put("mbm_cnvtypes_with_neutral",
          "Include CNVs with CNV Type TCNneutral or without any CNVType");

      getMbmConditions().add("mbm_cnvtypes_without_neutral");
      getMbmConditions().add("mbm_cnvtypes_with_neutral");

      getFilterColor().put("mbm_cnvtypes_with_neutral", cnv_color);
      getFilterColor().put("mbm_cnvtypes_without_neutral", cnv_color);
    }
    if (getDefault_filter().isExpressions()) {
      getFilterValues().put("mbm_overexpression_include", true);
      getFilterValues().put("mbm_underexpression_include", true);
      getFilterValues().put("mbm_otherexpression_include", false);
      getMbmConditions().add("mbm_overexpression_include");
      getMbmConditions().add("mbm_underexpression_include");
      getMbmConditions().add("mbm_otherexpression_include");
      getFilterNames().put("mbm_overexpression_include", "Over expressions");
      getFilterNames().put("mbm_underexpression_include", "Under expressions");
      getFilterNames().put("mbm_otherexpression_include", "Normal Expressions");
      getFilterDescriptions().put("mbm_overexpression_include",
          "Include genes with over expression defined by zscore >= "
              + getDefault_filter().getRna_overexpression_zscore());
      getFilterDescriptions().put("mbm_underexpression_include",
          "Include genes with under expressions defined by zscore <= "
              + getDefault_filter().getRna_underexpression_zscore());
      getFilterDescriptions().put("mbm_otherexpression_include",
          "Include genes with neither under expressions defined by zscore <= "
              + getDefault_filter().getRna_underexpression_zscore()
              + " nor over expression defined by zscore >= "
              + getDefault_filter().getRna_overexpression_zscore());
      getFilterColor().put("mbm_overexpression_include", rna_color);
      getFilterColor().put("mbm_underexpression_include", rna_color);
      getFilterColor().put("mbm_otherexpression_include", rna_color);
    }
    if (getDefault_filter().isFusionTypes()) {
      getFilterValues().put("mbm_fusions_include", true);
      getFilterDescriptions().put("mbm_fusions_include",
          "Include genes with Types: '" + getDefault_filter().getFusionIncludeTypes() + "'");
      getFilterNames().put("mbm_fusions_include", "Fusions");
      getMbmConditions().add("mbm_fusions_include");
      getFilterColor().put("mbm_fusions_include", fusion_color);
    }
    if (getDefault_filter().isSomaticTypes()) {
      getFilterValues().put("mbm_somatic_include", true);
      getFilterDescriptions().put("mbm_somatic_include",
          "Include genes with Types: '" + getDefault_filter().getMutationIncludeTypes() + "'");
      getFilterNames().put("mbm_somatic_include", "Somatic SNV/Indel");
      getMbmConditions().add("mbm_somatic_include");
      getFilterColor().put("mbm_somatic_include", somatic_germline_color);
    }
    if (getDefault_filter().isGermlineTypes()) {
      getFilterValues().put("mbm_germline_include", true);
      getFilterDescriptions().put("mbm_germline_include",
          "Include genes with Types: '" + getDefault_filter().getGermlineIncludeTypes() + "'");
      getFilterNames().put("mbm_germline_include", "SNV/Indel Germlines");
      getMbmConditions().add("mbm_germline_include");
      getFilterColor().put("mbm_germline_include", somatic_germline_color);
    }
    if (getDefault_filter().isSVTypes()) {
      getFilterValues().put("mbm_sv_include", true);
      getFilterDescriptions().put("mbm_sv_include",
          "Include genes with Types: '" + getDefault_filter().getSVIncludeTypes() + "'");
      getFilterNames().put("mbm_sv_include", "SVs");
      getMbmConditions().add("mbm_sv_include");
      getFilterColor().put("mbm_sv_include", sv_color);
    }
    if (getDefault_filter().isImportantGenesUsed()) {
      for (String type : getDefault_filter().getImportant_gene_types().stream().sorted().collect(
          Collectors.toList())) {
        String name = getDefault_filter().transformImportantGeneTypeToId(type);
        getFilterValues().put(name, false);
        getFilterNames().put(name, type);
        getFilterDescriptions().put(name, "Include all genes marked as '" + type + "'");
        getMbmConditions().add(name);
        getFilterColor().put(name, important_type_color);
      }
    }
  }

  public void resetMBMConditions() {
    getFilterValues().replace("mbm_filter_match_exact", false);
    if (getDefaultValues().containsKey("mbm_basket_include")) {
      getFilterValues().replace("mbm_basket_include", true);
    }
    if (getDefault_filter().isImportantGenesUsed()) {
      for (String type : getDefault_filter().getImportant_gene_types().stream().sorted().collect(
          Collectors.toList())) {
        getFilterValues().replace(getDefault_filter().transformImportantGeneTypeToId(type), false);
      }
    }
    if (getDefault_filter().isCNVTypes()) {
      getFilterValues().replace("mbm_cnvtypes_without_neutral", true);
      getFilterValues().replace("mbm_cnvtypes_with_neutral", false);
    }
    if (getDefault_filter().isExpressions()) {
      getFilterValues().replace("mbm_overexpression_include", true);
      getFilterValues().replace("mbm_underexpression_include", true);
      getFilterValues().replace("mbm_otherexpression_include", false);
    }
    if (getDefault_filter().isFusionTypes()) {
      getFilterValues().replace("mbm_fusions_include", true);
    }
    if (getDefault_filter().isSomaticTypes()) {
      getFilterValues().replace("mbm_somatic_include", true);
    }
    if (getDefault_filter().isGermlineTypes()) {
      getFilterValues().replace("mbm_germline_include", true);
    }
    if (getDefault_filter().isSVTypes()) {
      getFilterValues().replace("mbm_sv_include", true);
    }
  }

  public void uncheckMBMConditions() {
    getFilterValues().replace("mbm_filter_match_exact", false);
    if (getDefaultValues().containsKey("mbm_basket_include")) {
      getFilterValues().replace("mbm_basket_include", false);
    }
    if (getDefault_filter().isImportantGenesUsed()) {
      for (String type : getDefault_filter().getImportant_gene_types().stream().sorted().collect(
          Collectors.toList())) {
        getFilterValues().replace(getDefault_filter().transformImportantGeneTypeToId(type), false);
      }
    }
    if (getDefault_filter().isCNVTypes()) {
      getFilterValues().replace("mbm_cnvtypes_without_neutral", false);
      getFilterValues().replace("mbm_cnvtypes_with_neutral", false);
    }
    if (getDefault_filter().isExpressions()) {
      getFilterValues().replace("mbm_overexpression_include", false);
      getFilterValues().replace("mbm_underexpression_include", false);
      getFilterValues().replace("mbm_otherexpression_include", false);
    }
    if (getDefault_filter().isFusionTypes()) {
      getFilterValues().replace("mbm_fusions_include", false);
    }
    if (getDefault_filter().isSomaticTypes()) {
      getFilterValues().replace("mbm_somatic_include", false);
    }
    if (getDefault_filter().isGermlineTypes()) {
      getFilterValues().replace("mbm_germline_include", false);
    }
    if (getDefault_filter().isSVTypes()) {
      getFilterValues().replace("mbm_sv_include", false);
    }
  }

  public void initMBMFilter(Position default_position, List<String> alteration_types,
      List<String> knowledgebases,
      List<String> chromosomes,
      List<String> positions_on_protein,
      List<String> positions_on_gene,
      List<String> exonic_classifications,
      List<String> variant_classifications,
      Float_Range dna_allele_frequency_range,
      Float_Range rna_allele_frequency_range,
      List<String> cnv_types,
      List<String> sv_types,
      Float_Range tcn_range,
      Float_Range tcn_ploidy_range,
      Integer_Range event_size_range,
      Integer_Range reads_range,
      Float_Range foldchange_range,
      Integer_Range rank_range,
      Float_Range zScore_range,
      Float_Range expression_range) {
    //Selected biomarker
    getFilterValues().put("mbm_selected_biomarker", false);
    getFilterNames().put("mbm_selected_biomarker", "Selected biomarker");
    getFilterDescriptions().put("mbm_selected_biomarker", "Selected biomarker");
    getMbmFilter().add("mbm_selected_biomarker");
    getFilterColor().put("mbm_selected_biomarker", common_color);
    //Gene names
    getFilterValues().put("mbm_gene_name", "");
    getFilterNames().put("mbm_gene_name", "Gene(s)");
    getFilterDescriptions().put("mbm_gene_name", "Multiple genes can be entered comma separated");
    getMbmFilter().add("mbm_gene_name");
    getFilterColor().put("mbm_gene_name", common_color);
    //Alteration type
    getFilterValues().put("mbm_alteration_type", new String[0]);
    getFilterNames().put("mbm_alteration_type", "Alteration type(s)");
    getFilterDescriptions().put("mbm_alteration_type",
        "Filter for at least one of the selected alteration types");
    getMbmFilter().add("mbm_alteration_type");
    getDropdownValues().put("mbm_alteration_type", alteration_types);
    getFilterColor().put("mbm_alteration_type", common_color);
    //Chromosome
    getFilterValues().put("mbm_chromosome", new String[0]);
    getFilterNames().put("mbm_chromosome", "Chromosome(s)");
    getFilterDescriptions().put("mbm_chromosome", "Filter for all chromosomes selected");
    getMbmFilter().add("mbm_chromosome");
    getDropdownValues().put("mbm_chromosome", chromosomes);
    getFilterColor().put("mbm_chromosome", common_color);
    //Position
    getFilterValues().put("mbm_position", default_position);
    getDefaultValues().put("mbm_position", default_position.clone());
    getFilterNames().put("mbm_position", "Position");
    getFilterDescriptions().put("mbm_position",
        "Filter for all positions between the configured range (Chromosome:Min-Max)");
    getMbmFilter().add("mbm_position");
    getDropdownValues().put("mbm_position", chromosomes);
    getFilterColor().put("mbm_position", common_color);
    //Knowledge bases
    getFilterValues().put("mbm_knowledge_bases", new String[0]);
    getFilterNames().put("mbm_knowledge_bases", "Knowledge base(s)");
    getFilterDescriptions().put("mbm_knowledge_bases",
        "Filter for at least one of the selected knowledge bases");
    getMbmFilter().add("mbm_knowledge_bases");
    getDropdownValues().put("mbm_knowledge_bases", knowledgebases);
    getFilterColor().put("mbm_knowledge_bases", bock_color);
    //Pathways
    getFilterValues().put("mbm_pathways", "");
    getFilterNames().put("mbm_pathways", "Pathway(s)");
    getFilterDescriptions().put("mbm_pathways", "Multiple pathways can be entered comma separated");
    getMbmFilter().add("mbm_pathways");
    getFilterColor().put("mbm_pathways", bock_color);
    //p.
    getFilterValues().put("mbm_pos_on_protein", new String[0]);
    getFilterNames().put("mbm_pos_on_protein", "p.");
    getFilterDescriptions().put("mbm_pos_on_protein",
        "Filter for at least one of the selected positions on protein");
    getMbmFilter().add("mbm_pos_on_protein");
    getDropdownValues().put("mbm_pos_on_protein", positions_on_protein);
    getFilterColor().put("mbm_pos_on_protein", somatic_germline_color);
    //c.
    getFilterValues().put("mbm_pos_on_gene", new String[0]);
    getFilterNames().put("mbm_pos_on_gene", "c.");
    getFilterDescriptions().put("mbm_pos_on_gene",
        "Filter for at least one of the selected positions on gene");
    getMbmFilter().add("mbm_pos_on_gene");
    getDropdownValues().put("mbm_pos_on_gene", positions_on_gene);
    getFilterColor().put("mbm_pos_on_gene", somatic_germline_color);
    //exonic_classification
    getFilterValues().put("mbm_classification", new String[0]);
    getFilterNames().put("mbm_classification", "Exonic/Variant classification(s)");
    getFilterDescriptions().put("mbm_classification",
        "Filter for at least one of the selected exonic/variant classifications");
    getMbmFilter().add("mbm_classification");
    List<String> classficiations = new ArrayList<>();
    classficiations.addAll(exonic_classifications);
    classficiations.addAll(variant_classifications);
    getDropdownValues().put("mbm_classification", classficiations.stream().distinct().collect(
        Collectors.toList()));
    getFilterColor().put("mbm_classification", somatic_germline_color);
    //mbm_dna_allele_frequency
    getFilterValues().put("mbm_dna_allele_frequency", dna_allele_frequency_range);
    getDefaultValues().put("mbm_dna_allele_frequency", dna_allele_frequency_range.clone());
    getFilterNames().put("mbm_dna_allele_frequency", "DNA Allele Frequency");
    getFilterDescriptions().put("mbm_dna_allele_frequency",
        "Filter for DNA allele frequencies within the range");
    getMbmFilter().add("mbm_dna_allele_frequency");
    getFilterColor().put("mbm_dna_allele_frequency", somatic_germline_color);
    //mbm_rna_allele_frequency
    getFilterValues().put("mbm_rna_allele_frequency", rna_allele_frequency_range);
    getDefaultValues().put("mbm_rna_allele_frequency", rna_allele_frequency_range.clone());
    getFilterNames().put("mbm_rna_allele_frequency", "RNA Allele Frequency");
    getFilterDescriptions().put("mbm_rna_allele_frequency",
        "Filter for RNA allele frequencies within the range");
    getMbmFilter().add("mbm_rna_allele_frequency");
    getFilterColor().put("mbm_rna_allele_frequency", somatic_germline_color);
    //mbm_dbsnp
    getFilterValues().put("mbm_dbsnp", "");
    getFilterNames().put("mbm_dbsnp", "dbSNP(s)");
    getFilterDescriptions().put("mbm_dbsnp",
        "Multiple dbSNP ID's or text parts can be entered comma separated");
    getMbmFilter().add("mbm_dbsnp");
    getFilterColor().put("mbm_dbsnp", somatic_germline_color);
    //mbm_sv_type
    getFilterValues().put("mbm_sv_type", new String[0]);
    getFilterNames().put("mbm_sv_type", "SV type(s)");
    getFilterDescriptions().put("mbm_sv_type", "Filter for at least one of the selected SV types");
    getMbmFilter().add("mbm_sv_type");
    getDropdownValues().put("mbm_sv_type", sv_types);
    getFilterColor().put("mbm_sv_type", sv_color);
    //mbm_cnv_type
    getFilterValues().put("mbm_cnv_type", new String[0]);
    getFilterNames().put("mbm_cnv_type", "CNV type(s)");
    getFilterDescriptions().put("mbm_cnv_type",
        "Filter for at least one of the selected CNV types");
    getMbmFilter().add("mbm_cnv_type");
    getDropdownValues().put("mbm_cnv_type", cnv_types);
    getFilterColor().put("mbm_cnv_type", cnv_color);
    //mbm_tcn
    getFilterValues().put("mbm_tcn", tcn_range);
    getDefaultValues().put("mbm_tcn", tcn_range.clone());
    getFilterNames().put("mbm_tcn", "TCN");
    getFilterDescriptions().put("mbm_tcn", "Filter for all TCNs within the range");
    getMbmFilter().add("mbm_tcn");
    getFilterColor().put("mbm_tcn", cnv_color);
    // mbm_tcn_ploidy
    getFilterValues().put("mbm_tcn_ploidy", tcn_ploidy_range);
    getDefaultValues().put("mbm_tcn_ploidy", tcn_ploidy_range.clone());
    getFilterNames().put("mbm_tcn_ploidy", "TCN/Ploidy ratio");
    getFilterDescriptions().put("mbm_tcn_ploidy",
        "Filter for all TCN/Ploidy ratios within the range");
    getMbmFilter().add("mbm_tcn_ploidy");
    getFilterColor().put("mbm_tcn_ploidy", cnv_color);
    //mbm_event_size
    getFilterValues().put("mbm_event_size", event_size_range);
    getDefaultValues().put("mbm_event_size", event_size_range.clone());
    getFilterNames().put("mbm_event_size", "Event size");
    getFilterDescriptions().put("mbm_event_size",
        "Filter for all events with size within the range");
    getMbmFilter().add("mbm_event_size");
    getFilterColor().put("mbm_event_size", cnv_color);
    //mbm_fusion
    getFilterValues().put("mbm_fusion", "");
    getFilterNames().put("mbm_fusion", "Fusion gene(s)");
    getFilterDescriptions().put("mbm_fusion",
        "Multiple fusion genes can be entered comma separated");
    getMbmFilter().add("mbm_fusion");
    getFilterColor().put("mbm_fusion", fusion_color);
    //mbm_reads
    getFilterValues().put("mbm_reads", reads_range);
    getDefaultValues().put("mbm_reads", reads_range.clone());
    getFilterNames().put("mbm_reads", "Reads");
    getFilterDescriptions().put("mbm_reads", "Filter for all reads within the range");
    getMbmFilter().add("mbm_reads");
    getFilterColor().put("mbm_reads", fusion_color);
    //mbm_foldchange
    getFilterValues().put("mbm_foldchange", foldchange_range);
    getDefaultValues().put("mbm_foldchange", foldchange_range.clone());
    getFilterNames().put("mbm_foldchange", "Foldchange");
    getFilterDescriptions().put("mbm_foldchange", "Filter for all Foldchanges within the range");
    getMbmFilter().add("mbm_foldchange");
    getFilterColor().put("mbm_foldchange", rna_color);
//mbm_rank
    getFilterValues().put("mbm_rank", rank_range);
    getDefaultValues().put("mbm_rank", rank_range.clone());
    getFilterNames().put("mbm_rank", "Rank");
    getFilterDescriptions().put("mbm_rank", "Filter for all ranks within the range");
    getMbmFilter().add("mbm_rank");
    getFilterColor().put("mbm_rank", rna_color);
    //mbm_zscore
    getFilterValues().put("mbm_zscore", zScore_range);
    getDefaultValues().put("mbm_zscore", zScore_range.clone());
    getFilterNames().put("mbm_zscore", "Z-Score");
    getFilterDescriptions().put("mbm_zscore", "Filter for all Z-Score within the range");
    getMbmFilter().add("mbm_zscore");
    getFilterColor().put("mbm_zscore", rna_color);
    //mbm_expression
    getFilterValues().put("mbm_expression", expression_range);
    getDefaultValues().put("mbm_expression", expression_range.clone());
    getFilterNames().put("mbm_expression", "RNA Expression(s)");
    getFilterDescriptions().put("mbm_expression",
        "Filter for all RNA expressions (RPKM/FPKM) within the range");
    getMbmFilter().add("mbm_expression");
    getFilterColor().put("mbm_expression", rna_color);
  }

  public void resetDatasetAndFilter() {
    resetMBMConditions();
    resetMBMFilter();
  }

  public void resetMBMFilter() {
    getFilterValues().replace("mbm_selected_biomarker", false);
    getFilterValues().replace("mbm_gene_name", "");
    getFilterValues().replace("mbm_pathways", "");
    getFilterValues().replace("mbm_knowledge_bases", new String[0]);
    getFilterValues().replace("mbm_alteration_type", new String[0]);
    getFilterValues().replace("mbm_chromosome", new String[0]);
    getFilterValues().replace("mbm_position",
        ((Position) getDefaultValues().get("mbm_position")).clone());
    getFilterValues().replace("mbm_pos_on_protein", new String[0]);
    getFilterValues().replace("mbm_pos_on_gene", new String[0]);
    getFilterValues().replace("mbm_classification", new String[0]);
    getFilterValues().replace("mbm_dna_allele_frequency",
        ((Float_Range) getDefaultValues().get("mbm_dna_allele_frequency")).clone());
    getFilterValues().replace("mbm_rna_allele_frequency",
        ((Float_Range) getDefaultValues().get("mbm_rna_allele_frequency")).clone());
    getFilterValues().replace("mbm_dbsnp", "");
    getFilterValues().replace("mbm_cnv_type", new String[0]);
    getFilterValues().replace("mbm_sv_type", new String[0]);
    getFilterValues().replace("mbm_tcn", ((Float_Range) getDefaultValues().get("mbm_tcn")).clone());
    getFilterValues().replace("mbm_tcn_ploidy",
        ((Float_Range) getDefaultValues().get("mbm_tcn_ploidy")).clone());
    getFilterValues().replace("mbm_event_size",
        ((Integer_Range) getDefaultValues().get("mbm_event_size")).clone());
    getFilterValues().replace("mbm_reads",
        ((Integer_Range) getDefaultValues().get("mbm_reads")).clone());
    getFilterValues().replace("mbm_fusion", "");
    getFilterValues().replace("mbm_foldchange",
        ((Float_Range) getDefaultValues().get("mbm_foldchange")).clone());
    getFilterValues().replace("mbm_rank",
        ((Integer_Range) getDefaultValues().get("mbm_rank")).clone());
    getFilterValues().replace("mbm_zscore",
        ((Float_Range) getDefaultValues().get("mbm_zscore")).clone());
    getFilterValues().replace("mbm_expression",
        ((Float_Range) getDefaultValues().get("mbm_expression")).clone());
  }

  private List<String> getUsedImportantGeneTypes() {
    List<String> used = new ArrayList<>();
    for (String cond : getDefault_filter().getAllImportantGeneTypesAsIDs()) {
      if (getUsedMBMConditions().contains(cond)) {
        used.add(getFilterNames().get(cond));
      }
    }
    return used;
  }

  private Predicate<GeneSummary> getMBMSamplePredicate(List<String> selectedBioSamples) {
    return a -> a.getSamples().stream().anyMatch(selectedBioSamples::contains);
  }

  private Predicate<GeneSummary> getMBMConditionPredicate(List<String> selectedBioSamples) {
    return a -> (getDefault_filter().isExpressions() &&
        (((boolean) getFilterValues().get("mbm_overexpression_include")
            && a.isOverExpressionIncluded(
            getDefault_filter().getRna_overexpression_foldchange(),
            getDefault_filter().getRna_overexpression_rank(),
            getDefault_filter().getRna_overexpression_zscore()))
            || ((boolean) getFilterValues().get("mbm_underexpression_include")
            && a.isUnderExpressionIncluded(
            getDefault_filter().getRna_underexpression_foldchange(),
            getDefault_filter().getRna_underexpression_rank(),
            getDefault_filter().getRna_underexpression_zscore()))
            || ((boolean) getFilterValues().get("mbm_otherexpression_include")
            && a.isOtherExpressionIncluded(
            getDefault_filter().getRna_underexpression_zscore(),
            getDefault_filter().getRna_overexpression_zscore())))
    )
        ||
        (getDefault_filter().isBasketsUsed()
            && getFilterValues().get("mbm_basket_include") != null
            && !((Map<String, List<String>>) getDefaultValues().get("mbm_basket_include")).isEmpty()
            && (boolean) getFilterValues().get("mbm_basket_include")
            && ((Map<String, List<String>>) getDefaultValues().get("mbm_basket_include")).values()
            .stream().anyMatch(b -> b.contains(a.getGene()))
        )
        ||
        (
            getDefault_filter().isImportantGenesUsed()
                && a.getImportant_genes_type() != null && a.getImportant_genes_type().stream()
                .anyMatch(b -> getUsedImportantGeneTypes().contains(b))
        )

        || (getDefault_filter().isCNVTypes() &&
        ((boolean) getFilterValues().get("mbm_cnvtypes_with_neutral")
            && a.isCNVTypesIncluded(getDefault_filter().getCnv_types_exclude()))
        ||
        ((boolean) getFilterValues().get("mbm_cnvtypes_without_neutral")
            && a.isCNVTypesIncluded(getDefault_filter().getCnv_types_include()))
    )
        || (getDefault_filter().isFusionTypes() &&
        (((boolean) getFilterValues().get("mbm_fusions_include")
            && (a.isTypeContained(getDefault_filter().getFusion_types())
            || !a.getFusion_partner(selectedBioSamples).isEmpty())))
    )
        || (getDefault_filter().isSomaticTypes() &&
        (((boolean) getFilterValues().get("mbm_somatic_include")
            && a.isTypeContained(getDefault_filter().getSomatic_types())))
    )
        || (getDefault_filter().isGermlineTypes() &&
        (((boolean) getFilterValues().get("mbm_germline_include")
            && a.isTypeContained(getDefault_filter().getGermline_types())))
    )
        || (getDefault_filter().isSVTypes() &&
        (((boolean) getFilterValues().get("mbm_sv_include")
            && a.isTypeContained(getDefault_filter().getSv_types())))
    );
  }

  private List<Predicate<GeneSummary>> getMBMUnspecificFilterPredicates(
      List<BiomarkerData> biomarker,
      List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();
    List<Predicate<GeneSummary>> allPredicates = new ArrayList<>();
    if (getFilterValues().containsKey("mbm_gene_name") && !((String) getFilterValues().get(
        "mbm_gene_name")).isEmpty()) {
      List<String> genes = Arrays.stream(
              ((String) getFilterValues().get("mbm_gene_name")).split(", |,| ")).map(String::trim)
          .filter(a -> !a.isEmpty()).collect(Collectors.toList());
      allPredicates.add(
          a -> genes.stream().anyMatch(b -> a.getGene().toLowerCase().startsWith(b.toLowerCase())));
    }
    if (getFilterValues().containsKey("mbm_selected_biomarker") && (boolean) getFilterValues().get(
        "mbm_selected_biomarker")) {
      allPredicates.add(
          a -> isUsedBiomarkerContainedInGene(a.getGene(), biomarker, selectedBioSamples));
    }

    if (getFilterValues().containsKey("mbm_knowledge_bases")
        && ((String[]) getFilterValues().get("mbm_knowledge_bases")).length > 0) {
      allPredicates.add(a -> (Arrays.stream((String[]) getFilterValues().get("mbm_knowledge_bases"))
          .anyMatch(b -> a.getKnowledgebases().contains(b))));
    }
    if (getFilterValues().containsKey("mbm_alteration_type")
        && ((String[]) getFilterValues().get("mbm_alteration_type")).length > 0) {
      allPredicates.add(a -> (Arrays.stream((String[]) getFilterValues().get("mbm_alteration_type"))
          .anyMatch(b -> a.getTypes(selectedBioSamples).contains(b))));
    }
    if (getFilterValues().containsKey("mbm_pathways") && !((String) getFilterValues().get(
        "mbm_pathways")).isEmpty()) {
      BoCKBaseCaller boCKBaseCaller = new BoCKBaseCaller();
      List<String> genes = boCKBaseCaller.getGenesByPathways(
          Arrays.stream(((String) getFilterValues().get("mbm_pathways")).split(",")).map(
              String::trim).collect(
              Collectors.toList())).stream().sorted().collect(Collectors.toList());
      allPredicates.add(a -> genes.stream().anyMatch(b -> b.equals(a.getGene())));
    }
    if (getFilterValues().containsKey("mbm_chromosome")
        && ((String[]) getFilterValues().get("mbm_chromosome")).length > 0) {
      allPredicates.add(a -> (Arrays.stream((String[]) getFilterValues().get("mbm_chromosome"))
          .anyMatch(
              b -> a.getPositions(selectedBioSamples).stream().map(Position::getChromosome).collect(
                  Collectors.toList()).contains(b))));
    }
    if (getFilterValues().containsKey("mbm_position") &&
        !((Position) getFilterValues().get("mbm_position")).equals(
            (Position) getDefaultValues().get("mbm_position"))) {
      allPredicates.add(a -> (a.getPositions(selectedBioSamples).isEmpty()
          && (getFilterValues().get("mbm_filter_match_exact") == null
          || !((boolean) getFilterValues().get("mbm_filter_match_exact"))))
          || a.getPositions(selectedBioSamples).stream().anyMatch(b ->
              (((Position) getFilterValues().get("mbm_position")).getChromosome().isEmpty()
                  || b.getChromosome()
                  .equals(((Position) getFilterValues().get("mbm_position")).getChromosome()))
                  && b.getStart_position() >= ((Position) getFilterValues().get(
                  "mbm_position")).getStart_position()
                  && b.getEnd_position() <= ((Position) getFilterValues().get(
                  "mbm_position")).getEnd_position()
          )
      );
    }
    return allPredicates;
  }

  private List<Predicate<GeneSummary>> getMBMSpecificFilterPredicates(List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();
    List<Predicate<GeneSummary>> allPredicates = new ArrayList<>();
    if (getFilterValues().containsKey("mbm_pos_on_protein")
        && ((String[]) getFilterValues().get("mbm_pos_on_protein")).length > 0) {
      allPredicates.add(a ->
          (Arrays.stream((String[]) getFilterValues().get("mbm_pos_on_protein"))
              .anyMatch(c -> a.getVariant_on_protein(selectedBioSamples, null).contains(c))));
    }
    if (getFilterValues().containsKey("mbm_pos_on_gene")
        && ((String[]) getFilterValues().get("mbm_pos_on_gene")).length > 0) {
      allPredicates.add(a ->
          (Arrays.stream((String[]) getFilterValues().get("mbm_pos_on_gene"))
              .anyMatch(c -> a.getVariant_on_gene(selectedBioSamples, null).contains(c))));
    }
    if (getFilterValues().containsKey("mbm_classification")
        && ((String[]) getFilterValues().get("mbm_classification")).length > 0) {
      allPredicates.add(a ->
          (Arrays.stream((String[]) getFilterValues().get("mbm_classification"))
              .anyMatch(c -> a.getExonic_classification(selectedBioSamples).contains(c)))
              ||
              (Arrays.stream((String[]) getFilterValues().get("mbm_classification"))
                  .anyMatch(c -> a.getVariant_classification(selectedBioSamples).contains(c)))
      );
    }
    if (getFilterValues().containsKey("mbm_dna_allele_frequency")
        && !((Float_Range) getFilterValues().get("mbm_dna_allele_frequency")).equals(
        (Float_Range) getDefaultValues().get("mbm_dna_allele_frequency"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_dna_allele_frequency");
      allPredicates.add(a ->
          a.getTumor_dna_af(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_rna_allele_frequency")
        && !((Float_Range) getFilterValues().get("mbm_rna_allele_frequency")).equals(
        (Float_Range) getDefaultValues().get("mbm_rna_allele_frequency"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_rna_allele_frequency");
      allPredicates.add(a ->
          a.getTumor_rna_af(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_dbsnp") && !((String) getFilterValues().get(
        "mbm_dbsnp")).isEmpty()) {
      List<String> dbsnps = Arrays.stream(
              ((String) getFilterValues().get("mbm_dbsnp")).split(", |,| ")).map(String::trim)
          .filter(a -> !a.isEmpty()).collect(Collectors.toList());
      allPredicates.add(a ->
          a.getDbsnp().stream().anyMatch(
              b -> dbsnps.stream().anyMatch(c -> b.toLowerCase().contains(c.toLowerCase()))));
    }
    if (getFilterValues().containsKey("mbm_cnv_type")
        && ((String[]) getFilterValues().get("mbm_cnv_type")).length > 0) {
      allPredicates.add(a ->
          (Arrays.stream((String[]) getFilterValues().get("mbm_cnv_type"))
              .anyMatch(c -> a.getCnv_types(selectedBioSamples).contains(c))));
    }
    if (getFilterValues().containsKey("mbm_sv_type")
        && ((String[]) getFilterValues().get("mbm_sv_type")).length > 0) {
      allPredicates.add(a ->
          (Arrays.stream((String[]) getFilterValues().get("mbm_sv_type"))
              .anyMatch(c -> a.getSv_type(selectedBioSamples).contains(c))));
    }
    if (getFilterValues().containsKey("mbm_tcn") && !((Float_Range) getFilterValues().get(
        "mbm_tcn")).equals((Float_Range) getDefaultValues().get("mbm_tcn"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_tcn");
      allPredicates.add(a ->
          a.getTcn(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_tcn_ploidy") && !((Float_Range) getFilterValues().get(
        "mbm_tcn_ploidy")).equals((Float_Range) getDefaultValues().get("mbm_tcn_ploidy"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_tcn_ploidy");
      allPredicates.add(a ->
          a.getTcn_ploidy_ratio(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_event_size") && !((Integer_Range) getFilterValues().get(
        "mbm_event_size")).equals((Integer_Range) getDefaultValues().get("mbm_event_size"))) {
      Integer_Range range = (Integer_Range) getFilterValues().get("mbm_event_size");
      allPredicates.add(a ->
          a.getEventSizes(selectedBioSamples).stream().anyMatch(b ->
              b >= range.getStart() && b <= range.getEnd())
      );
    }
    if (getFilterValues().containsKey("mbm_reads") && !((Integer_Range) getFilterValues().get(
        "mbm_reads")).equals((Integer_Range) getDefaultValues().get("mbm_reads"))) {
      Integer_Range range = (Integer_Range) getFilterValues().get("mbm_reads");
      allPredicates.add(a ->
          a.getReads(selectedBioSamples).stream().anyMatch(b ->
              b >= range.getStart() && b <= range.getEnd())
      );
    }
    if (getFilterValues().containsKey("mbm_fusion") && !((String) getFilterValues().get(
        "mbm_fusion")).isEmpty()) {
      List<String> fusions = Arrays.stream(
              ((String) getFilterValues().get("mbm_fusion")).split(", |,| ")).map(String::trim)
          .filter(a -> !a.isEmpty()).collect(Collectors.toList());
      allPredicates.add(a -> fusions.stream().anyMatch(
          c -> a.getFusionPartner_String(selectedBioSamples).toLowerCase()
              .contains(c.toLowerCase())));
    }
    if (getFilterValues().containsKey("mbm_foldchange") && !((Float_Range) getFilterValues().get(
        "mbm_foldchange")).equals((Float_Range) getDefaultValues().get("mbm_foldchange"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_foldchange");
      allPredicates.add(a ->
          a.getFoldchange(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_rank") && !((Integer_Range) getFilterValues().get(
        "mbm_rank")).equals((Integer_Range) getDefaultValues().get("mbm_rank"))) {
      Integer_Range range = (Integer_Range) getFilterValues().get("mbm_rank");
      allPredicates.add(a ->
          a.getRank(selectedBioSamples).stream().anyMatch(b ->
              b >= range.getStart() && b <= range.getEnd())
      );
    }
    if (getFilterValues().containsKey("mbm_zscore") && !((Float_Range) getFilterValues().get(
        "mbm_zscore")).equals((Float_Range) getDefaultValues().get("mbm_zscore"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_zscore");
      allPredicates.add(a ->
          a.getZscore(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    if (getFilterValues().containsKey("mbm_expression") && !((Float_Range) getFilterValues().get(
        "mbm_expression")).equals((Float_Range) getDefaultValues().get("mbm_expression"))) {
      Float_Range range = (Float_Range) getFilterValues().get("mbm_expression");
      allPredicates.add(a ->
          a.getExpression(selectedBioSamples).stream().anyMatch(b ->
              b.compareTo(range.getStart()) >= 0 && b.compareTo(range.getEnd()) <= 0)
      );
    }
    return allPredicates;
  }

  public Predicate<GeneSummary> getMBMPredicates(List<BiomarkerData> biomarker,
      List<String> samples) {
    List<String> selectedBioSamples = samples != null ? samples : new ArrayList<>();
    Predicate<GeneSummary> predicate = getMBMSamplePredicate(selectedBioSamples);
    predicate = predicate.and(getMBMConditionPredicate(selectedBioSamples));
    if (!getMBMUnspecificFilterPredicates(biomarker, selectedBioSamples).isEmpty()) {
      predicate = predicate.and(
          getMBMUnspecificFilterPredicates(biomarker, selectedBioSamples).stream()
              .reduce(Predicate::and).orElse(x -> true));
    }
    if (!getMBMSpecificFilterPredicates(selectedBioSamples).isEmpty()) {
      predicate = predicate.and(
          getMBMSpecificFilterPredicates(selectedBioSamples).stream().reduce(Predicate::and)
              .orElse(x -> true));
    }
    return predicate;
  }

  public boolean isUsedBiomarkerContainedInGene(String gene, List<BiomarkerData> biomarker,
      List<String> samples) {
    if (biomarker == null) {
      biomarker = new ArrayList<>();
    }
    if (samples != null && !samples.isEmpty()) {
      // b.getSample() == null für retrospektive daten
      return biomarker.stream().anyMatch(a -> a.getVariants().stream()
          .anyMatch(b -> (b.getSample() == null || samples.contains(b.getSample())) && b.getGene()
              .equals(gene)));
    } else {
      return biomarker.stream()
          .anyMatch(a -> a.getVariants().stream().anyMatch(b -> b.getGene().equals(gene)));
    }
  }

  public boolean isGeneInBaskets(String gene, List<String> samples,
      Map<String, List<String>> baskets) {
    for (String sample : samples) {
      if (baskets.get(sample) != null && baskets.get(sample).stream()
          .anyMatch(a -> a.contains(gene))) {
        return true;
      }
    }
    return false;
  }

  public String highlightString(String original, String hightlight) {
    if (hightlight != null && !hightlight.isEmpty()) {
      String[] splitted = original.split(
          "((?<=(?i)" + hightlight + ")|(?=(?i)" + hightlight + "))");
      StringBuilder new_string = new StringBuilder();
      for (String s : splitted) {
        if (s.equalsIgnoreCase(hightlight)) {
          new_string.append("<mark>").append(s).append("</mark>");
        } else {
          new_string.append(s);
        }
      }
      return new_string.toString();
    } else {
      return original;
    }
  }

  public List<String> getFilteredAndHighlightedResults(List<String> original, String hightlight) {
    if (hightlight != null && !hightlight.isEmpty()) {
      return original.stream().filter(a -> a.toLowerCase().contains(hightlight.toLowerCase()))
          .map(b -> highlightString(b, hightlight)).sorted().collect(
              Collectors.toList());
    } else {
      return original;
    }
  }

}

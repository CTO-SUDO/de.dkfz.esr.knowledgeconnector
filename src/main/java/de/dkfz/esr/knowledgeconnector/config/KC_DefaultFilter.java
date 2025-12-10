package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.json_library.GsonClass;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

public class KC_DefaultFilter extends GsonClass {

	private List<List<String>> cnv_types_include;
	private List<List<String>> cnv_types_exclude;
	private List<List<String>> cnv_types_empty;
	private List<String> fusion_types;
	private List<String> cnv_types;
	private Boolean use_basket_list;
	private List<String> important_gene_types;
	private List<String> somatic_types;
	private List<String> germline_types;
	private List<String> sv_types;
	private BigDecimal rna_overexpression_foldchange;
	private BigDecimal rna_underexpression_foldchange;
	private Integer rna_overexpression_rank;
	private Integer rna_underexpression_rank;
	private BigDecimal rna_very_overexpression_foldchange;
	private BigDecimal rna_very_underexpression_foldchange;
	private Integer rna_very_overexpression_rank;
	private Integer rna_very_underexpression_rank;
	private BigDecimal rna_overexpression_zscore;
	private BigDecimal rna_underexpression_zscore;
	private BigDecimal rna_very_overexpression_zscore;
	private BigDecimal rna_very_underexpression_zscore;

	public KC_DefaultFilter(List<List<String>> cnv_types_include,
			List<List<String>> cnv_types_exclude,
			List<List<String>> cnv_types_empty, List<String> fusion_types, List<String> cnv_types,
			Boolean use_basket_list, List<String> important_gene_types, List<String> somatic_types,
			List<String> germline_types, List<String> sv_types, BigDecimal rna_overexpression_foldchange,
			BigDecimal rna_underexpression_foldchange, Integer rna_overexpression_rank,
			Integer rna_underexpression_rank, BigDecimal rna_very_overexpression_foldchange,
			BigDecimal rna_very_underexpression_foldchange, Integer rna_very_overexpression_rank,
			Integer rna_very_underexpression_rank, BigDecimal rna_overexpression_zscore,
			BigDecimal rna_underexpression_zscore, BigDecimal rna_very_overexpression_zscore,
			BigDecimal rna_very_underexpression_zscore) {
		this.cnv_types_include = cnv_types_include;
		this.cnv_types_exclude = cnv_types_exclude;
		this.cnv_types_empty = cnv_types_empty;
		this.fusion_types = fusion_types;
		this.cnv_types = cnv_types;
		this.use_basket_list = use_basket_list;
		this.important_gene_types = important_gene_types;
		this.somatic_types = somatic_types;
		this.germline_types = germline_types;
		this.sv_types = sv_types;
		this.rna_overexpression_foldchange = rna_overexpression_foldchange;
		this.rna_underexpression_foldchange = rna_underexpression_foldchange;
		this.rna_overexpression_rank = rna_overexpression_rank;
		this.rna_underexpression_rank = rna_underexpression_rank;
		this.rna_very_overexpression_foldchange = rna_very_overexpression_foldchange;
		this.rna_very_underexpression_foldchange = rna_very_underexpression_foldchange;
		this.rna_very_overexpression_rank = rna_very_overexpression_rank;
		this.rna_very_underexpression_rank = rna_very_underexpression_rank;
		this.rna_overexpression_zscore = rna_overexpression_zscore;
		this.rna_underexpression_zscore = rna_underexpression_zscore;
		this.rna_very_overexpression_zscore = rna_very_overexpression_zscore;
		this.rna_very_underexpression_zscore = rna_very_underexpression_zscore;
	}

	public KC_DefaultFilter() {
	}

	public List<List<String>> getCnv_types_empty() {
		return cnv_types_empty;
	}

	public void setCnv_types_empty(List<List<String>> cnv_types_empty) {
		this.cnv_types_empty = cnv_types_empty;
	}

	public BigDecimal getRna_overexpression_zscore() {
		return rna_overexpression_zscore;
	}

	public void setRna_overexpression_zscore(BigDecimal rna_overexpression_zscore) {
		this.rna_overexpression_zscore = rna_overexpression_zscore;
	}

	public BigDecimal getRna_underexpression_zscore() {
		return rna_underexpression_zscore;
	}

	public void setRna_underexpression_zscore(BigDecimal rna_underexpression_zscore) {
		this.rna_underexpression_zscore = rna_underexpression_zscore;
	}

	public BigDecimal getRna_very_overexpression_zscore() {
		return rna_very_overexpression_zscore;
	}

	public void setRna_very_overexpression_zscore(BigDecimal rna_very_overexpression_zscore) {
		this.rna_very_overexpression_zscore = rna_very_overexpression_zscore;
	}

	public BigDecimal getRna_very_underexpression_zscore() {
		return rna_very_underexpression_zscore;
	}

	public void setRna_very_underexpression_zscore(BigDecimal rna_very_underexpression_zscore) {
		this.rna_very_underexpression_zscore = rna_very_underexpression_zscore;
	}

	public BigDecimal getRna_very_overexpression_foldchange() {
		return rna_very_overexpression_foldchange;
	}

	public void setRna_very_overexpression_foldchange(
			BigDecimal rna_very_overexpression_foldchange) {
		this.rna_very_overexpression_foldchange = rna_very_overexpression_foldchange;
	}

	public BigDecimal getRna_very_underexpression_foldchange() {
		return rna_very_underexpression_foldchange;
	}

	public void setRna_very_underexpression_foldchange(
			BigDecimal rna_very_underexpression_foldchange) {
		this.rna_very_underexpression_foldchange = rna_very_underexpression_foldchange;
	}

	public Integer getRna_very_overexpression_rank() {
		return rna_very_overexpression_rank;
	}

	public void setRna_very_overexpression_rank(Integer rna_very_overexpression_rank) {
		this.rna_very_overexpression_rank = rna_very_overexpression_rank;
	}

	public Integer getRna_very_underexpression_rank() {
		return rna_very_underexpression_rank;
	}

	public void setRna_very_underexpression_rank(Integer rna_very_underexpression_rank) {
		this.rna_very_underexpression_rank = rna_very_underexpression_rank;
	}

	public List<String> getCnv_types() {
		return cnv_types;
	}

	public void setCnv_types(List<String> cnv_types) {
		this.cnv_types = cnv_types;
	}

	public Boolean getUse_basket_list() {
		return use_basket_list;
	}

	public void setUse_basket_list(Boolean use_basket_list) {
		this.use_basket_list = use_basket_list;
	}

	public List<String> getImportant_gene_types() {
		return important_gene_types;
	}

	public void setImportant_gene_types(List<String> important_gene_types) {
		this.important_gene_types = important_gene_types;
	}

	public boolean isMBMConditions() {
		return isExpressions() ||
				isSomaticTypes() ||
				isGermlineTypes() ||
				isFusionTypes() ||
				isSVTypes() ||
				isCNVTypes() ||
				isBasketsUsed() ||
				isImportantGenesUsed();
	}

	public String transformImportantGeneTypeToId(String type) {
		return "mbm_" + type.toLowerCase().replace(" ", "_");
	}

	public List<String> getAllImportantGeneTypesAsIDs() {
		return getImportant_gene_types().stream().sorted().map(this::transformImportantGeneTypeToId)
				.collect(
						Collectors.toList());
	}

	public boolean isBasketsUsed() {
		return getUse_basket_list() != null && getUse_basket_list();
	}

	public boolean isImportantGenesUsed() {
		return getImportant_gene_types() != null && !getImportant_gene_types().isEmpty();
	}

	public boolean isExpressions() {
		return (getRna_overexpression_foldchange() != null &&
				getRna_underexpression_foldchange() != null &&
				getRna_underexpression_rank() != null &&
				getRna_overexpression_rank() != null)
				|| (getRna_overexpression_zscore() != null && getRna_underexpression_zscore() != null);
	}

	public boolean isSomaticTypes() {
		return getSomatic_types() != null && !getSomatic_types().isEmpty();
	}

	public boolean isGermlineTypes() {
		return getGermline_types() != null && !getGermline_types().isEmpty();
	}

	public boolean isFusionTypes() {
		return getFusion_types() != null && !getFusion_types().isEmpty();
	}

	public boolean isSVTypes() {
		return getSv_types() != null && !getSv_types().isEmpty();
	}

	public boolean isCNVTypes() {
		return getCnv_types_include() != null && !getCnv_types_include().isEmpty()
				&& getCnv_types_exclude() != null && !getCnv_types_exclude().isEmpty()
				&& getCnv_types() != null && !getCnv_types().isEmpty();
	}

	public String getCNVFilterIncludeTypes() {
		return StringUtils.join(
				getCnv_types_include().stream().map(a -> StringUtils.join(a, ";")).collect(
						Collectors.toList()), ", ");
	}

	public String getCNVFilterExcludeTypes() {
		return StringUtils.join(
				getCnv_types_exclude().stream().map(a -> StringUtils.join(a, ";")).collect(
						Collectors.toList()), ", ");
	}

	public String getCNVFilterEmpty() {
		return StringUtils.join(
				getCnv_types_empty().stream().map(a -> StringUtils.join(a, ";")).collect(
						Collectors.toList()), ", ");
	}

	public String getFusionIncludeTypes() {
		return StringUtils.join(getFusion_types(), ", ");
	}

	public String getMutationIncludeTypes() {
		return StringUtils.join(getSomatic_types(), ", ");
	}

	public String getGermlineIncludeTypes() {
		return StringUtils.join(getGermline_types(), ", ");
	}

	public String getSVIncludeTypes() {
		return StringUtils.join(getSv_types(), ", ");
	}

	public List<List<String>> getCnv_types_include() {
		return cnv_types_include;
	}

	public void setCnv_types_include(List<List<String>> cnv_types_include) {
		this.cnv_types_include = cnv_types_include;
	}

	public List<List<String>> getCnv_types_exclude() {
		return cnv_types_exclude;
	}

	public void setCnv_types_exclude(List<List<String>> cnv_types_exclude) {
		this.cnv_types_exclude = cnv_types_exclude;
	}

	public List<String> getFusion_types() {
		return fusion_types;
	}

	public void setFusion_types(List<String> fusion_types) {
		this.fusion_types = fusion_types;
	}

	public List<String> getSomatic_types() {
		return somatic_types;
	}

	public void setSomatic_types(List<String> somatic_types) {
		this.somatic_types = somatic_types;
	}

	public List<String> getGermline_types() {
		return germline_types;
	}

	public void setGermline_types(List<String> germline_types) {
		this.germline_types = germline_types;
	}

	public List<String> getSv_types() {
		return sv_types;
	}

	public void setSv_types(List<String> sv_types) {
		this.sv_types = sv_types;
	}

	public BigDecimal getRna_overexpression_foldchange() {
		return rna_overexpression_foldchange;
	}

	public void setRna_overexpression_foldchange(BigDecimal rna_overexpression_foldchange) {
		this.rna_overexpression_foldchange = rna_overexpression_foldchange;
	}

	public BigDecimal getRna_underexpression_foldchange() {
		return rna_underexpression_foldchange;
	}

	public void setRna_underexpression_foldchange(BigDecimal rna_underexpression_foldchange) {
		this.rna_underexpression_foldchange = rna_underexpression_foldchange;
	}

	public Integer getRna_overexpression_rank() {
		return rna_overexpression_rank;
	}

	public void setRna_overexpression_rank(Integer rna_overexpression_rank) {
		this.rna_overexpression_rank = rna_overexpression_rank;
	}

	public Integer getRna_underexpression_rank() {
		return rna_underexpression_rank;
	}

	public void setRna_underexpression_rank(Integer rna_underexpression_rank) {
		this.rna_underexpression_rank = rna_underexpression_rank;
	}

}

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

import com.google.gson.JsonObject;
import de.dkfz.esr.kc_dto.comparator.ChromosomeComparator;
import de.dkfz.esr.kc_dto.enums.GeneSummaryTypeEnum;
import de.dkfz.esr.kc_dto.kc_pool.BiomarkerData;
import de.dkfz.esr.kc_dto.kc_pool.Float_Range;
import de.dkfz.esr.kc_dto.kc_pool.GeneInSamples;
import de.dkfz.esr.kc_dto.kc_pool.GeneSummary;
import de.dkfz.esr.kc_dto.kc_pool.GenomicData;
import de.dkfz.esr.kc_dto.kc_pool.Integer_Range;
import de.dkfz.esr.kc_dto.kc_pool.MBMFile;
import de.dkfz.esr.kc_dto.kc_pool.Position;
import de.dkfz.esr.kc_dto.kc_pool.Transcript;
import de.dkfz.esr.knowledgeconnector.caller.GenomicDataCaller;
import de.dkfz.esr.knowledgeconnector.config.KC_ControlElements_Variants;
import de.dkfz.esr.knowledgeconnector.configUtil.ServerConfig;
import de.dkfz.esr.knowledgeconnector.controller.ColumnController;
import de.dkfz.esr.knowledgeconnector.model.LazyGeneSummary;
import de.dkfz.esr.transmissionlibrary.exceptions.ESRException;
import de.dkfz.esr.transmissionlibrary.utility.Tuple;
import java.io.ByteArrayInputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import org.primefaces.PrimeFaces;
import org.primefaces.event.ToggleEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.StreamedContent;

@Named
@SessionScoped
public class VariantBean implements Serializable {

  private final GenomicDataCaller genomicDataCaller = new GenomicDataCaller();
  @Inject
  private FilterBean filterBean;

  private GeneSummary selectedGeneSummary;

  private GeneSummary currentGeneSummary;
  private String currentAlterationId;

  private GenomicData selectedGene;

  private List<GeneSummary> fullGeneSummaries;
  private String pid;
  private String dialogHeaderText;
  private List<String> dialogValues;

  private GeneSummaryTypeEnum type;
  private List<GeneInSamples> geneInSamples;

  public List<GeneInSamples> getGeneInSamples() {
    return geneInSamples;
  }

  public void setGeneInSamples(List<GeneInSamples> geneInSamples) {
    this.geneInSamples = geneInSamples;
  }

  private List<String> collapsedGenes;
  private ColumnController columnController;
  private String rna_r_plot_pid;
  private float rna_r_plot_rpkm;
  private Integer rna_r_plot_rank;
  private String rna_r_plot_cohort;
  private String rna_r_plot_gene;

  public GeneSummaryTypeEnum getType() {
    return type;
  }

  public void setType(GeneSummaryTypeEnum type) {
    this.type = type;
  }

  private LazyDataModel<GeneSummary> lazyGeneSummary;

  public String getbiosampleIdShort(String biosample_id) {
    if (biosample_id != null && biosample_id.contains("-") && biosample_id.split("-").length == 4) {
      return biosample_id.split("-")[2] + "-" + biosample_id.split("-")[3];
    } else {
      return biosample_id;
    }
  }

  public int getNumberAllGenes(List<String> selectedSamples) {
    if (selectedSamples != null && !selectedSamples.isEmpty()) {
      return (int) getGeneInSamples().stream()
          .filter(a -> a.getSamples().stream().anyMatch(selectedSamples::contains)).count();
    }
    return getGeneInSamples().size();
  }

  public boolean isRNARankPlottable(GenomicData genomic_data) {
    return ServerConfig.get().getKnowledgeconnector().getPlugins().getR()
        && genomic_data.getType().equals("RNA")
        && genomic_data.getAlterations().get("reference_cohort") != null
        && genomic_data.getAlterations().get("z_score") != null
        && genomic_data.getAlterations().get("fold_change") != null
        && genomic_data.getAlterations().get("rpkm_rank") != null;
  }

  public List<GeneSummary> getFullGeneSummaries() {
    return fullGeneSummaries;
  }

  public void setFullGeneSummaries(
      List<GeneSummary> fullGeneSummaries) {
    this.fullGeneSummaries = fullGeneSummaries;
  }

  public int getNumberVisibleGenes() {
    return getLazyGeneSummary().count(null);
  }

  public LazyDataModel<GeneSummary> getLazyGeneSummary() {
    return lazyGeneSummary;
  }

  public void setLazyGeneSummary(
      LazyDataModel<GeneSummary> lazyGeneSummary) {
    this.lazyGeneSummary = lazyGeneSummary;
  }

  public List<GenomicData> filteredGeneData(GeneSummary gs, List<String> samples) {
    return gs.getGene_data().stream().filter(a -> samples.contains(a.getSample())).sorted().collect(
        Collectors.toList());
  }

  public void filterGeneSummary(List<BiomarkerData> biomarkerFromSource, List<String> samples) {
    if (fullGeneSummaries != null) {
      setLazyGeneSummary(new LazyGeneSummary(getFullGeneSummaries().stream()
          .filter(filterBean.getMBMPredicates(biomarkerFromSource, samples))
          .collect(Collectors.toList())));
    } else {
      setLazyGeneSummary(new LazyGeneSummary(new ArrayList<>()));
    }
  }

  public String getWhiteListingText(GeneSummary gs, List<String> samples) {
    boolean snv = gs.getTypes(samples).stream().anyMatch(a -> a.toLowerCase().contains("snv"));
    boolean indel = gs.getTypes(samples).stream().anyMatch(a -> a.toLowerCase().contains("indel"));
    if (snv && indel) {
      return "SNV: Confidence &lt; 8, Indel: Confidence &lt; 7";
    } else if (snv) {
      return "SNV: Confidence &lt; 8";
    } else if (indel) {
      return "Indel: Confidence &lt; 7";
    } else {
      return "";
    }
  }

  public String getPid() {
    return pid;
  }

  public void setPid(String pid) {
    this.pid = pid;
  }

  private List<String> downloadsAvailable;

  public void setCollapsedGenes(List<String> collapsedGenes) {
    this.collapsedGenes = collapsedGenes;
  }

  public boolean isGeneExpanded(String gene) {
    return getCollapsedGenes().contains(gene);
  }

  public void onRowToggle(ToggleEvent event) {
    GeneSummary gs = (GeneSummary) event.getData();
    openGeneSummary(gs);
    String gene = gs.getGene();
    if (getCollapsedGenes().contains(gene)) {
      getCollapsedGenes().remove(gene);
    } else {
      getCollapsedGenes().add(gene);
    }
  }

  public ColumnController getColumnController() {
    return columnController;
  }

  public void setColumnController(
      ColumnController columnController) {
    this.columnController = columnController;
  }

  public boolean showScore() {
    return ServerConfig.get().getKnowledgeconnector().getControl_elements().getGenetic_biomarker()
        .getShow_score();
  }

  @PostConstruct
  public void init() throws Exception {
    KC_ControlElements_Variants gb = ServerConfig.get()
        .getKnowledgeconnector().getControl_elements().getGenetic_biomarker();
    this.columnController = new ColumnController(gb.getShow_sample(), gb.getShow_score(),
        gb.getShow_evidence_level(),
        gb.getShow_biomarker_characteristics(),
        gb.getShow_knowledge_bases(),
        false,
        false,
        gb.getShow_pathway_info());
    this.dialogValues = new ArrayList<>();
    loadVariants("", new ArrayList<>(), GeneSummaryTypeEnum.LIMITED, new ArrayList<>());

  }

  private List<String> getKnowledgebases() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getKnowledgebases().stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getAlterationTypes() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getTypes(null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getVariantsOnProtein() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getVariant_on_protein(null, null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getVariantsOnGene() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getVariant_on_gene(null, null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getExonicClassifications() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getExonic_classification(null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getVariantClassifications() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getVariant_classification(null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getCNVTypes() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getCnv_types(null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private List<String> getSVTypes() {
    return getFullGeneSummaries() != null ? getFullGeneSummaries().stream()
        .flatMap(a -> a.getSv_type(null).stream()).distinct().sorted().collect(
            Collectors.toList()) : new ArrayList<>();
  }

  private Float_Range getDNAAlleleFrequencyRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getTumor_dna_af(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getRNAAlleleFrequencyRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getTumor_rna_af(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getTCNRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream().flatMap(a -> a.getTcn(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getTCNPloidyRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getTcn_ploidy_ratio(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getFoldchangeRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getFoldchange(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getZScoreRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getZscore(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Float_Range getRNAExpressionRange() {
    if (getFullGeneSummaries() != null) {
      List<BigDecimal> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getExpression(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Float_Range(
          all.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
          all.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO)
      );
    } else {
      return new Float_Range();
    }
  }

  private Integer_Range getEventSizeRange() {
    if (getFullGeneSummaries() != null) {
      List<Integer> all = getFullGeneSummaries().stream()
          .flatMap(a -> a.getEventSizes(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Integer_Range(
          all.stream().min(Comparator.comparing(Integer::intValue)).orElse(0),
          all.stream().max(Comparator.comparing(Integer::intValue)).orElse(0)
      );
    } else {
      return new Integer_Range();
    }
  }

  private Integer_Range getReadsRange() {
    if (getFullGeneSummaries() != null) {
      List<Integer> all = getFullGeneSummaries().stream().flatMap(a -> a.getReads(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Integer_Range(
          all.stream().min(Comparator.comparing(Integer::intValue)).orElse(0),
          all.stream().max(Comparator.comparing(Integer::intValue)).orElse(0)
      );
    } else {
      return new Integer_Range();
    }
  }

  private Integer_Range getRankRange() {
    if (getFullGeneSummaries() != null) {
      List<Integer> all = getFullGeneSummaries().stream().flatMap(a -> a.getRank(null).stream())
          .distinct().sorted().collect(Collectors.toList());
      return new Integer_Range(
          all.stream().min(Comparator.comparing(Integer::intValue)).orElse(0),
          all.stream().max(Comparator.comparing(Integer::intValue)).orElse(0)
      );
    } else {
      return new Integer_Range();
    }
  }

  private Map<String, List<String>> getBasketGenesByPID(String pid) {
    if (getFullGeneSummaries() != null && pid != null && !pid.isEmpty()) {
      Map<String, List<String>> map = new HashMap<>();
      for (Tuple<String, String> entry : genomicDataCaller.getBasketGenes(pid)) {
        if (!map.containsKey(entry.getX())) {
          map.put(entry.getX(), new ArrayList<>());
        }
        map.get(entry.getX()).add(entry.getY());
      }
      return map;
    } else {
      return new HashMap<>();
    }
  }

  private List<String> getChromosomes() {
    List<String> chromosomes = new ArrayList<>();
    chromosomes.add("");
    if (getFullGeneSummaries() != null) {
      chromosomes.addAll(getFullGeneSummaries().stream()
          .flatMap(a -> a.getPositions(null).stream().map(
              Position::getChromosome)).distinct()
          .sorted(new ChromosomeComparator())
          .collect(
              Collectors.toList()));
    }
    return chromosomes;
  }

  private Map<String, List<String>> basketGenes;

  public List<String> getCollapsedGenes() {
    if (collapsedGenes == null) {
      setCollapsedGenes(new ArrayList<>());
    }
    return collapsedGenes;
  }

  public void loadVariants(String pid, List<BiomarkerData> biomarker, GeneSummaryTypeEnum gs_type,
      List<String> samples)
      throws ESRException {
    try {
      this.currentGeneSummary = null;
      this.currentAlterationId = null;
      this.selectedGene = null;
      this.selectedGeneSummary = null;
      setCollapsedGenes(null);
      this.pid = pid;
      this.type = gs_type;
      if (pid != null && !pid.isEmpty()) {
        CompletableFuture<List<GeneSummary>> geneSummaryCompletableFuture = CompletableFuture.supplyAsync(
            () -> genomicDataCaller.getGeneSummary(pid, gs_type));
        CompletableFuture<List<GeneInSamples>> geneNumberCompletableFuture = CompletableFuture.supplyAsync(
            () -> genomicDataCaller.getGeneInSamples(pid));
        CompletableFuture<Void> allInitialDoneFuture = CompletableFuture.allOf(
            geneSummaryCompletableFuture, geneNumberCompletableFuture);
        allInitialDoneFuture.get();
        setFullGeneSummaries(geneSummaryCompletableFuture.get());
        setGeneInSamples(geneNumberCompletableFuture.get());
      } else {
        setFullGeneSummaries(new ArrayList<>());
        this.geneInSamples = new ArrayList<>();
      }
      CompletableFuture<Map<String, List<String>>> basketgenes = CompletableFuture.supplyAsync(
          () -> getBasketGenesByPID(pid));
      CompletableFuture<List<String>> hasDownloadsCheck = CompletableFuture.supplyAsync(
          () -> hasDownloadsCheck(pid));
      CompletableFuture<Position> defaultPosition = CompletableFuture.supplyAsync(
          this::getDefaultPosition);
      CompletableFuture<List<String>> alteration_types = CompletableFuture.supplyAsync(
          this::getAlterationTypes);
      CompletableFuture<List<String>> knowledgebases = CompletableFuture.supplyAsync(
          this::getKnowledgebases);
      CompletableFuture<List<String>> chromosomes = CompletableFuture.supplyAsync(
          this::getChromosomes);
      CompletableFuture<List<String>> variantsOnProtein = CompletableFuture.supplyAsync(
          this::getVariantsOnProtein);
      CompletableFuture<List<String>> variantsOnGene = CompletableFuture.supplyAsync(
          this::getVariantsOnGene);
      CompletableFuture<List<String>> exonicClassifications = CompletableFuture.supplyAsync(
          this::getExonicClassifications);
      CompletableFuture<List<String>> variantClassifications = CompletableFuture.supplyAsync(
          this::getVariantClassifications);
      CompletableFuture<List<String>> cnvTypes = CompletableFuture.supplyAsync(this::getCNVTypes);
      CompletableFuture<List<String>> svTypes = CompletableFuture.supplyAsync(this::getSVTypes);
      CompletableFuture<Float_Range> dnaAlleleFrequencyRange = CompletableFuture.supplyAsync(
          this::getDNAAlleleFrequencyRange);
      CompletableFuture<Float_Range> rnaAlleleFrequencyRange = CompletableFuture.supplyAsync(
          this::getRNAAlleleFrequencyRange);
      CompletableFuture<Float_Range> tcnRange = CompletableFuture.supplyAsync(this::getTCNRange);
      CompletableFuture<Float_Range> tcnPloidyRange = CompletableFuture.supplyAsync(
          this::getTCNPloidyRange);
      CompletableFuture<Integer_Range> eventSizeRange = CompletableFuture.supplyAsync(
          this::getEventSizeRange);
      CompletableFuture<Integer_Range> readsRange = CompletableFuture.supplyAsync(
          this::getReadsRange);
      CompletableFuture<Float_Range> foldchangeRange = CompletableFuture.supplyAsync(
          this::getFoldchangeRange);
      CompletableFuture<Integer_Range> rankRange = CompletableFuture.supplyAsync(
          this::getRankRange);
      CompletableFuture<Float_Range> zScoreRange = CompletableFuture.supplyAsync(
          this::getZScoreRange);
      CompletableFuture<Float_Range> expressionRange = CompletableFuture.supplyAsync(
          this::getRNAExpressionRange);
      CompletableFuture<Void> defaultFilterDoneFuture = CompletableFuture.allOf(basketgenes,
          defaultPosition, knowledgebases, chromosomes, variantsOnProtein, variantsOnGene,
          exonicClassifications, variantClassifications,
          dnaAlleleFrequencyRange, rnaAlleleFrequencyRange,
          cnvTypes, svTypes, tcnRange, tcnPloidyRange, eventSizeRange, readsRange, foldchangeRange,
          rankRange, zScoreRange, expressionRange, alteration_types
      );
      defaultFilterDoneFuture.get();
      CompletableFuture<Void> hasDownloadsCheckFuture = CompletableFuture.allOf(hasDownloadsCheck);
      hasDownloadsCheckFuture.get();
      setDownloadsAvailable(hasDownloadsCheck.get());
      filterBean.initMBMConditions(basketgenes.get());
      setBasketGenes(basketgenes.get());
      filterBean.initMBMFilter(defaultPosition.get(), alteration_types.get(), knowledgebases.get(),
          chromosomes.get(),
          variantsOnProtein.get(),
          variantsOnGene.get(), exonicClassifications.get(), variantClassifications.get(),
          dnaAlleleFrequencyRange.get(), rnaAlleleFrequencyRange.get(), cnvTypes.get(),
          svTypes.get(),
          tcnRange.get(), tcnPloidyRange.get(), eventSizeRange.get(), readsRange.get(),
          foldchangeRange.get(), rankRange.get(), zScoreRange.get(),
          expressionRange.get());
      filterGeneSummary(biomarker, samples);
    } catch (Exception e) {
      throw new ESRException("Error loading variants.", e);
    }
  }

  public List<String> getDownloadsAvailable() {
    return downloadsAvailable;
  }

  public void setDownloadsAvailable(List<String> downloadsAvailable) {
    this.downloadsAvailable = downloadsAvailable;
  }

  public List<String> hasDownloadsCheck(String pid) {
    return pid != null && !pid.isEmpty() ? genomicDataCaller.getDownloadNames(pid)
        : new ArrayList<>();
  }

  public Map<String, List<String>> getBasketGenes() {
    return basketGenes;
  }

  public StreamedContent getStreamedContentForFile(String name) {
    MBMFile file = genomicDataCaller.getMBMFile(name);
    ByteArrayInputStream s = new ByteArrayInputStream(file.getFile());
    return DefaultStreamedContent.builder()
        .contentType(file.getFile_type())
        .name(file.getFile_name())
        .stream(() -> s)
        .build();
  }

  public void setBasketGenes(Map<String, List<String>> basketGenes) {
    this.basketGenes = basketGenes;
  }

  public boolean isBasketGene(List<String> sample, String gene) {
    return sample.stream().anyMatch(
        a -> getBasketGenes().get(a) != null && getBasketGenes().get(a).stream()
            .anyMatch(b -> b.equals(gene)));
  }

  private Position getDefaultPosition() {
    return getFullGeneSummaries() != null ? new Position("",
        getFullGeneSummaries().stream().map(a -> a.getDefaultPosition(a.getSamples())
            .getStart_position()).min(Comparator.comparing(Integer::intValue)).orElse(0),
        getFullGeneSummaries().stream().map(a -> a.getDefaultPosition(a.getSamples())
            .getEnd_position()).max(Comparator.comparing(Integer::intValue)).orElse(0), "Default")
        : new Position();
  }

  public void openGeneSummary(GeneSummary gs) {
    if (gs != null) {
      if (gs.getGene_data() == null || gs.getGene_data().isEmpty()) {
        gs.setGene_data(genomicDataCaller.getGenomicData(pid, gs.getGene()));
      }
    }
  }

  public void selectGeneSummary(GeneSummary geneSummary) {
    selectedGeneSummary = geneSummary;
    selectedGene = null;
  }

  public void selectGene(GenomicData gene) {
    selectedGene = gene;
    selectedGeneSummary = null;
  }

  public void prepareDialog(String gene, String header, List<String> values) {
    this.dialogHeaderText = gene + " - " + header;
    this.dialogValues = values;
    PrimeFaces.current()
        .executeScript("PF('genomic_biomarker_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void prepareTranscriptsDialog(String gene, String header, List<Transcript> transcripts) {
    this.dialogHeaderText = gene + " - " + header;
    List<String> values = new ArrayList<>();
    for (Transcript t : transcripts) {
      values.add(t.getTranscript()
          + (t.getTranscript_version() != null ? "." + t.getTranscript_version() : "")
          + (t.getExon() != null ? ":exon" + t.getExon() : "")
          + (t.getVariant_on_gene() != null ? ":c." + t.getVariant_on_gene() : "")
          + (t.getVariant_on_protein() != null ? ":p." + t.getVariant_on_protein() : "")
          + (t.getTsl() != null ? ":tsl." + t.getTsl() : "")
          + (t.getBp_length() != null ? ":bp_length." + t.getBp_length() : "")
          + (t.getBp_length() != null ? ":biotype." + t.getBiotype() : "")
      );
    }
    this.dialogValues = values;
    PrimeFaces.current()
        .executeScript("PF('genomic_biomarker_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void prepareGeneParameterDialog(GenomicData genomicData, String type) {
    this.dialogHeaderText = genomicData.getGene() + " - " + type;
    this.dialogValues = genomicData.getValues();
    PrimeFaces.current()
        .executeScript("PF('genomic_biomarker_dialog').show();PF('blockUIWidget').unblock();");
  }

  public void prepareGenePartnerDialog(GenomicData genomicData, String type) {
    this.dialogHeaderText =
        genomicData.getGene() + " - " + type + " - gene partner";
    this.dialogValues = genomicData.getGene_partner();
    PrimeFaces.current()
        .executeScript("PF('genomic_biomarker_dialog').show();PF('blockUIWidget').unblock();");
  }


  public Integer getRna_r_plot_rank() {
    return rna_r_plot_rank;
  }

  public void setRna_r_plot_rank(Integer rna_r_plot_rank) {
    this.rna_r_plot_rank = rna_r_plot_rank;
  }

  public float getRna_r_plot_rpkm() {
    return rna_r_plot_rpkm;
  }

  public void setRna_r_plot_rpkm(float rna_r_plot_rpkm) {
    this.rna_r_plot_rpkm = rna_r_plot_rpkm;
  }

  public String getRna_r_plot_pid() {
    return rna_r_plot_pid;
  }

  public void setRna_r_plot_pid(String rna_r_plot_pid) {
    this.rna_r_plot_pid = rna_r_plot_pid;
  }

  public String getRna_r_plot_cohort() {
    return rna_r_plot_cohort;
  }

  public void setRna_r_plot_cohort(String rna_r_plot_cohort) {
    this.rna_r_plot_cohort = rna_r_plot_cohort;
  }

  public String getRna_r_plot_gene() {
    return rna_r_plot_gene;
  }

  public void setRna_r_plot_gene(String rna_r_plot_gene) {
    this.rna_r_plot_gene = rna_r_plot_gene;
  }

  public void prepareRNARPlotDialog(GenomicData genomic_data) {
    this.rna_r_plot_pid = genomic_data.getSample();
    this.rna_r_plot_rpkm = genomic_data.getExpression().floatValue();
    this.rna_r_plot_rank = genomic_data.getRank();
    this.rna_r_plot_cohort = genomic_data.getReference_cohort();
    this.rna_r_plot_gene = genomic_data.getGene();
    PrimeFaces.current()
        .executeScript("PF('rna_r_plot_dialog').show();PF('blockUIWidget').unblock();");
  }

  public boolean isVarsomeUsable(String type) {
    return
        (type.equals("SNV") || type.equals("Indel") || type.equals("Indel Germline") || type.equals(
            "SNV Germline") || type.equals("gSmVs")) &&
            ServerConfig.get().getKnowledgeconnector().getPlugins().getVarsome() != null ?
            ServerConfig.get().getKnowledgeconnector().getPlugins().getVarsome() : false;
  }

  public String getVarsomeLink(JsonObject alterations) {
    return (alterations != null && alterations.get("chrom") != null
        && alterations.get("position") != null && alterations.get("base_ref") != null
        && alterations.get("base_alt") != null) ?
        "https://varsome.com/variant/hg19/" + alterations.get("chrom").getAsString() + "%20"
            + alterations.get("position").getAsString() + "%20" + alterations.get("base_ref")
            .getAsString() + "%20" + alterations.get("base_alt").getAsString()
            + "?annotation-mode=germline"
        : "https://varsome.com/";
  }

  public String getRNARPlotLink() {
    return ServerConfig.get().getKnowledgeconnector().getLinks().getRserver().getUrl().toString()
        + "rnarank/?pid="
        + getRna_r_plot_pid() + "&pid_value=" + getRna_r_plot_rpkm() + "&gene="
        + getRna_r_plot_gene() + "&cohort=" + getRna_r_plot_cohort();
  }

  public GeneSummary getSelectedGeneSummary() {
    return selectedGeneSummary;
  }

  public void setSelectedGeneSummary(GeneSummary selectedGeneSummary) {
    this.selectedGeneSummary = selectedGeneSummary;
  }

  public GenomicData getSelectedGene() {
    return selectedGene;
  }

  public void setSelectedGene(GenomicData selectedGene) {
    this.selectedGene = selectedGene;
  }

  public String getDialogHeaderText() {
    return dialogHeaderText;
  }

  public void setDialogHeaderText(String dialogHeader) {
    this.dialogHeaderText = dialogHeader;
  }

  public List<String> getDialogValues() {
    return dialogValues;
  }

  public void setDialogValues(List<String> dialogValues) {
    this.dialogValues = dialogValues;
  }

  public GeneSummary getCurrentGeneSummary() {
    return currentGeneSummary;
  }

  public void setCurrentGeneSummary(GeneSummary currentGeneSummary) {
    this.currentGeneSummary = currentGeneSummary;
    if (currentGeneSummary != null) {
      if (currentGeneSummary.getGene_data() == null
          || currentGeneSummary.getGene_data().isEmpty()) {
        currentGeneSummary.setGene_data(
            genomicDataCaller.getGenomicData(pid, currentGeneSummary.getGene()));
      }
    }
  }

  public String getCurrentAlterationId() {
    return currentAlterationId;
  }

  public void setCurrentAlterationId(String currentAlterationId) {
    this.currentAlterationId = currentAlterationId;
  }
}

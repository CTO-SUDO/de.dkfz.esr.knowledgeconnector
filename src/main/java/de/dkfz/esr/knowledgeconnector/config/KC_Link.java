package de.dkfz.esr.knowledgeconnector.config;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import de.dkfz.esr.json_library.GsonClass;
import de.dkfz.esr.json_library.datetransformer.URLDeserializer;
import de.dkfz.esr.json_library.datetransformer.URLSerializer;
import java.net.URL;

public class KC_Link extends GsonClass {

  private Boolean use_proxy;
  @JsonSerialize(using = URLSerializer.class)
  @JsonDeserialize(using = URLDeserializer.class)
  private URL url;

  public KC_Link(Boolean use_proxy, URL url) {
    this.use_proxy = use_proxy;
    this.url = url;
  }

  public KC_Link() {
  }

  public Boolean getUse_proxy() {
    return use_proxy;
  }

  public void setUse_proxy(Boolean use_proxy) {
    this.use_proxy = use_proxy;
  }

  public URL getUrl() {
    return url;
  }

  public void setUrl(URL url) {
    this.url = url;
  }

}

package de.dkfz.esr.knowledgeconnector.config;

import de.dkfz.esr.transmissionlibrary.config.EMailService;
import java.util.List;

public class KC_EMailService extends EMailService {

  private Boolean show_color_code;

  public KC_EMailService(String host, String smtp_port, String from, String to,
      List<String> reply_addresses, Boolean show_color_code, List<String> defaultRecipients) {
    super(host, smtp_port, from, to, reply_addresses);
    this.defaultRecipients = defaultRecipients;
    this.show_color_code = show_color_code;
  }

  public Boolean getShow_color_code() {
    return show_color_code;
  }

  private List<String> defaultRecipients;

  public KC_EMailService() {
    super();
  }

  public void setShow_color_code(Boolean show_color_code) {
    this.show_color_code = show_color_code;
  }

  public List<String> getDefaultRecipients() {
    return defaultRecipients;
  }

  public void setDefaultRecipients(List<String> defaultRecipients) {
    this.defaultRecipients = defaultRecipients;
  }
}

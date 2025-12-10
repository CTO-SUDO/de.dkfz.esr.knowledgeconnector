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
function startDownload() {
  PF('blockUIWidget').block();
}

function stopDownload() {
  PF('blockUIWidget').unblock()
}

function errorConnection() {
  PF('blockUIWidget').unblock();
  alert(
      'An error occurred while communicating with the server. Please try again later or contact the administrators.');
}

function clickButtonOnEnter(event, button_id) {
  event = event || window.event;
  if (event.keyCode === 13) {
    event.preventDefault();
    $('[id$=' + button_id + ']').click();
  }
}

function getWidgetVarById(id) {
  for (var propertyName in PrimeFaces.widgets) {
    var widget = PrimeFaces.widgets[propertyName];
    if (widget.id === id) {
      return widget;
    }
  }
}

function scrollToElement(elementClass, coordinate) {
  $(elementClass).animate({scrollTop: coordinate}, 500);
}

$(document).ready(function () {

  if (PrimeFaces.widget.SelectOneMenu) {
    PrimeFaces.widget.SelectOneMenu.prototype.alignPanelWidth = function () {
      //align panel and container
      if (!this.panelWidthAdjusted) {
        var jqWidth = this.jq.outerWidth();
        this.panel.width(jqWidth);
        this.panelWidthAdjusted = true;
      }
    }
  }

  PrimeFaces.locales ['de'] = {
    closeText: 'Schließen',
    prevText: 'Zurück',
    nextText: 'Weiter',
    monthNames: ['Januar', 'Februar', 'März', 'April', 'Mai', 'Juni', 'Juli',
      'August', 'September', 'Oktober', 'November', 'Dezember'],
    monthNamesShort: ['Jan', 'Feb', 'Mär', 'Apr', 'Mai', 'Jun', 'Jul', 'Aug',
      'Sep', 'Okt', 'Nov', 'Dez'],
    dayNames: ['Sonntag', 'Montag', 'Dienstag', 'Mittwoch', 'Donnerstag',
      'Freitag', 'Samstag'],
    dayNamesShort: ['Son', 'Mon', 'Die', 'Mit', 'Don', 'Fre', 'Sam'],
    dayNamesMin: ['S', 'M', 'D', 'M ', 'D', 'F ', 'S'],
    weekHeader: 'Woche',
    firstDay: 1,
    isRTL: false,
    showMonthAfterYear: false,
    yearSuffix: '',
    timeOnlyTitle: 'Nur Zeit',
    timeText: 'Zeit',
    hourText: 'Stunde',
    minuteText: 'Minute',
    secondText: 'Sekunde',
    currentText: 'Aktuelles Datum',
    ampm: false,
    month: 'Monat',
    week: 'Woche',
    day: 'Tag',
    allDayText: 'Ganzer Tag'
  };

  window.onbeforeunload = function (e) {
    localStorage.setItem('scrollpos', window.scrollY);
  };

  history.pushState(null, document.title, location.href);
  window.addEventListener('popstate', function (event) {
    history.pushState(null, document.title, location.href);
    alert(
        'Please use the controls on the web interface for navigation. Thank you.');
  });

  /**
   * Set scroll-position to current position after reloading page, due to button-click.
   */
  document.addEventListener("DOMContentLoaded", function (event) {
    var scrollpos = localStorage.getItem('scrollpos');
    if (scrollpos) {
      window.scrollTo(0, scrollpos);
    }
  });

  $('.scrolltopLink').click(function () {
    scrollToElement('.main_content', 0)
  });

  $('.main_content').scroll(function () {
    var y = $(this).scrollTop();
    if (y > 100) {
      $('.scrolltopLink')
      .css("display", "flex")
      .hide().fadeIn();
    } else {
      $('.scrolltopLink').fadeOut();
    }
  });
});
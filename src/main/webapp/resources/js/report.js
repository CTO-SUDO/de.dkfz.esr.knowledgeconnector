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

function downloadURL(data, fileName){
  const a = document.createElement('a');
  a.href = data;
  a.download = fileName;
  document.body.appendChild(a);
  a.style = 'display: none';
  a.click();
  a.remove();
}

function saveDataToFile(data, fileName, mimeType){
  const blob = new Blob([data], { type: mimeType });
  const url = window.URL.createObjectURL(blob);
  downloadURL(url, fileName, mimeType);
  setTimeout(() => {
    window.URL.revokeObjectURL(url);
  }, 1000);
}

export async function generateReport(file, output) {
  var byteString = atob(file);
  var ab = new ArrayBuffer(byteString.length);
  var ia = new Uint8Array(ab);
  for (var i = 0; i < byteString.length; i++) {
    ia[i] = byteString.charCodeAt(i);
  }
  const template = new Blob([ab], {type: 'application/octet-stream'});
  var firstname = $("[id$='firstName']")[0].value;
  if (firstname == null || firstname === "") {
    firstname = "var_first_name";
  }
  var lastname = $("[id$='lastName']")[0].value;
  if (lastname == null || lastname === "") {
    lastname = "var_last_name";
  }
  var question = "Therapeutisch oder humangenetisch relevante genetische Veränderungen?";

  const report = await createReport({
    template,
    data: {
      patient: {
        firstname: firstname,
        lastname: lastname,
        birthdate: $("[id$='presentation_dob']")[0].innerText,
      },
      complex_therapies: JSON.parse(
          $("[id$='complex_therapies']")[0].value),
      question: question,
      snv: $("[id$='report_snv']")[0] != null ? $(
          "[id$='report_snv']")[0].value :$("[id$='presentation_snv']")[0] != null ?
          $("[id$='presentation_snv']")[0].innerText : "NA",
      indel: $("[id$='report_indel']")[0] != null ? $(
          "[id$='report_indel']")[0].value :$("[id$='presentation_indel']")[0] != null ?
      $("[id$='presentation_indel']")[0].innerText : "NA",
      tumorboard: {date: $("[id$='tumorboard_date']")[0].innerText},
      physician: $("[id$='physician']")[0].value,
      diagnosis: $("[id$='reportDiagnosis']")[0].value,
      morphology: $("[id$='reportMorphologies']")[0].value,
      topology: $("[id$='reportTopologies']")[0].value,
      analysis: $("[id$='reportAnalysis']")[0].value,
      recommendation:{othernotes: $("[id$='reportAdditionalInformation']")[0].value},
      reportcomment: $("[id$='reportComment']")[0].value,
      suggestions: JSON.parse(
          $("[id$='reportSuggestions']")[0].value),
      trials: JSON.parse(
          $("[id$='trials']")[0].value),
      reportPrognosticBiomarkers: JSON.parse(
          $("[id$='reportPrognosticBiomarkers']")[0].value),
      reportDiagnosticBiomarkers: JSON.parse(
          $("[id$='reportDiagnosticBiomarkers']")[0].value),
      germlines: $("[id$='reportGermLines']")[0] != null ? JSON.parse(
          $("[id$='reportGermLines']")[0].value) : "",
      sample: $("[id$='reportSample_input']")[0] != null ? $(
          "[id$='reportSample_input']")[0].value : $(
          "[id$='presentation_sample']")[0] != null ? $(
          "[id$='presentation_sample']")[0].innerText : "",
      purity: $("[id$='reportPurity']")[0] != null ? $(
          "[id$='reportPurity']")[0].innerText : $(
          "[id$='presentation_purity']")[0] != null ? $(
          "[id$='presentation_purity']")[0].innerText : "",
      ploidy: $("[id$='reportPloidy']")[0] != null ? $(
          "[id$='reportPloidy']")[0].innerText : $(
          "[id$='presentation_ploidy']")[0] != null ? $(
          "[id$='presentation_ploidy']")[0].innerText : "",
      tmb: $("[id$='reportTMB']")[0] != null ? $(
          "[id$='reportTMB']")[0].innerText : $("[id$='presentation_tmb']")[0]
      != null ? $("[id$='presentation_tmb']")[0].innerText : "",
      lst: $("[id$='reportLST']")[0] != null ? $(
          "[id$='reportLST']")[0].innerText : $("[id$='presentationLST']")[0]
      != null ? $("[id$='presentationLST']")[0].innerText : "",
      tai: $("[id$='reportTAI']")[0] != null ? $(
          "[id$='reportTAI']")[0].innerText : $("[id$='presentationTAI']")[0]
      != null ? $("[id$='presentationTAI']")[0].innerText : "",
      hrd: $("[id$='reportHRD']")[0] != null ? $(
          "[id$='reportHRD']")[0].innerText : $("[id$='presentation_hrd']")[0]
      != null ? $("[id$='presentation_hrd']")[0].innerText : "",
      therapy: $("[id$='reportTherapies']")[0].value,
      applicant: $("[id$='reportApplicant']")[0].value,
      diagnostics: JSON.parse(
          $("[id$='diagnostics']")[0].value),
      participants: participants
    },
    cmdDelimiter: ['{', '}'],
  });

  await saveDataToFile(
      report,
      output,
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
  );

// Load the user-provided file into an ArrayBuffer
  const readFileIntoArrayBuffer = fd =>
      new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onerror = reject;
        reader.onload = () => {
          resolve(reader.result);
        };
        reader.readAsArrayBuffer(fd);
      });

  PF('blockUIWidget').unblock();
}
/*
 * SPDX-FileCopyrightText: Copyright (c) 2026 SPDX contributors
 * SPDX-FileType: SOURCE
 * SPDX-License-Identifier: Apache-2.0
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.spdx.example;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;

import org.spdx.core.InvalidSPDXAnalysisException;
import org.spdx.library.LicenseInfoFactory;
import org.spdx.library.SpdxModelFactory;
import org.spdx.library.model.v2.SpdxConstantsCompatV2;
import org.spdx.library.model.v2.SpdxDocument;
import org.spdx.library.model.v2.SpdxFile;
import org.spdx.library.model.v2.Version;
import org.spdx.library.model.v2.enumerations.ChecksumAlgorithm;
import org.spdx.library.model.v2.license.AnyLicenseInfo;
import org.spdx.storage.IModelStore;
import org.spdx.storage.simple.InMemSpdxStore;
import org.spdx.utility.compare.SpdxCompareException;
import org.spdx.utility.compare.SpdxComparer;

/**
 * Example which compares two SPDX spec version 2 documents using the {@link SpdxComparer}
 * <p>
 * NOTE: Snippets from this file are used in the GETTING_STARTED.md file - any changes to this file
 * should update the GETTING_STARTED.md file
 */
public class SpdxCompareExample {

    /**
     * Creates a minimal SPDX document describing a single file
     * @param modelStore store to create the document in
     * @param documentUri unique URI for the document
     * @param fileLicense license expression for the concluded license of the file
     * @return the SPDX document
     * @throws InvalidSPDXAnalysisException on errors creating the document
     */
    public static SpdxDocument createDocument(IModelStore modelStore, String documentUri, String fileLicense) throws InvalidSPDXAnalysisException {
        SpdxModelFactory.init();
        SpdxDocument document = new SpdxDocument(modelStore, documentUri, null, true);
        document.setCreationInfo(document.createCreationInfo(
                Collections.singletonList("Tool: SpdxCompareExample"),
                new SimpleDateFormat(SpdxConstantsCompatV2.SPDX_DATE_FORMAT).format(new Date())));
        document.setSpecVersion(Version.CURRENT_SPDX_VERSION);
        document.setName("Example document");
        document.setDataLicense(LicenseInfoFactory.parseSPDXLicenseStringCompatV2("CC0-1.0", modelStore, documentUri, null));
        AnyLicenseInfo license = LicenseInfoFactory.parseSPDXLicenseStringCompatV2(fileLicense, modelStore, documentUri, null);
        SpdxFile file = document.createSpdxFile(
                SpdxConstantsCompatV2.SPDX_ELEMENT_REF_PRENUM + "file1",
                "./src/main.c",
                license,
                Collections.singletonList(license),
                "Copyright Example Org",
                document.createChecksum(ChecksumAlgorithm.SHA1, "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12"))
                .build();
        document.getDocumentDescribes().add(file);
        return document;
    }

    /**
     * Compares two SPDX documents
     * @param documentA first SPDX document
     * @param documentB second SPDX document
     * @return a comparer holding the results of the comparison
     * @throws InvalidSPDXAnalysisException on errors reading the documents
     * @throws SpdxCompareException on errors comparing the documents
     */
    public static SpdxComparer compareDocuments(SpdxDocument documentA, SpdxDocument documentB) throws InvalidSPDXAnalysisException, SpdxCompareException {
        SpdxComparer comparer = new SpdxComparer();
        // The comparer can compare any number of documents - documents are referenced by their index in the
        // order they were passed in
        comparer.compare(documentA, documentB);
        return comparer;
    }

    /**
     * Compares two SPDX documents which describe the same file with a different concluded license
     * @return a comparer holding the results of the comparison
     * @throws InvalidSPDXAnalysisException on errors creating or reading the documents
     * @throws SpdxCompareException on errors comparing the documents
     */
    public static SpdxComparer compareDocumentsWithDifferentFileLicense() throws InvalidSPDXAnalysisException, SpdxCompareException {
        // Documents can be in the same or different model stores
        InMemSpdxStore modelStore = new InMemSpdxStore();
        SpdxDocument documentA = createDocument(modelStore,
                "https://org.spdx.spdxdata/compare-example-a-1c4e9f52-6d3b-4a1e-9b8f-2f3c5d7e8a90", "Apache-2.0");
        SpdxDocument documentB = createDocument(modelStore,
                "https://org.spdx.spdxdata/compare-example-b-8b2d4f61-3a7c-4e5d-a1b9-0c6e8f2d4b37", "MIT");
        SpdxComparer comparer = compareDocuments(documentA, documentB);
        // isDifferenceFound() is true if any difference was found between any of the documents
        if (comparer.isDifferenceFound()) {
            // Files are matched by file name.  getFileDifferences(0, 1) returns files present in both
            // documents with different properties, getUniqueFiles(0, 1) returns the files only in document 0.
            comparer.getFileDifferences(0, 1).forEach(diff ->
                    System.out.printf("File %s: concluded license %s vs %s%n", diff.getFileName(),
                            diff.getConcludedLicenseA(), diff.getConcludedLicenseB()));
        }
        return comparer;
    }
}

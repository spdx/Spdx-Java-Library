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

import java.util.List;

import junit.framework.TestCase;
import org.spdx.library.model.v2.SpdxDocument;
import org.spdx.storage.simple.InMemSpdxStore;
import org.spdx.utility.compare.SpdxComparer;
import org.spdx.utility.compare.SpdxFileDifference;

public class SpdxCompareExampleTest extends TestCase {

    public void testCreateDocument() throws Exception {
        SpdxDocument document = SpdxCompareExample.createDocument(new InMemSpdxStore(),
                "https://org.spdx.spdxdata/compare-example-test-4f1c2b3a", "Apache-2.0");
        assertTrue(document.verify().isEmpty());
    }

    public void testCompareDocumentsWithDifferentFileLicense() throws Exception {
        SpdxComparer comparer = SpdxCompareExample.compareDocumentsWithDifferentFileLicense();
        assertTrue(comparer.isDifferenceFound());
        assertFalse(comparer.isFilesEquals());
        assertTrue(comparer.getUniqueFiles(0, 1).isEmpty());
        List<SpdxFileDifference> differences = comparer.getFileDifferences(0, 1);
        assertEquals(1, differences.size());
        assertFalse(differences.get(0).isConcludedLicenseEquals());
        assertEquals("Apache-2.0", differences.get(0).getConcludedLicenseA());
        assertEquals("MIT", differences.get(0).getConcludedLicenseB());
    }

    public void testCompareEquivalentDocuments() throws Exception {
        InMemSpdxStore modelStore = new InMemSpdxStore();
        SpdxDocument documentA = SpdxCompareExample.createDocument(modelStore,
                "https://org.spdx.spdxdata/compare-example-test-a-7d2e", "Apache-2.0");
        SpdxDocument documentB = SpdxCompareExample.createDocument(modelStore,
                "https://org.spdx.spdxdata/compare-example-test-b-9e3f", "Apache-2.0");
        SpdxComparer comparer = SpdxCompareExample.compareDocuments(documentA, documentB);
        assertTrue(comparer.isFilesEquals());
        assertTrue(comparer.getFileDifferences(0, 1).isEmpty());
    }
}

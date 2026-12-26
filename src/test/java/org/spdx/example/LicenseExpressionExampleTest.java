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
import org.spdx.core.InvalidSPDXAnalysisException;
import org.spdx.library.model.v2.license.InvalidLicenseStringException;
import org.spdx.library.model.v3_0_1.expandedlicensing.ConjunctiveLicenseSet;
import org.spdx.library.model.v3_0_1.expandedlicensing.DisjunctiveLicenseSet;
import org.spdx.library.model.v3_0_1.expandedlicensing.ListedLicense;
import org.spdx.library.model.v3_0_1.expandedlicensing.WithAdditionOperator;
import org.spdx.library.model.v3_0_1.simplelicensing.AnyLicenseInfo;

public class LicenseExpressionExampleTest extends TestCase {

    public void testParseLicenseExpression() throws InvalidSPDXAnalysisException {
        AnyLicenseInfo result = LicenseExpressionExample.parseLicenseExpression(
                "Apache-2.0 OR (MIT AND GPL-2.0-only WITH Classpath-exception-2.0)");
        assertTrue(result instanceof DisjunctiveLicenseSet);
        assertTrue(result.verify().isEmpty());
    }

    public void testParseInvalidLicenseExpression() throws InvalidSPDXAnalysisException {
        try {
            LicenseExpressionExample.parseLicenseExpression("MIT AND AND Apache-2.0");
            fail("Expected an invalid license string exception");
        } catch (InvalidLicenseStringException e) {
            // expected
        }
    }

    public void testGetTopLevelMembers() throws InvalidSPDXAnalysisException {
        AnyLicenseInfo license = LicenseExpressionExample.parseLicenseExpression(
                "MIT AND GPL-2.0-only WITH Classpath-exception-2.0");
        assertTrue(license instanceof ConjunctiveLicenseSet);
        List<AnyLicenseInfo> members = LicenseExpressionExample.getTopLevelMembers(license);
        assertEquals(2, members.size());
        assertTrue(members.stream().anyMatch(m -> m instanceof ListedLicense));
        assertTrue(members.stream().anyMatch(m -> m instanceof WithAdditionOperator));

        AnyLicenseInfo single = LicenseExpressionExample.parseLicenseExpression("MIT");
        assertEquals(1, LicenseExpressionExample.getTopLevelMembers(single).size());
    }

    public void testGetListedLicenseName() throws InvalidSPDXAnalysisException {
        assertEquals("Apache License 2.0", LicenseExpressionExample.getListedLicenseName("Apache-2.0"));
        assertNull(LicenseExpressionExample.getListedLicenseName("LicenseRef-not-listed"));
    }

    public void testIsEquivalent() throws Exception {
        assertTrue(LicenseExpressionExample.isEquivalent("MIT AND Apache-2.0", "Apache-2.0 AND MIT"));
        assertFalse(LicenseExpressionExample.isEquivalent("MIT AND Apache-2.0", "MIT OR Apache-2.0"));
    }
}

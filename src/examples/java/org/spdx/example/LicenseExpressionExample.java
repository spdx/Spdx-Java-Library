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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.spdx.core.InvalidSPDXAnalysisException;
import org.spdx.library.LicenseInfoFactory;
import org.spdx.library.SpdxModelFactory;
import org.spdx.library.model.v2.license.InvalidLicenseStringException;
import org.spdx.library.model.v3_0_1.expandedlicensing.ConjunctiveLicenseSet;
import org.spdx.library.model.v3_0_1.expandedlicensing.DisjunctiveLicenseSet;
import org.spdx.library.model.v3_0_1.expandedlicensing.ListedLicense;
import org.spdx.library.model.v3_0_1.simplelicensing.AnyLicenseInfo;
import org.spdx.library.model.v3_0_1.simplelicensing.InvalidLicenseExpression;
import org.spdx.utility.compare.LicenseCompareHelper;
import org.spdx.utility.compare.SpdxCompareException;

/**
 * Examples for parsing and working with SPDX license expressions using the
 * {@link LicenseInfoFactory}
 * <p>
 * NOTE: Snippets from this file are used in the GETTING_STARTED.md file - any changes to this file
 * should update the GETTING_STARTED.md file
 */
public class LicenseExpressionExample {

    /**
     * Parse a license expression string into an SPDX license model object
     * @param licenseExpression SPDX license expression (e.g. "MIT OR Apache-2.0")
     * @return the parsed license
     * @throws InvalidSPDXAnalysisException if the license string can not be parsed (thrown as the subclass
     * {@link InvalidLicenseStringException}) or on errors creating the license objects
     */
    public static AnyLicenseInfo parseLicenseExpression(String licenseExpression) throws InvalidSPDXAnalysisException {
        // Before executing any of the model class methods, the model versions need to be initialized
        SpdxModelFactory.init();
        // The LicenseInfoFactory parses the expression into a tree of license objects stored in the default model store.
        // Operators become license sets (ConjunctiveLicenseSet for AND, DisjunctiveLicenseSet for OR),
        // WithAdditionOperator for WITH and OrLaterOperator for "+".
        // SPDX listed license IDs are resolved to ListedLicense objects and any other "LicenseRef-" IDs to CustomLicense objects.
        AnyLicenseInfo license = LicenseInfoFactory.parseSPDXLicenseString(licenseExpression);
        // Parsing errors do not throw an exception - an InvalidLicenseExpression is returned with the error message
        if (license instanceof InvalidLicenseExpression) {
            throw new InvalidLicenseStringException(((InvalidLicenseExpression) license).getMessage());
        }
        return license;
    }

    /**
     * Lists the members of the top level AND or OR operator of a license expression
     * @param license parsed license
     * @return the members of the top level license set or a list containing only the license if it is not a set
     * @throws InvalidSPDXAnalysisException on errors reading the license
     */
    public static List<AnyLicenseInfo> getTopLevelMembers(AnyLicenseInfo license) throws InvalidSPDXAnalysisException {
        List<AnyLicenseInfo> retval = new ArrayList<>();
        if (license instanceof ConjunctiveLicenseSet) {
            retval.addAll(((ConjunctiveLicenseSet) license).getMembers());
        } else if (license instanceof DisjunctiveLicenseSet) {
            retval.addAll(((DisjunctiveLicenseSet) license).getMembers());
        } else {
            retval.add(license);
        }
        return retval;
    }

    /**
     * Get the full name of an SPDX listed license
     * @param licenseId SPDX listed license ID (e.g. "Apache-2.0")
     * @return the name of the license, or null if the ID is not on the SPDX license list
     * @throws InvalidSPDXAnalysisException on errors fetching the license
     */
    public static String getListedLicenseName(String licenseId) throws InvalidSPDXAnalysisException {
        SpdxModelFactory.init();
        // The SPDX license list is available through the LicenseInfoFactory
        if (!LicenseInfoFactory.isSpdxListedLicenseId(licenseId)) {
            return null;
        }
        ListedLicense listedLicense = LicenseInfoFactory.getListedLicenseById(licenseId);
        return listedLicense.getName().orElse(null);
    }

    /**
     * Compare two license expressions for equivalence
     * @param expressionA first license expression
     * @param expressionB second license expression
     * @return true if the two expressions are equivalent (e.g. "MIT AND Apache-2.0" and "Apache-2.0 AND MIT")
     * @throws InvalidSPDXAnalysisException on errors parsing the expressions
     * @throws SpdxCompareException on errors comparing the licenses
     */
    public static boolean isEquivalent(String expressionA, String expressionB) throws InvalidSPDXAnalysisException, SpdxCompareException {
        AnyLicenseInfo licenseA = parseLicenseExpression(expressionA);
        AnyLicenseInfo licenseB = parseLicenseExpression(expressionB);
        // LicenseCompareHelper compares license sets without regard to the order of the members.
        // The map can be used to translate custom LicenseRef IDs between different documents - empty here.
        return LicenseCompareHelper.isLicenseEqual(licenseA, licenseB, new HashMap<>());
    }
}

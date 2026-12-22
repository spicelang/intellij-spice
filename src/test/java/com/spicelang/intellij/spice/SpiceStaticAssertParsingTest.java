/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.psi.PsiErrorElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.spicelang.intellij.spice.psi.SpiceStaticAssertStmt;

public class SpiceStaticAssertParsingTest extends BasePlatformTestCase {

    public void testFileLevelAndFunctionBody() {
        PsiFile file = myFixture.configureByText("test.spice", """
                static_assert(sizeof<Header>() == 16l, "Header must be 16 bytes");
                static_assert(square(4) == 16, "square is broken");

                f<int> main() {
                    static_assert(String("hello").getLength() == 5ul, "wrong length");
                    return 0;
                    static_assert(sizeof<int>() <= 8l, "The value does not fit into a slot");
                }
                """);
        assertNull(PsiTreeUtil.findChildOfType(file, PsiErrorElement.class));
        assertEquals(4, PsiTreeUtil.findChildrenOfType(file, SpiceStaticAssertStmt.class).size());
    }

    public void testMessageIsRequired() {
        PsiFile file = myFixture.configureByText("test.spice", "static_assert(true);");
        assertNotNull(PsiTreeUtil.findChildOfType(file, PsiErrorElement.class));
    }
}

/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.execution.filters.Filter;
import com.intellij.grazie.spellcheck.GrazieSpellCheckingInspection;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.spicelang.intellij.spice.run.SpiceCompilerOutputFilter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class SpiceEditorTest extends BasePlatformTestCase {

    private void assertTyping(String before, char typed, String after) {
        myFixture.configureByText("test.spice", before);
        myFixture.type(typed);
        myFixture.checkResult(after);
    }

    public void testInsertClosingQuote() {
        assertTyping("f<int> main() {\n    string s = <caret>\n}", '"', "f<int> main() {\n    string s = \"<caret>\"\n}");
        assertTyping("f<int> main() {\n    char c = <caret>\n}", '\'', "f<int> main() {\n    char c = '<caret>'\n}");
    }

    public void testInsertClosingQuoteBeforeOtherString() {
        assertTyping("f<int> main() {\n    string s = <caret>\n    printf(\"a\");\n}", '"',
                "f<int> main() {\n    string s = \"<caret>\"\n    printf(\"a\");\n}");
    }

    public void testTypeOverClosingQuote() {
        assertTyping("string s = \"a<caret>\";", '"', "string s = \"a\"<caret>;");
        assertTyping("char c = 'a<caret>';", '\'', "char c = 'a'<caret>;");
    }

    public void testNoSecondQuoteForUnclosedString() {
        assertTyping("string s = \"a<caret>", '"', "string s = \"a\"<caret>");
    }

    public void testNoSecondQuoteInComment() {
        assertTyping("// don<caret>", '\'', "// don'<caret>");
    }

    public void testSpellChecking() {
        myFixture.enableInspections(new GrazieSpellCheckingInspection());
        myFixture.configureByText("test.spice", """
                import "std/io/filepth" as qwzx;
                // A <TYPO descr="Typo: In word 'commnt'">commnt</TYPO>
                /* A block <TYPO descr="Typo: In word 'commnt'">commnt</TYPO> */
                f<int> main() {
                    string wrdd = "A <TYPO descr="Typo: In word 'mesage'">mesage</TYPO>\\nnext line";
                }
                """);
        myFixture.checkHighlighting(false, false, true);
    }

    public void testLinksInCompilerOutput() throws IOException {
        File directory = Files.createTempDirectory("spice filter").toRealPath().toFile();
        File source = new File(directory, "main.spice");
        Files.writeString(source.toPath(), "f<int> main() {}\n");
        Filter filter = new SpiceCompilerOutputFilter(getProject(), directory);

        assertLink(filter, "[Error|Semantic] ./main.spice:2:5:\n", "./main.spice:2:5");
        assertLink(filter, "[Error|Parser] ./main.spice:2:13: Parsing failed: Unexpected token ';'\n", "./main.spice:2:13");
        assertLink(filter, "\u001B[33m[Warning] ./main.spice:2:5: Unused variable\u001B[0m\n", "./main.spice:2:5");
        assertLink(filter, "[Error|Lexer] " + source.getPath() + ":1:1: Tokenizing failed\n", source.getPath() + ":1:1");

        assertNull(filter.applyFilter("[Error|Semantic] ./missing.spice:2:5:\n", 40));
        assertNull(filter.applyFilter("[Error|Compiler]:\n", 18));
        assertNull(filter.applyFilter("Wrote ./main.spice:2:5\n", 23));
    }

    private static void assertLink(Filter filter, String line, String linked) {
        // The filter gets the offset behind the line in the whole console
        String previous = "Some output\n";
        Filter.Result result = filter.applyFilter(line, previous.length() + line.length());
        assertNotNull(line, result);
        Filter.ResultItem item = result.getResultItems().getFirst();
        assertEquals(linked, (previous + line).substring(item.getHighlightStartOffset(), item.getHighlightEndOffset()));
    }
}

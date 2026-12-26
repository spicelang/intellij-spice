/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.psi.PsiErrorElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Keeps the grammar of the plugin in step with the one of the compiler: valid Spice code must not show syntax errors.
 * <p>
 * The standard library is taken from the directory in the environment variable {@code SPICE_STD_DIR}, by default from a
 * checkout of the compiler next to this repository.
 */
public class SpiceParsingTest extends BasePlatformTestCase {

    public void testStandardLibrary() throws IOException {
        String configured = System.getenv("SPICE_STD_DIR");
        Path std = Path.of(configured != null ? configured : "../spice/std").toAbsolutePath().normalize();
        assertTrue("Standard library not found at " + std + ". Set SPICE_STD_DIR", Files.isDirectory(std));

        List<Path> files;
        try (Stream<Path> paths = Files.walk(std)) {
            files = paths.filter(path -> path.toString().endsWith(".spice") && Files.isRegularFile(path)).sorted().toList();
        }
        assertFalse("No Spice files in " + std, files.isEmpty());

        List<String> errors = new ArrayList<>();
        for (Path file : files) {
            String error = firstSyntaxError(Files.readString(file).replace("\r\n", "\n"));
            if (error != null) errors.add(std.relativize(file) + ":" + error);
        }
        assertEquals("Syntax errors in the standard library", "", String.join("\n", errors));
    }

    public void testDocCommentsInTypeBodies() {
        assertParses("""
                type Shape interface {
                    /** Doc */
                    public f<int> area();
                }
                type Point struct {
                    /** Doc */
                    int x
                }""");
    }

    public void testBuiltinNamesAsIdentifiers() {
        assertParses("""
                p test(string s) {
                    const unsigned long len = len(s);
                    printf("%d %d", len, sizeof<int>());
                }""");
    }

    public void testGlobalInitializers() {
        assertParses("""
                public const unsigned long SIZE = 64ul * 1024ul;
                public const unsigned int FLAG = 1u << 0;
                const int COUNT = cast<int>(Kind::LAST) + 1;
                const int OFFSET = -1;
                type Kind enum { FIRST = 1 << 1, LAST = -1 }""");
    }

    public void testSignatures() {
        assertParses("""
                type Visitor interface {
                    public p visit(unsigned long index, int = 2);
                    public f<bool> accept(Node*, const Node& other);
                }
                ext f<int> puts(string text, ...);""");
    }

    public void testFieldAttributes() {
        assertParses("""
                type Holder struct {
                    #[core.compiler.manualLifetime]
                    int value
                }""");
    }

    public void testShiftOperatorOverloads() {
        assertParses("""
                public f<Stream&> operator<<(Stream& s, string input) {}
                public f<Stream&> operator>>(Stream& s, string input) {}
                public f<bool> operator<<T>(const T& a, const T& b) {}""");
    }

    public void testCallOfCallResult() {
        assertParses("""
                p test() {
                    assert lookup<f<int>(int, int)>(add)(1, 2) == 3;
                }""");
    }

    public void testInvalidCodeIsReported() {
        assertNotNull(firstSyntaxError("p test( {}"));
    }

    private void assertParses(String code) {
        assertNull(firstSyntaxError(code));
    }

    /** Line, content and description of the first syntax error or null, if there is none */
    private String firstSyntaxError(String code) {
        PsiFile file = PsiFileFactory.getInstance(getProject()).createFileFromText("test.spice", SpiceLanguage.INSTANCE, code);
        PsiErrorElement error = PsiTreeUtil.findChildOfType(file, PsiErrorElement.class);
        if (error == null) return null;
        int line = (int) code.substring(0, error.getTextOffset()).chars().filter(c -> c == '\n').count();
        return (line + 1) + ": " + code.split("\n", -1)[line].trim() + " | " + error.getErrorDescription();
    }
}

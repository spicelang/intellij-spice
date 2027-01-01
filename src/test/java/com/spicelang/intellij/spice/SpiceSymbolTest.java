/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.ide.structureView.StructureViewModel;
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder;
import com.intellij.ide.util.treeView.smartTree.TreeElement;
import com.intellij.lang.LanguageStructureViewBuilder;
import com.intellij.navigation.NavigationItem;
import com.intellij.openapi.util.Disposer;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.util.ArrayList;
import java.util.Arrays;

public class SpiceSymbolTest extends BasePlatformTestCase {

    private static final String CODE = """
            type T int|long;
            type Id alias int;
            int LIMIT = 3;
            type Color enum { RED, GREEN }
            type Shape interface {
                public f<int> area();
            }
            public type Point struct {
                int x
            }
            public f<int> Point.getX() { return this.x; }
            public p operator+=(Point& a, Point b) {}
            ext f<int> puts(string);
            f<int> main() {
                int local = 1;
            }
            """;

    public void testStructureView() {
        var file = myFixture.configureByText("test.spice", CODE);
        var builder = (TreeBasedStructureViewBuilder) LanguageStructureViewBuilder.getInstance().getStructureViewBuilder(file);
        assertNotNull(builder);
        StructureViewModel model = builder.createStructureViewModel(myFixture.getEditor());
        try {
            assertEquals("""
                    T
                    Id
                    LIMIT
                    Color
                      RED
                      GREEN
                    Shape
                      area
                    Point
                      x
                    Point.getX
                    operator+=
                    puts
                    main
                    """, print(model.getRoot(), ""));
        } finally {
            Disposer.dispose(model);
        }
    }

    public void testDeclarationsAroundSyntaxErrors() {
        // An unfinished statement
        assertOutline("a b c d", "p a() {}\np b() {\n    int x = \n}\np c() {}\np d() {}\n");
        // A missing closing brace
        assertOutline("a b c", "p a() {}\np b() {\n    foo();\n\np c() {}\n");
        assertOutline("a b c", "p a() {}\np b() {\n    if x {\n        foo.\n}\npublic p c() {}\n");
        // A broken signature
        assertOutline("a b c", "p a() {}\np b( {\n    int x = 1;\n}\np c() {}\n");
        // Unfinished top level code
        assertOutline("a c", "p a() {}\npub\np c() {}\n");
        assertOutline("a c", "p a() {}\n}\np c() {}\n");
        // A broken member
        assertOutline("S x z c", "type S struct {\n    int x\n    int\n    int z\n}\np c() {}\n");
        assertOutline("I a b", "type I interface {\n    p a();\n    p (;\n    p b();\n}\n");
        assertOutline("E c", "type E enum {\n    1\n}\np c() {}\n");
    }

    public void testGoToSymbolOfNamesLikeOperator() {
        myFixture.addFileToProject("operators.spice", """
                p operators() {}
                f<int> Point.operatorCount() { return 1; }
                p operator*=(Point& a, Point b) {}
                """);
        var names = Arrays.asList(new SpiceChooseByNameContributor().getNames(getProject(), false));
        assertContainsElements(names, "operators", "operatorCount");
        assertDoesntContain(names, "operator*=");
    }

    private void assertOutline(String names, String code) {
        var file = myFixture.configureByText("broken.spice", code);
        var found = new ArrayList<String>();
        for (var declaration : SpiceSymbolUtil.childDeclarations(file)) {
            found.add(declaration.name());
            SpiceSymbolUtil.childDeclarations(declaration.element()).forEach(child -> found.add(child.name()));
        }
        assertEquals(code, names, String.join(" ", found));
        assertTrue(code, PsiTreeUtil.hasErrorElements(file));
    }

    public void testGoToSymbol() {
        myFixture.addFileToProject("symbols.spice", CODE);
        var contributor = new SpiceChooseByNameContributor();

        var names = Arrays.asList(contributor.getNames(getProject(), false));
        assertContainsElements(names, "T", "Id", "LIMIT", "Color", "RED", "Shape", "area", "Point", "x", "getX");
        assertDoesntContain(names, "main", "puts", "local");

        NavigationItem[] items = contributor.getItemsByName("getX", "getX", getProject(), false);
        assertEquals(1, items.length);
        assertEquals("symbols.spice", items[0].getPresentation().getLocationString());
    }

    private static String print(TreeElement parent, String indent) {
        StringBuilder result = new StringBuilder();
        for (TreeElement child : parent.getChildren()) {
            result.append(indent).append(child.getPresentation().getPresentableText()).append('\n');
            result.append(print(child, indent + "  "));
        }
        return result.toString();
    }
}

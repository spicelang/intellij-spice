/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.lang.Language;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.impl.FakePsiElement;
import com.spicelang.intellij.spice.SpiceIcons;
import com.spicelang.intellij.spice.SpiceLanguage;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

/**
 * A name in a Spice file, of which the usages can be searched. It only exists for that, the syntax tree does not know, what a
 * name stands for.
 */
final class SpiceSymbolElement extends FakePsiElement {

    private final PsiElement name;

    SpiceSymbolElement(@NotNull PsiElement name) {
        this.name = name;
    }

    @NotNull
    @Override
    public Language getLanguage() {
        return SpiceLanguage.INSTANCE;
    }

    @Override
    public PsiElement getParent() {
        return name;
    }

    @Override
    public String getName() {
        return name.getText();
    }

    @Override
    public TextRange getTextRange() {
        return name.getTextRange();
    }

    @Override
    public int getTextOffset() {
        return name.getTextRange().getStartOffset();
    }

    @Override
    public int getStartOffsetInParent() {
        return 0;
    }

    @Override
    public int getTextLength() {
        return name.getTextLength();
    }

    @Override
    public String getText() {
        return name.getText();
    }

    @Override
    public void navigate(boolean requestFocus) {
        ((com.intellij.pom.Navigatable) name.getNavigationElement()).navigate(requestFocus);
    }

    @Override
    public boolean isValid() {
        return name.isValid();
    }

    @Override
    public Icon getIcon(boolean open) {
        return SpiceIcons.FILE;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SpiceSymbolElement element && element.name.equals(name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}

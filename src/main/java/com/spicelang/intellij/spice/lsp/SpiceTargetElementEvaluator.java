/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.codeInsight.TargetElementEvaluatorEx2;
import com.intellij.psi.PsiElement;
import com.intellij.psi.tree.IElementType;
import com.spicelang.intellij.spice.psi.SpiceTypes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Makes the names in Spice files targets of the usage search of the IDE.
 */
public class SpiceTargetElementEvaluator extends TargetElementEvaluatorEx2 {

    @Nullable
    @Override
    public PsiElement getNamedElement(@NotNull PsiElement element) {
        if (element.getNode() == null) return null;
        IElementType type = element.getNode().getElementType();
        return type == SpiceTypes.IDENTIFIER || type == SpiceTypes.TYPE_IDENTIFIER ? new SpiceSymbolElement(element) : null;
    }
}

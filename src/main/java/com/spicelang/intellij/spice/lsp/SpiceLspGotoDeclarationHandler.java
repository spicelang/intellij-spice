/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.Nullable;

/**
 * Go to Declaration with the definition of the language server. The LSP support of the IDE asks the server only, if it recognizes
 * the running action, so it is turned off in favor of this handler.
 */
public class SpiceLspGotoDeclarationHandler implements GotoDeclarationHandler {

    @Override
    public PsiElement @Nullable [] getGotoDeclarationTargets(@Nullable PsiElement sourceElement, int offset, Editor editor) {
        if (sourceElement == null) return null;
        // A declaration is not a target of its own. Without a target, the IDE shows the usages of the declaration
        PsiElement[] targets = SpiceLspRequests.definitions(sourceElement.getContainingFile(), offset).stream()
                .filter(target -> !target.equals(sourceElement))
                .toArray(PsiElement[]::new);
        return targets.length == 0 ? null : targets;
    }
}

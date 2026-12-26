/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.application.QueryExecutorBase;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.search.LocalSearchScope;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.util.Processor;
import org.jetbrains.annotations.NotNull;

/**
 * Searches the usages of a name with the references of the language server.
 */
public class SpiceLspReferencesSearch extends QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters> {

    public SpiceLspReferencesSearch() {
        super(true);
    }

    @Override
    public void processQuery(@NotNull ReferencesSearch.SearchParameters parameters,
                             @NotNull Processor<? super PsiReference> consumer) {
        PsiElement target = parameters.getElementToSearch();
        if (!(target instanceof SpiceSymbolElement)) return;
        // The IDE searches the current file on every move of the cursor, to highlight the name. That is too slow for the server
        if (parameters.getScopeDeterminedByUser() instanceof LocalSearchScope) return;

        for (PsiElement usage : SpiceLspRequests.references(target.getContainingFile(), target.getTextOffset())) {
            PsiReference reference = new PsiReferenceBase<>(usage, TextRange.from(0, usage.getTextLength()), false) {
                @Override
                public PsiElement resolve() {
                    return target;
                }
            };
            if (!consumer.process(reference)) return;
        }
    }
}

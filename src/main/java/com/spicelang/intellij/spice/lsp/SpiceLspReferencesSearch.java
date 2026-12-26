/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.application.QueryExecutorBase;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.roots.ProjectFileIndex;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.search.LocalSearchScope;
import com.intellij.psi.search.PsiSearchScopeUtil;
import com.intellij.psi.search.SearchScope;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.util.Processor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Searches the usages of a name with the references of the language server.
 */
public class SpiceLspReferencesSearch extends QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters> {

    public SpiceLspReferencesSearch() {
        // No read action around the whole query, it would block changes of the files, while the server searches
        super(false);
    }

    @Override
    public void processQuery(@NotNull ReferencesSearch.SearchParameters parameters,
                             @NotNull Processor<? super PsiReference> consumer) {
        PsiElement target = parameters.getElementToSearch();
        if (!(target instanceof SpiceSymbolElement)) return;
        // The IDE searches the current file on every move of the cursor, to highlight the name. That is too slow for the server
        SearchScope scope = ReadAction.nonBlocking(parameters::getScopeDeterminedByUser).executeSynchronously();
        if (scope instanceof LocalSearchScope) return;

        List<PsiElement> usages = SpiceLspRequests.references(target);
        ReadAction.nonBlocking(() -> {
            List<PsiReference> references = new ArrayList<>();
            for (PsiElement usage : usages) {
                if (!usage.isValid() || !isWanted(scope, target, usage)) continue;
                references.add(new PsiReferenceBase<>(usage, TextRange.from(0, usage.getTextLength()), false) {
                    @Override
                    public PsiElement resolve() {
                        return target;
                    }
                });
            }
            return references;
        }).executeSynchronously().forEach(reference -> ReadAction.nonBlocking(() -> consumer.process(reference)).executeSynchronously());
    }

    /**
     * Whether a usage belongs to the scope of the search. Files, that are opened without their folder, are not part of any
     * project, so the scope is not applied to them
     */
    private static boolean isWanted(@NotNull SearchScope scope, @NotNull PsiElement target, @NotNull PsiElement usage) {
        if (PsiSearchScopeUtil.isInScope(scope, usage)) return true;
        ProjectFileIndex index = ProjectFileIndex.getInstance(target.getProject());
        return !index.isInContent(target.getContainingFile().getVirtualFile())
                && !index.isInContent(usage.getContainingFile().getVirtualFile());
    }
}

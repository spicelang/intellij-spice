/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.lang.Language;
import com.intellij.psi.PsiElement;
import com.intellij.ui.breadcrumbs.BreadcrumbsProvider;
import org.jetbrains.annotations.NotNull;

/**
 * The declarations around the cursor, shown as breadcrumbs and sticky lines.
 */
public class SpiceBreadcrumbsProvider implements BreadcrumbsProvider {

    @Override
    public Language[] getLanguages() {
        return new Language[]{SpiceLanguage.INSTANCE};
    }

    @Override
    public boolean acceptElement(@NotNull PsiElement element) {
        return SpiceSymbolUtil.declarationOf(element) != null;
    }

    @NotNull
    @Override
    public String getElementInfo(@NotNull PsiElement element) {
        SpiceSymbolUtil.Declaration declaration = SpiceSymbolUtil.declarationOf(element);
        return declaration == null ? "" : declaration.displayName();
    }
}

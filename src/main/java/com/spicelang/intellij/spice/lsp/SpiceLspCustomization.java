/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.customization.LspCustomization;
import com.intellij.platform.lsp.api.customization.LspDocumentSymbolCustomizer;
import com.intellij.platform.lsp.api.customization.LspDocumentSymbolDisabled;
import com.intellij.platform.lsp.api.customization.LspFindReferencesCustomizer;
import com.intellij.platform.lsp.api.customization.LspFindReferencesDisabled;
import com.intellij.platform.lsp.api.customization.LspGoToDefinitionCustomizer;
import com.intellij.platform.lsp.api.customization.LspGoToDefinitionDisabled;
import com.intellij.platform.lsp.api.customization.LspFormattingCustomizer;
import com.intellij.platform.lsp.api.customization.LspFormattingSupport;
import com.intellij.platform.lsp.api.customization.LspRenameCustomizer;
import com.intellij.platform.lsp.api.customization.LspRenameSupport;
import com.intellij.psi.PsiFile;
import com.spicelang.intellij.spice.psi.SpiceFile;
import com.spicelang.intellij.spice.settings.SpiceSettings;
import org.jetbrains.annotations.NotNull;

/**
 * Turns on the features, that the IDE does not take from a language server by default, if a language has a parser of its own.
 * Turns off the ones, that the plugin implements itself.
 */
final class SpiceLspCustomization extends LspCustomization {

    private final LspRenameCustomizer renameCustomizer = new LspRenameSupport() {
        // By default, only plain text and TextMate files are renamed by the server
        @Override
        public boolean shouldRunRename(@NotNull PsiFile psiFile) {
            return psiFile instanceof SpiceFile;
        }
    };

    private final LspFormattingCustomizer formattingCustomizer = new LspFormattingSupport() {
        // By default, the built-in indentation formatter takes precedence over the server
        @Override
        public boolean shouldFormatThisFileExclusivelyByServer(@NotNull VirtualFile file, boolean ideCanFormatThisFileItself,
                                                               boolean serverExplicitlyWantsToFormatThisFile) {
            // serverExplicitlyWantsToFormatThisFile is only set for servers, that register for single files while running
            return SpiceSettings.getInstance().isUseSpiceFormatter();
        }
    };

    // Go to Declaration and the usage search do not work in every IDE with the LSP support of the IDE
    @NotNull
    @Override
    public LspGoToDefinitionCustomizer getGoToDefinitionCustomizer() {
        return LspGoToDefinitionDisabled.INSTANCE;
    }

    @NotNull
    @Override
    public LspFindReferencesCustomizer getFindReferencesCustomizer() {
        return LspFindReferencesDisabled.INSTANCE;
    }

    // The IDE waits for the symbols on the UI thread, while the server may be busy with an analysis for a second or more. The
    // structure view and the breadcrumbs of the plugin use its syntax tree instead
    @NotNull
    @Override
    public LspDocumentSymbolCustomizer getDocumentSymbolCustomizer() {
        return LspDocumentSymbolDisabled.INSTANCE;
    }

    @NotNull
    @Override
    public LspRenameCustomizer getRenameCustomizer() {
        return renameCustomizer;
    }

    @NotNull
    @Override
    public LspFormattingCustomizer getFormattingCustomizer() {
        return formattingCustomizer;
    }
}

/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.LspIntegrationProvider;
import org.jetbrains.annotations.NotNull;

/**
 * Starts the language server of the Spice compiler ('spice lsp'), as soon as a Spice file is opened. The IDE uses it for
 * diagnostics, completion, navigation, find usages, rename, documentation, the file structure and formatting.
 */
public class SpiceLspIntegrationProvider implements LspIntegrationProvider {

    @Override
    public void fileOpened(@NotNull Project project, @NotNull VirtualFile file, @NotNull LspClientStarter clientStarter) {
        if (SpiceLspClientDescriptor.isSpiceFile(file)) {
            clientStarter.ensureClientStarted(new SpiceLspClientDescriptor(project));
        }
    }
}

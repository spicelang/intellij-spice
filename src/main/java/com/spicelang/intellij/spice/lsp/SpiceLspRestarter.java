/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.platform.lsp.api.LspClientManager;
import com.spicelang.intellij.spice.settings.SpiceSettingsListener;

/**
 * Restarts the language servers, if another compiler is configured.
 */
public class SpiceLspRestarter implements SpiceSettingsListener {

    @Override
    public void compilerChanged() {
        for (Project project : ProjectManager.getInstance().getOpenProjects()) {
            LspClientManager.getInstance(project).stopAndRestartClientsIfNeeded(SpiceLspIntegrationProvider.class);
        }
    }
}

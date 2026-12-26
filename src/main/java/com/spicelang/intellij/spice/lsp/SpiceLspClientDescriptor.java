/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor;
import com.intellij.platform.lsp.api.customization.LspCustomization;
import com.spicelang.intellij.spice.SpiceFileType;
import com.spicelang.intellij.spice.settings.SpiceSettings;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * One language server per project, that talks to the IDE via stdin and stdout.
 */
final class SpiceLspClientDescriptor extends ProjectWideLspClientDescriptor {

    private final LspCustomization customization = new SpiceLspCustomization();

    SpiceLspClientDescriptor(@NotNull Project project) {
        super(project, "Spice");
    }

    static boolean isSpiceFile(@NotNull VirtualFile file) {
        // The server only handles files on disk
        return file.isInLocalFileSystem() && file.getFileType() == SpiceFileType.INSTANCE;
    }

    @Override
    public boolean isSupportedFile(@NotNull VirtualFile file) {
        return isSpiceFile(file);
    }

    @NotNull
    @Override
    public GeneralCommandLine createCommandLine() {
        GeneralCommandLine commandLine = new GeneralCommandLine(SpiceSettings.getInstance().getCompilerToRun(), "lsp")
                .withParentEnvironmentType(GeneralCommandLine.ParentEnvironmentType.CONSOLE)
                .withCharset(StandardCharsets.UTF_8);
        // The process would not start in a missing directory. The server gets the paths of the files from the IDE anyway
        String basePath = getProject().getBasePath();
        if (basePath != null && Files.isDirectory(Path.of(basePath))) {
            commandLine.setWorkDirectory(basePath);
        }
        return commandLine;
    }

    @NotNull
    @Override
    public LspCustomization getLspCustomization() {
        return customization;
    }
}

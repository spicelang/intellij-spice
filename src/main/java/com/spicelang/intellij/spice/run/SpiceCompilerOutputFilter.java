/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.run;

import com.intellij.execution.filters.Filter;
import com.intellij.execution.filters.OpenFileHyperlinkInfo;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the locations in the errors and warnings of the Spice compiler into links.
 */
public class SpiceCompilerOutputFilter implements Filter, DumbAware {

    // e.g. "[Error|Semantic] ./main.spice:2:5:" or "[Warning] ./main.spice:2:5: Unused variable: ..."
    private static final Pattern LOCATION =
            Pattern.compile("\\[(?:Error\\|\\w+|Warning|Lint error|Lint|Info)] (.+?\\.spice):(\\d{1,9}):(\\d{1,9})");

    private final Project project;
    private final File baseDirectory;

    /**
     * @param baseDirectory Directory of the compiled source file. The compiler prints the paths relative to it
     */
    public SpiceCompilerOutputFilter(@NotNull Project project, @Nullable File baseDirectory) {
        this.project = project;
        this.baseDirectory = baseDirectory;
    }

    @Nullable
    @Override
    public Result applyFilter(@NotNull String line, int entireLength) {
        Matcher matcher = LOCATION.matcher(line);
        if (!matcher.find()) return null;

        VirtualFile file = findFile(matcher.group(1));
        if (file == null) return null;

        // The compiler counts from 1, the editor from 0
        int targetLine = Math.max(0, Integer.parseInt(matcher.group(2)) - 1);
        int targetColumn = Math.max(0, Integer.parseInt(matcher.group(3)) - 1);
        int lineStart = entireLength - line.length();
        return new Result(lineStart + matcher.start(1), lineStart + matcher.end(3),
                new OpenFileHyperlinkInfo(project, file, targetLine, targetColumn));
    }

    @Nullable
    private VirtualFile findFile(@NotNull String path) {
        File file = new File(path);
        if (!file.isAbsolute()) {
            if (baseDirectory == null) return null;
            file = new File(baseDirectory, path);
        }
        return LocalFileSystem.getInstance().findFileByPath(file.toPath().normalize().toString().replace('\\', '/'));
    }
}

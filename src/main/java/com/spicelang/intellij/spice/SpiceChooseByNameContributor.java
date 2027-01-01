/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.ide.projectView.PresentationData;
import com.intellij.navigation.ChooseByNameContributor;
import com.intellij.navigation.ItemPresentation;
import com.intellij.navigation.NavigationItem;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.indexing.FileBasedIndex;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Feeds Spice declarations into "Go to Symbol" (Ctrl+Alt+Shift+N).
 */
public class SpiceChooseByNameContributor implements ChooseByNameContributor {

    @Override
    public String @NotNull [] getNames(Project project, boolean includeNonProjectItems) {
        return FileBasedIndex.getInstance().getAllKeys(SpiceSymbolIndex.NAME, project).toArray(new String[0]);
    }

    @Override
    public NavigationItem @NotNull [] getItemsByName(String name, String pattern, Project project, boolean includeNonProjectItems) {
        List<NavigationItem> items = new ArrayList<>();
        FileBasedIndex.getInstance().processValues(SpiceSymbolIndex.NAME, name, null, (file, occurrences) -> {
            for (SpiceSymbolIndex.Occurrence occurrence : occurrences) {
                items.add(new SymbolNavigationItem(project, file, name, occurrence));
            }
            return true;
        }, GlobalSearchScope.allScope(project));
        return items.toArray(new NavigationItem[0]);
    }

    private record SymbolNavigationItem(Project project, VirtualFile file, String symbolName,
                                        SpiceSymbolIndex.Occurrence occurrence) implements NavigationItem {

        @Override
        public @NonNull String getName() {
            return symbolName;
        }

        @Override
        public @NonNull ItemPresentation getPresentation() {
            return new PresentationData(symbolName, file.getName(), SpiceSymbolUtil.iconFor(occurrence.kind()), null);
        }

        @Override
        public void navigate(boolean requestFocus) {
            new OpenFileDescriptor(project, file, occurrence.offset()).navigate(requestFocus);
        }

        @Override
        public boolean canNavigate() {
            return file.isValid();
        }

        @Override
        public boolean canNavigateToSource() {
            return canNavigate();
        }
    }
}

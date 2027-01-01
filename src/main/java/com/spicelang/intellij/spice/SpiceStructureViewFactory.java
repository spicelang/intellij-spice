/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.ide.structureView.StructureViewBuilder;
import com.intellij.ide.structureView.StructureViewModel;
import com.intellij.ide.structureView.StructureViewModelBase;
import com.intellij.ide.structureView.StructureViewTreeElement;
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder;
import com.intellij.ide.projectView.PresentationData;
import com.intellij.ide.util.treeView.smartTree.SortableTreeElement;
import com.intellij.ide.util.treeView.smartTree.Sorter;
import com.intellij.ide.util.treeView.smartTree.TreeElement;
import com.intellij.lang.PsiStructureViewFactory;
import com.intellij.navigation.ItemPresentation;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.spicelang.intellij.spice.psi.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The structure view of a Spice file: its declarations, with fields, enum items and signatures below their type.
 */
public class SpiceStructureViewFactory implements PsiStructureViewFactory {

    @Nullable
    @Override
    public StructureViewBuilder getStructureViewBuilder(@NotNull PsiFile psiFile) {
        if (!(psiFile instanceof SpiceFile)) return null;
        return new TreeBasedStructureViewBuilder() {
            @NotNull
            @Override
            public StructureViewModel createStructureViewModel(@Nullable Editor editor) {
                return new Model(psiFile, editor);
            }
        };
    }

    private static final class Model extends StructureViewModelBase implements StructureViewModel.ElementInfoProvider {

        private Model(@NotNull PsiFile file, @Nullable Editor editor) {
            super(file, editor, new FileElement(file));
            // Lets the tree follow the cursor
            withSuitableClasses(SpiceMainFunctionDef.class, SpiceFunctionDef.class, SpiceProcedureDef.class, SpiceExtDecl.class,
                    SpiceStructDef.class, SpiceInterfaceDef.class, SpiceUnionDef.class, SpiceEnumDef.class, SpiceEnumItem.class,
                    SpiceGlobalVarDef.class, SpiceAliasDef.class, SpiceGenericTypeDef.class, SpiceField.class,
                    SpiceSignature.class);
            withSorters(Sorter.ALPHA_SORTER);
        }

        @Override
        public boolean isAlwaysShowsPlus(StructureViewTreeElement element) {
            return false;
        }

        @Override
        public boolean isAlwaysLeaf(StructureViewTreeElement element) {
            return false;
        }
    }

    private static TreeElement @NotNull [] elementsBelow(@NotNull PsiElement parent) {
        return SpiceSymbolUtil.childDeclarations(parent).stream()
                .map(DeclarationElement::new)
                .toArray(TreeElement[]::new);
    }

    private record FileElement(@NotNull PsiFile file) implements StructureViewTreeElement {

        @Override
        public Object getValue() {
            return file;
        }

        @NotNull
        @Override
        public ItemPresentation getPresentation() {
            return new PresentationData(file.getName(), null, SpiceIcons.FILE, null);
        }

        @Override
        public TreeElement @NotNull [] getChildren() {
            return file.isValid() ? elementsBelow(file) : TreeElement.EMPTY_ARRAY;
        }
    }

    private record DeclarationElement(@NotNull SpiceSymbolUtil.Declaration declaration)
            implements StructureViewTreeElement, SortableTreeElement {

        // The declaration is compared by the model, to find the element at the cursor
        @Override
        public Object getValue() {
            return declaration.element();
        }

        @NotNull
        @Override
        public ItemPresentation getPresentation() {
            return new PresentationData(declaration.displayName(), null, SpiceSymbolUtil.iconFor(declaration.kind()), null);
        }

        @NotNull
        @Override
        public String getAlphaSortKey() {
            return declaration.displayName();
        }

        @Override
        public TreeElement @NotNull [] getChildren() {
            return declaration.element().isValid() ? elementsBelow(declaration.element()) : TreeElement.EMPTY_ARRAY;
        }

        // To the name, not to the attributes and specifiers in front of it
        @Override
        public void navigate(boolean requestFocus) {
            if (!canNavigate()) return;
            PsiFile file = declaration.element().getContainingFile();
            new OpenFileDescriptor(file.getProject(), file.getVirtualFile(),
                    declaration.nameElement().getTextRange().getStartOffset()).navigate(requestFocus);
        }

        @Override
        public boolean canNavigate() {
            return declaration.nameElement().isValid()
                    && declaration.element().getContainingFile().getVirtualFile() != null;
        }

        @Override
        public boolean canNavigateToSource() {
            return canNavigate();
        }
    }
}

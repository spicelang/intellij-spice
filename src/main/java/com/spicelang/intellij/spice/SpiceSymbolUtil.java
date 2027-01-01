/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;
import com.spicelang.intellij.spice.psi.SpiceTypes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the named, top-level (and member) declarations in the syntax tree of Spice files, for the structure view, the
 * breadcrumbs and the go-to-symbol contributor. The language server is too slow for the first two, as the IDE waits for it on
 * the UI thread, and it cannot search the symbols of a workspace.
 */
public final class SpiceSymbolUtil {

    public enum Kind {MAIN, FUNCTION, PROCEDURE, EXT, STRUCT, INTERFACE, UNION, ENUM, ENUM_ITEM, FIELD, SIGNATURE, GLOBAL_VAR, ALIAS, GENERIC_TYPE}

    /**
     * A named declaration
     *
     * @param element     The whole declaration
     * @param nameElement What names it
     * @param name        The simple name
     * @param displayName The name as the structure view shows it: a method with its struct, an operator with the keyword
     * @param kind        What kind it is
     */
    public record Declaration(@NotNull PsiElement element, @NotNull PsiElement nameElement, @NotNull String name,
                              @NotNull String displayName, @NotNull Kind kind) {

        /** Whether go-to-symbol offers it */
        public boolean isSearchable() {
            // Neither the entry point and operators, that have no name of their own, nor external functions
            return kind != Kind.MAIN && kind != Kind.EXT && !isOperator();
        }

        private boolean isOperator() {
            // Only an operator overload is named by its whole function name, which contains the keyword
            return nameElement.getNode().getElementType() == SpiceTypes.FUNCTION_NAME
                    && nameElement.getNode().findChildByType(SpiceTypes.OPERATOR) != null;
        }
    }

    // Declarations do not occur below these, so there is no need to search them
    private static final TokenSet BODIES = TokenSet.create(SpiceTypes.STMT_LST);

    private SpiceSymbolUtil() {
    }

    /** The declarations below an element, without the ones, that are nested in other declarations */
    public static @NotNull List<Declaration> childDeclarations(@NotNull PsiElement parent) {
        List<Declaration> result = new ArrayList<>();
        collect(parent, result);
        return result;
    }

    private static void collect(@NotNull PsiElement parent, @NotNull List<Declaration> out) {
        for (PsiElement child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getFirstChild() == null || BODIES.contains(child.getNode().getElementType())) continue;
            ProgressManager.checkCanceled();
            Declaration declaration = declarationOf(child);
            if (declaration != null) {
                out.add(declaration);
            } else {
                collect(child, out);
            }
        }
    }

    /** The declaration, that the element is, or null, if it is none or has no name */
    public static @Nullable Declaration declarationOf(@NotNull PsiElement element) {
        if (element.getNode() == null) return null;
        IElementType type = element.getNode().getElementType();

        if (type == SpiceTypes.FUNCTION_DEF) return functionDeclaration(element, Kind.FUNCTION);
        if (type == SpiceTypes.PROCEDURE_DEF) return functionDeclaration(element, Kind.PROCEDURE);
        if (type == SpiceTypes.MAIN_FUNCTION_DEF) return declaration(element, Kind.MAIN, SpiceTypes.MAIN);
        if (type == SpiceTypes.EXT_DECL) return declaration(element, Kind.EXT, SpiceTypes.IDENTIFIER, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.STRUCT_DEF) return declaration(element, Kind.STRUCT, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.INTERFACE_DEF) return declaration(element, Kind.INTERFACE, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.UNION_DEF) return declaration(element, Kind.UNION, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.ENUM_DEF) return declaration(element, Kind.ENUM, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.ENUM_ITEM) return declaration(element, Kind.ENUM_ITEM, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.GLOBAL_VAR_DEF) return declaration(element, Kind.GLOBAL_VAR, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.ALIAS_DEF) return declaration(element, Kind.ALIAS, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.GENERIC_TYPE_DEF) return declaration(element, Kind.GENERIC_TYPE, SpiceTypes.TYPE_IDENTIFIER);
        if (type == SpiceTypes.FIELD) return declaration(element, Kind.FIELD, SpiceTypes.IDENTIFIER);
        if (type == SpiceTypes.SIGNATURE) return declaration(element, Kind.SIGNATURE, SpiceTypes.IDENTIFIER);
        return null;
    }

    private static @Nullable Declaration declaration(@NotNull PsiElement element, @NotNull Kind kind,
                                                     IElementType @NotNull ... nameTypes) {
        var node = element.getNode().findChildByType(TokenSet.create(nameTypes));
        if (node == null) return null;
        return new Declaration(element, node.getPsi(), node.getText(), node.getText(), kind);
    }

    private static @Nullable Declaration functionDeclaration(@NotNull PsiElement element, @NotNull Kind kind) {
        var functionName = element.getNode().findChildByType(SpiceTypes.FUNCTION_NAME);
        if (functionName == null) return null;
        String displayName = functionName.getText();
        var identifier = functionName.findChildByType(SpiceTypes.IDENTIFIER);
        if (identifier == null) {
            // An operator overload is named by its operator
            return new Declaration(element, functionName.getPsi(), displayName, displayName, kind);
        }
        return new Declaration(element, identifier.getPsi(), identifier.getText(), displayName, kind);
    }

    public static @NotNull Icon iconFor(@NotNull Kind kind) {
        return switch (kind) {
            case MAIN, FUNCTION, PROCEDURE, EXT -> AllIcons.Nodes.Method;
            case SIGNATURE -> AllIcons.Nodes.AbstractMethod;
            case STRUCT, ALIAS, GENERIC_TYPE -> AllIcons.Nodes.Class;
            case INTERFACE -> AllIcons.Nodes.Interface;
            case UNION -> AllIcons.Nodes.Type;
            case ENUM -> AllIcons.Nodes.Enum;
            case ENUM_ITEM -> AllIcons.Nodes.Constant;
            case FIELD -> AllIcons.Nodes.Field;
            case GLOBAL_VAR -> AllIcons.Nodes.Gvariable;
        };
    }
}

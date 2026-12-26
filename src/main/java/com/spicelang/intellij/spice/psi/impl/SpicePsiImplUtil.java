/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.psi.impl;

import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.spicelang.intellij.spice.psi.*;

public class SpicePsiImplUtil {

    public static String getIdentifier(SpiceIdentifierExpr element) {
        ASTNode keyNode = element.getNode().findChildByType(SpiceTypes.IDENTIFIER);
        if (keyNode == null) return null;
        return keyNode.getText();
    }

    public static String getFunctionName(SpiceFunctionDef element) {
        ASTNode keyNode = element.getNode().findChildByType(SpiceTypes.IDENTIFIER);
        if (keyNode == null) return null;
        return keyNode.getText();
    }

    public static String getProcedureName(SpiceProcedureDef element) {
        ASTNode keyNode = element.getNode().findChildByType(SpiceTypes.IDENTIFIER);
        if (keyNode == null) return null;
        return keyNode.getText();
    }

    public static String getStructName(SpiceStructDef element) {
        ASTNode keyNode = element.getNode().findChildByType(SpiceTypes.IDENTIFIER);
        if (keyNode == null) return null;
        return keyNode.getText();
    }
}
